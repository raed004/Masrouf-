package com.example.masrouf;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

/**
 * Screen 2 - Add an expense (Salah Chebbi).
 * Shows what is left to spend and records a new expense in one of the 6 categories.
 */
public class AddExpenseActivity extends AppCompatActivity {

    public static final String EXTRA_NAME = "name";

    /** Radio buttons, same order as BudgetStore.CATEGORIES. */
    private static final int[] RADIO_IDS = {
            R.id.rbFood, R.id.rbTransport, R.id.rbCafe, R.id.rbPhone, R.id.rbStudies, R.id.rbLeisure
    };

    private BudgetStore store;
    private TextView tvRemaining;
    private EditText etAmount;
    private TextView tvAmountError;
    private RadioGroup rgCategory;
    private TextView tvCategoryError;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        UiUtils.enableEdgeToEdge(this);
        setContentView(R.layout.activity_add_expense);
        UiUtils.applySystemBarInsets(findViewById(R.id.main), findViewById(R.id.topBar));

        store = new BudgetStore(this);
        tvRemaining = findViewById(R.id.tvRemaining);
        etAmount = findViewById(R.id.etAmount);
        tvAmountError = findViewById(R.id.tvAmountError);
        rgCategory = findViewById(R.id.rgCategory);
        tvCategoryError = findViewById(R.id.tvCategoryError);

        // Name received from screen 1 (or the saved one when coming back later)
        String name = getIntent().getStringExtra(EXTRA_NAME);
        if (name == null) {
            name = store.getName();
        }
        TextView tvGreeting = findViewById(R.id.tvGreeting);
        tvGreeting.setText(getString(R.string.greeting, name));

        Button btnAdd = findViewById(R.id.btnAdd);
        btnAdd.setOnClickListener(v -> addExpense());

        Button btnSummary = findViewById(R.id.btnSummary);
        btnSummary.setOnClickListener(v ->
                startActivity(new Intent(AddExpenseActivity.this, SummaryActivity.class)));
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Refresh every time we come back (e.g. after "Start a new month" on screen 3)
        refreshRemaining();
    }

    private void refreshRemaining() {
        long remaining = store.getRemaining();
        tvRemaining.setText(UiUtils.dt(this, remaining));
        UiUtils.colorAmount(tvRemaining, remaining);
    }

    private void addExpense() {
        String amountText = etAmount.getText().toString().trim();
        long amount = Money.parse(amountText);

        boolean valid = true;
        if (amountText.isEmpty()) {
            tvAmountError.setText(R.string.err_required);
            valid = false;
        } else if (amount <= 0) {
            tvAmountError.setText(R.string.err_amount);
            valid = false;
        } else {
            tvAmountError.setText("");
        }

        // Which category is checked?
        int checkedId = rgCategory.getCheckedRadioButtonId();
        int index = -1;
        for (int i = 0; i < RADIO_IDS.length; i++) {
            if (RADIO_IDS[i] == checkedId) {
                index = i;
            }
        }
        if (index == -1) {
            tvCategoryError.setText(R.string.err_category);
            valid = false;
        } else {
            tvCategoryError.setText("");
        }
        if (!valid) {
            return;
        }

        boolean wasOverBudget = store.getRemaining() < 0;
        store.addExpense(BudgetStore.CATEGORIES[index], amount);

        if (!wasOverBudget && store.getRemaining() < 0) {
            Toast.makeText(this, R.string.toast_over_budget, Toast.LENGTH_LONG).show();
        } else {
            String label = getString(BudgetStore.CATEGORY_LABELS[index]);
            Toast.makeText(this, getString(R.string.toast_added, UiUtils.dt(this, amount), label),
                    Toast.LENGTH_SHORT).show();
        }

        // Ready for the next expense
        etAmount.setText("");
        rgCategory.clearCheck();
        refreshRemaining();
    }
}
