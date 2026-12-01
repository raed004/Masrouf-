package com.example.masrouf;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import java.util.Calendar;

/**
 * Screen 4 - Goals & tips (Ines Ayed).
 * The student sets a savings goal; the screen computes how much can be spent per day
 * until the end of the month, and shows tips to spend less.
 */
public class GoalsActivity extends AppCompatActivity {

    private BudgetStore store;
    private EditText etGoal;
    private TextView tvGoalError;
    private TextView tvDaysLeft;
    private TextView tvGoalResult;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        UiUtils.enableEdgeToEdge(this);
        setContentView(R.layout.activity_goals);
        UiUtils.applySystemBarInsets(findViewById(R.id.main), findViewById(R.id.topBar));

        store = new BudgetStore(this);
        etGoal = findViewById(R.id.etGoal);
        tvGoalError = findViewById(R.id.tvGoalError);
        tvDaysLeft = findViewById(R.id.tvDaysLeft);
        tvGoalResult = findViewById(R.id.tvGoalResult);

        if (store.hasGoal()) {
            etGoal.setText(Money.format(store.getGoal()));
        }

        Button btnCalculate = findViewById(R.id.btnCalculate);
        btnCalculate.setOnClickListener(v -> saveGoal());

        TextView tvTips = findViewById(R.id.tvTips);
        tvTips.setText(buildTips());
    }

    @Override
    protected void onResume() {
        super.onResume();
        showResult();
    }

    private void saveGoal() {
        String goalText = etGoal.getText().toString().trim();
        long goal = Money.parse(goalText);
        if (goalText.isEmpty()) {
            tvGoalError.setText(R.string.err_required);
            return;
        }
        if (goal < 0) {
            tvGoalError.setText(R.string.err_goal);
            return;
        }
        tvGoalError.setText("");
        store.setGoal(goal);
        showResult();
    }

    private void showResult() {
        Calendar today = Calendar.getInstance();
        int daysLeft = Money.daysLeftInMonth(today.get(Calendar.DAY_OF_MONTH),
                today.getActualMaximum(Calendar.DAY_OF_MONTH));
        tvDaysLeft.setText(getString(R.string.days_left, daysLeft));

        if (!store.hasGoal()) {
            tvGoalResult.setText(R.string.goal_set_first);
            tvGoalResult.setTextColor(ContextCompat.getColor(this, R.color.brand_navy));
            return;
        }

        long goal = store.getGoal();
        long remaining = store.getRemaining();
        long missing = Money.missingForGoal(remaining, goal);

        if (remaining < 0) {
            tvGoalResult.setText(getString(R.string.goal_over_budget, UiUtils.dt(this, -remaining)));
            tvGoalResult.setTextColor(ContextCompat.getColor(this, R.color.coral));
        } else if (missing > 0) {
            tvGoalResult.setText(getString(R.string.goal_ko, UiUtils.dt(this, goal), UiUtils.dt(this, missing)));
            tvGoalResult.setTextColor(ContextCompat.getColor(this, R.color.coral));
        } else {
            long daily = Money.dailyLimit(remaining, goal, daysLeft);
            tvGoalResult.setText(getString(R.string.goal_ok, UiUtils.dt(this, daily), UiUtils.dt(this, goal)));
            tvGoalResult.setTextColor(ContextCompat.getColor(this, R.color.mint));
        }
    }

    /** Tips come from the string-array "tips" (translated in French and Arabic). */
    private String buildTips() {
        String[] tips = getResources().getStringArray(R.array.tips);
        StringBuilder text = new StringBuilder();
        for (String tip : tips) {
            if (text.length() > 0) {
                text.append("\n\n");
            }
            text.append("• ").append(tip);
        }
        return text.toString();
    }
}
