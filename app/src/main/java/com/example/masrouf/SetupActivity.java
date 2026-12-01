package com.example.masrouf;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

/**
 * Screen 1 - Setup (Salsabil Ben Elhadj).
 * The student enters a name and the budget of the month, then goes to screen 2.
 */
public class SetupActivity extends AppCompatActivity {

    private BudgetStore store;
    private EditText etName;
    private EditText etAllowance;
    private TextView tvNameError;
    private TextView tvAllowanceError;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        UiUtils.enableEdgeToEdge(this);
        setContentView(R.layout.activity_setup);
        UiUtils.applySystemBarInsets(findViewById(R.id.main), findViewById(R.id.header));

        store = new BudgetStore(this);
        etName = findViewById(R.id.etName);
        etAllowance = findViewById(R.id.etAllowance);
        tvNameError = findViewById(R.id.tvNameError);
        tvAllowanceError = findViewById(R.id.tvAllowanceError);
        Button btnStart = findViewById(R.id.btnStart);

        TextView tvSupervisor = findViewById(R.id.tvSupervisor);
        tvSupervisor.setText(getString(R.string.supervised_by, getString(R.string.teacher_name)));

        // Already configured: show the saved values so they can be changed
        if (store.hasProfile()) {
            etName.setText(store.getName());
            etAllowance.setText(Money.format(store.getAllowance()));
            btnStart.setText(R.string.btn_save_continue);
        }

        btnStart.setOnClickListener(v -> saveAndContinue());
    }

    private void saveAndContinue() {
        String name = etName.getText().toString().trim();
        String allowanceText = etAllowance.getText().toString().trim();
        long allowance = Money.parse(allowanceText);

        boolean valid = true;
        if (name.isEmpty()) {
            tvNameError.setText(R.string.err_required);
            valid = false;
        } else {
            tvNameError.setText("");
        }
        if (allowanceText.isEmpty()) {
            tvAllowanceError.setText(R.string.err_required);
            valid = false;
        } else if (allowance <= 0) {
            tvAllowanceError.setText(R.string.err_amount);
            valid = false;
        } else {
            tvAllowanceError.setText("");
        }
        if (!valid) {
            return;
        }

        store.saveProfile(name, allowance);

        // Go to screen 2 and pass the name with the Intent (LAB 4)
        Intent intent = new Intent(SetupActivity.this, AddExpenseActivity.class);
        intent.putExtra(AddExpenseActivity.EXTRA_NAME, name);
        startActivity(intent);
    }
}
