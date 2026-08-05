package com.example.smartwallet;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.smartwallet.models.Transaction;
import com.example.smartwallet.utils.FormatUtils;
import com.example.smartwallet.utils.SessionManager;
import com.google.android.material.button.MaterialButton;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;

import java.util.Date;

public class ProfileActivity extends AppCompatActivity {

    private TextView tvInitial, tvName, tvEmail, tvMemberBadge;
    private TextView tvStatBalance, tvStatIncome, tvStatExpenses;
    private TextView tvDetailName, tvDetailEmail, tvDetailCount, tvDetailMember;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        db = FirebaseFirestore.getInstance();

        bindViews();
        populateUserInfo();
        loadStats();
        setupLogout();
    }

    private void bindViews() {
        tvInitial       = findViewById(R.id.tvInitial);
        tvName          = findViewById(R.id.tvName);
        tvEmail         = findViewById(R.id.tvEmail);
        tvMemberBadge   = findViewById(R.id.tvMemberBadge);
        tvStatBalance   = findViewById(R.id.tvStatBalance);
        tvStatIncome    = findViewById(R.id.tvStatIncome);
        tvStatExpenses  = findViewById(R.id.tvStatExpenses);
        tvDetailName    = findViewById(R.id.tvDetailName);
        tvDetailEmail   = findViewById(R.id.tvDetailEmail);
        tvDetailCount   = findViewById(R.id.tvDetailCount);
        tvDetailMember  = findViewById(R.id.tvDetailMember);
    }

    private void populateUserInfo() {
        FirebaseUser user = SessionManager.getCurrentUser();
        if (user == null) return;

        String name  = user.getDisplayName() != null
                ? user.getDisplayName() : "User";
        String email = user.getEmail() != null
                ? user.getEmail() : "—";

        // Header
        tvInitial.setText(String.valueOf(name.charAt(0)).toUpperCase());
        tvName.setText(name);
        tvEmail.setText(email);

        // Detail rows
        tvDetailName.setText(name);
        tvDetailEmail.setText(email);

        // Member since
        long createdMillis = user.getMetadata() != null
                ? user.getMetadata().getCreationTimestamp() : 0;
        String memberDate = createdMillis > 0
                ? FormatUtils.formatDate(new Date(createdMillis)) : "—";
        tvMemberBadge.setText("Member since " + memberDate);
        tvDetailMember.setText(memberDate);
    }

    private void loadStats() {
        String uid = SessionManager.getCurrentUserId();
        if (uid == null) return;

        db.collection("transactions")
                .whereEqualTo("userId", uid)
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .get()
                .addOnSuccessListener(snapshot -> {
                    double income   = 0;
                    double expenses = 0;
                    int count = snapshot.size();

                    for (DocumentSnapshot doc : snapshot.getDocuments()) {
                        Transaction t = doc.toObject(Transaction.class);
                        if (t != null) {
                            if (t.isIncome()) income   += t.getAmount();
                            else              expenses += t.getAmount();
                        }
                    }

                    double balance = income - expenses;

                    tvStatBalance.setText(FormatUtils.formatKES(balance));
                    tvStatBalance.setTextColor(getColor(
                            balance >= 0 ? R.color.income_green : R.color.expense_red));
                    tvStatIncome.setText(FormatUtils.formatKES(income));
                    tvStatExpenses.setText(FormatUtils.formatKES(expenses));
                    tvDetailCount.setText(count + " transactions");
                });
    }

    private void setupLogout() {
        MaterialButton btnLogout = findViewById(R.id.btnLogout);
        btnLogout.setOnClickListener(v -> {
            SessionManager.logout();
            Intent intent = new Intent(this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK
                    | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
        });
    }
}
