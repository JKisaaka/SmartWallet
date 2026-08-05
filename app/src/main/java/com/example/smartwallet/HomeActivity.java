package com.example.smartwallet;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.smartwallet.adapters.TransactionAdapter;
import com.example.smartwallet.models.Transaction;
import com.example.smartwallet.utils.FormatUtils;
import com.example.smartwallet.utils.SessionManager;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import java.util.ArrayList;
import java.util.List;
import com.google.android.material.button.MaterialButton;

public class HomeActivity extends AppCompatActivity {

    private TextView tvWelcome, tvBalance, tvIncome, tvExpenses, tvEmpty, tvSeeAll;
    private RecyclerView rvTransactions;
    private TransactionAdapter adapter;
    private final List<Transaction> transactionList = new ArrayList<>();
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        db = FirebaseFirestore.getInstance();

        // Views
        tvWelcome      = findViewById(R.id.tvWelcome);
        tvBalance      = findViewById(R.id.tvBalance);
        tvIncome       = findViewById(R.id.tvIncome);
        tvExpenses     = findViewById(R.id.tvExpenses);
        tvEmpty        = findViewById(R.id.tvEmpty);
        tvSeeAll       = findViewById(R.id.tvSeeAll);
        rvTransactions = findViewById(R.id.rvTransactions);
        MaterialButton btnImportSms = findViewById(R.id.btnImportSms);
        MaterialButton btnCharts = findViewById(R.id.btnCharts);

        // Charts button
        if (btnCharts != null) {
            btnCharts.setOnClickListener(v ->
                    startActivity(new Intent(this, chartsActivity.class)));
        }

        // Welcome
        String name = SessionManager.getCurrentUserName();
        tvWelcome.setText("Hi, " + FormatUtils.getFirstName(name) + " 👋");

        // RecyclerView
        adapter = new TransactionAdapter(this, transactionList);
        rvTransactions.setLayoutManager(new LinearLayoutManager(this));
        rvTransactions.setAdapter(adapter);
        rvTransactions.setNestedScrollingEnabled(false);

        // FAB → Add Transaction
        FloatingActionButton fab = findViewById(R.id.fab);
        if (fab != null) {
            fab.setOnClickListener(v ->
                    startActivity(new Intent(this, AddTransactionActivity.class)));
        }

        // Import SMS
        if (btnImportSms != null) {
            btnImportSms.setOnClickListener(v ->
                    startActivity(new Intent(this, SmsImportActivity.class)));
        }

        // See All
        tvSeeAll.setOnClickListener(v ->
                startActivity(new Intent(this, TransactionsActivity.class)));

        // Bottom nav
        BottomNavigationView bottomNav = findViewById(R.id.bottomNav);
        if (bottomNav != null) {
            bottomNav.setSelectedItemId(R.id.nav_home);
            bottomNav.setOnItemSelectedListener(item -> {
                int id = item.getItemId();
                if (id == R.id.nav_transactions) {
                    startActivity(new Intent(this, TransactionsActivity.class));
                    overridePendingTransition(0, 0);
                    return true;
                } else if (id == R.id.nav_profile) {
                    startActivity(new Intent(this, ProfileActivity.class));
                    overridePendingTransition(0, 0);
                    return true;
                }
                return true;
            });
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadDashboard();
    }

    private void loadDashboard() {
        String uid = SessionManager.getCurrentUserId();
        if (uid == null) return;

        db.collection("transactions")
                .whereEqualTo("userId", uid)
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(10)
                .get()
                .addOnSuccessListener(snapshot -> {
                    transactionList.clear();
                    double totalIncome = 0, totalExpenses = 0;

                    for (DocumentSnapshot doc : snapshot.getDocuments()) {
                        Transaction t = doc.toObject(Transaction.class);
                        if (t != null) {
                            t.setId(doc.getId());
                            transactionList.add(t);
                            if (t.isIncome()) totalIncome   += t.getAmount();
                            else              totalExpenses += t.getAmount();
                        }
                    }

                    double balance = totalIncome - totalExpenses;
                    tvBalance.setText(FormatUtils.formatKES(balance));
                    tvIncome.setText(FormatUtils.formatKES(totalIncome));
                    tvExpenses.setText(FormatUtils.formatKES(totalExpenses));

                    adapter.notifyDataSetChanged();

                    boolean empty = transactionList.isEmpty();
                    tvEmpty.setVisibility(empty ? View.VISIBLE : View.GONE);
                    rvTransactions.setVisibility(empty ? View.GONE : View.VISIBLE);
                })
                .addOnFailureListener(e -> {
                    // Firestore composite index required for this query
                });
    }
}
