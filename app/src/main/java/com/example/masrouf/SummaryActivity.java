package com.example.masrouf;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

/**
 * Screen 3 - Summary of the month (Raed Meddeb).
 * Budget, spent, left, progress bar and a table by category (TableLayout, LAB 2).
 */
public class SummaryActivity extends AppCompatActivity {

    /** Table cells, same order as BudgetStore.CATEGORIES. */
    private static final int[] AMOUNT_IDS = {
            R.id.tvAmount_food, R.id.tvAmount_transport, R.id.tvAmount_cafe,
            R.id.tvAmount_phone, R.id.tvAmount_studies, R.id.tvAmount_leisure
    };
    private static final int[] SHARE_IDS = {
            R.id.tvShare_food, R.id.tvShare_transport, R.id.tvShare_cafe,
            R.id.tvShare_phone, R.id.tvShare_studies, R.id.tvShare_leisure
    };

    private BudgetStore store;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        UiUtils.enableEdgeToEdge(this);
        setContentView(R.layout.activity_summary);
        UiUtils.applySystemBarInsets(findViewById(R.id.main), findViewById(R.id.topBar));

        store = new BudgetStore(this);

        Button btnGoals = findViewById(R.id.btnGoals);
        btnGoals.setOnClickListener(v ->
                startActivity(new Intent(SummaryActivity.this, GoalsActivity.class)));

        Button btnNewMonth = findViewById(R.id.btnNewMonth);
        btnNewMonth.setOnClickListener(v -> confirmNewMonth());
    }

    @Override
    protected void onResume() {
        super.onResume();
        refresh();
    }

    private void refresh() {
        long allowance = store.getAllowance();
        long spent = store.getTotalSpent();
        long remaining = allowance - spent;

        TextView tvAllowance = findViewById(R.id.tvAllowance);
        TextView tvSpent = findViewById(R.id.tvSpent);
        TextView tvRemaining = findViewById(R.id.tvRemaining);
        tvAllowance.setText(UiUtils.dt(this, allowance));
        tvSpent.setText(UiUtils.dt(this, spent));
        tvRemaining.setText(UiUtils.dt(this, remaining));
        UiUtils.colorAmount(tvRemaining, remaining);

        int used = Money.percent(spent, allowance);
        ProgressBar progressBudget = findViewById(R.id.progressBudget);
        progressBudget.setProgress(Math.min(used, 100));
        TextView tvPercent = findViewById(R.id.tvPercent);
        tvPercent.setText(getString(R.string.percent_used, used));

        TextView tvCount = findViewById(R.id.tvCount);
        tvCount.setText(getString(R.string.expense_count, store.getExpenseCount()));

        // Table by category + biggest category
        int topIndex = -1;
        long topAmount = 0;
        for (int i = 0; i < BudgetStore.CATEGORIES.length; i++) {
            long amount = store.getCategoryTotal(BudgetStore.CATEGORIES[i]);
            TextView tvAmount = findViewById(AMOUNT_IDS[i]);
            TextView tvShare = findViewById(SHARE_IDS[i]);
            tvAmount.setText(UiUtils.dt(this, amount));
            tvShare.setText(getString(R.string.percent_value, Money.percent(amount, spent)));
            if (amount > topAmount) {
                topAmount = amount;
                topIndex = i;
            }
        }

        TextView tvTopCategory = findViewById(R.id.tvTopCategory);
        if (topIndex == -1) {
            tvTopCategory.setText(R.string.no_expense_yet);
        } else {
            tvTopCategory.setText(getString(R.string.top_category,
                    getString(BudgetStore.CATEGORY_LABELS[topIndex])));
        }
    }

    /** Pop-up asking for confirmation before deleting the expenses of the month. */
    private void confirmNewMonth() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.dialog_new_month_title)
                .setMessage(R.string.dialog_new_month_msg)
                .setPositiveButton(R.string.dialog_yes, (dialog, which) -> {
                    store.resetMonth();
                    refresh();
                    Toast.makeText(this, R.string.toast_reset, Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton(R.string.dialog_cancel, null)
                .show();
    }
}
