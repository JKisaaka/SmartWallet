package com.example.smartwallet;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.smartwallet.models.Transaction;
import com.example.smartwallet.utils.FormatUtils;
import com.example.smartwallet.utils.SessionManager;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.firestore.FirebaseFirestore;

public class AddTransactionActivity extends AppCompatActivity {

    private TextInputLayout tilAmount, tilDescription, tilCategory, tilNote;
    private TextInputEditText etAmount, etDescription, etNote;
    private AutoCompleteTextView actvCategory;
    private MaterialButton btnIncome, btnExpense, btnSave;
    private ProgressBar progressBar;
    private LinearLayout layoutPreview;
    private TextView tvPreviewAmount, tvPreviewLabel;

    private boolean isIncome = false;
    private FirebaseFirestore db;

    private static final String[] EXPENSE_CATS = {
            "Food & Drinks", "Transport", "Bills & Utilities",
            "Shopping", "Health", "Entertainment",
            "Education", "M-Pesa Charges", "Chama", "School Fees", "Other"
    };

    private static final String[] INCOME_CATS = {
            "Salary", "Freelance", "M-Pesa Received",
            "Business", "Allowance", "Savings Withdrawal", "Other"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_transactions);

        db = FirebaseFirestore.getInstance();

        bindViews();
        setDefaultExpense();
        setupToggle();
        setupAmountPreview();
        setupCategoryDropdown(false);

        btnSave.setOnClickListener(v -> saveTransaction());
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
    }

    private void bindViews() {
        tilAmount       = findViewById(R.id.tilAmount);
        tilDescription  = findViewById(R.id.tilDescription);
        tilCategory     = findViewById(R.id.tilCategory);
        tilNote         = findViewById(R.id.tilNote);
        etAmount        = findViewById(R.id.etAmount);
        etDescription   = findViewById(R.id.etDescription);
        etNote          = findViewById(R.id.etNote);
        actvCategory    = findViewById(R.id.actvCategory);
        btnIncome       = findViewById(R.id.btnIncome);
        btnExpense      = findViewById(R.id.btnExpense);
        btnSave         = findViewById(R.id.btnSave);
        progressBar     = findViewById(R.id.progressBar);
        layoutPreview   = findViewById(R.id.layoutPreview);
        tvPreviewAmount = findViewById(R.id.tvPreviewAmount);
        tvPreviewLabel  = findViewById(R.id.tvPreviewLabel);
    }

    private void setDefaultExpense() {
        isIncome = false;
        btnExpense.setBackgroundTintList(getColorStateList(R.color.expense_red));
        btnExpense.setTextColor(getColor(R.color.white));
        btnIncome.setBackgroundTintList(
                getColorStateList(android.R.color.transparent));
        btnIncome.setTextColor(getColor(R.color.income_green));
        btnSave.setBackgroundTintList(getColorStateList(R.color.expense_red));
    }

    private void setupToggle() {
        btnIncome.setOnClickListener(v -> {
            isIncome = true;
            btnIncome.setBackgroundTintList(
                    getColorStateList(R.color.income_green));
            btnIncome.setTextColor(getColor(R.color.white));
            btnExpense.setBackgroundTintList(
                    getColorStateList(android.R.color.transparent));
            btnExpense.setTextColor(getColor(R.color.expense_red));
            btnSave.setBackgroundTintList(
                    getColorStateList(R.color.income_green));
            setupCategoryDropdown(true);
            updatePreview();
        });

        btnExpense.setOnClickListener(v -> {
            isIncome = false;
            btnExpense.setBackgroundTintList(
                    getColorStateList(R.color.expense_red));
            btnExpense.setTextColor(getColor(R.color.white));
            btnIncome.setBackgroundTintList(
                    getColorStateList(android.R.color.transparent));
            btnIncome.setTextColor(getColor(R.color.income_green));
            btnSave.setBackgroundTintList(
                    getColorStateList(R.color.expense_red));
            setupCategoryDropdown(false);
            updatePreview();
        });
    }

    private void setupCategoryDropdown(boolean income) {
        String[] cats = income ? INCOME_CATS : EXPENSE_CATS;
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this, android.R.layout.simple_dropdown_item_1line, cats);
        actvCategory.setAdapter(adapter);
        actvCategory.setText("", false);
    }

    private void setupAmountPreview() {
        etAmount.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int st, int c, int a) {}
            @Override
            public void onTextChanged(CharSequence s, int st, int b, int c) {}
            @Override
            public void afterTextChanged(Editable s) {
                updatePreview();
            }
        });
    }

    private void updatePreview() {
        String raw = etAmount.getText().toString().trim();
        if (!raw.isEmpty()) {
            try {
                double amt = Double.parseDouble(raw);
                if (amt > 0) {
                    tvPreviewAmount.setText(FormatUtils.formatKES(amt));
                    tvPreviewAmount.setTextColor(getColor(
                            isIncome ? R.color.income_green : R.color.expense_red));
                    layoutPreview.setBackgroundColor(getColor(
                            isIncome ? R.color.green_light : R.color.red_light));
                    tvPreviewLabel.setText(
                            isIncome ? "You are receiving:" : "You are spending:");
                    layoutPreview.setVisibility(View.VISIBLE);
                    return;
                }
            } catch (NumberFormatException ignored) {}
        }
        layoutPreview.setVisibility(View.GONE);
    }

    private void saveTransaction() {
        tilAmount.setError(null);
        tilDescription.setError(null);
        tilCategory.setError(null);

        String amountStr   = etAmount.getText().toString().trim();
        String description = etDescription.getText().toString().trim();
        String category    = actvCategory.getText().toString().trim();
        String note        = etNote.getText().toString().trim();

        // Validate
        if (TextUtils.isEmpty(amountStr)) {
            tilAmount.setError("Amount is required");
            return;
        }

        double amount;
        try {
            amount = Double.parseDouble(amountStr);
        } catch (NumberFormatException e) {
            tilAmount.setError("Invalid amount");
            return;
        }

        if (amount <= 0) {
            tilAmount.setError("Amount must be greater than 0");
            return;
        }
        if (TextUtils.isEmpty(description)) {
            tilDescription.setError("Description is required");
            return;
        }
        if (TextUtils.isEmpty(category)) {
            tilCategory.setError("Please select a category");
            return;
        }

        String uid  = SessionManager.getCurrentUserId();
        String type = isIncome ? "income" : "expense";

        String fullDescription = note.isEmpty()
                ? description
                : description + " — " + note;

        Transaction t = new Transaction(uid, type, category, fullDescription, amount);

        setLoading(true);

        db.collection("transactions")
                .add(t)
                .addOnSuccessListener(ref -> {
                    setLoading(false);
                    Toast.makeText(this,
                            (isIncome ? "Income" : "Expense") + " saved! ✓",
                            Toast.LENGTH_SHORT).show();
                    finish();
                })
                .addOnFailureListener(e -> {
                    setLoading(false);
                    Toast.makeText(this,
                            "Failed: " + e.getMessage(),
                            Toast.LENGTH_LONG).show();
                });
    }

    private void setLoading(boolean loading) {
        progressBar.setVisibility(loading ? View.VISIBLE : View.GONE);
        btnSave.setEnabled(!loading);
    }
}
