package com.example.smartwallet;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.smartwallet.adapters.TransactionAdapter;
import com.example.smartwallet.models.Transaction;
import com.example.smartwallet.utils.FormatUtils;
import com.example.smartwallet.utils.SessionManager;
import com.google.android.material.chip.Chip;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;

import java.util.ArrayList;
import java.util.List;

public class TransactionsActivity extends AppCompatActivity {

    private RecyclerView rvTransactions;
    private TransactionAdapter adapter;
    private final List<Transaction> allTransactions  = new ArrayList<>();
    private final List<Transaction> filteredList     = new ArrayList<>();

    private TextView tvTotalIncome, tvTotalExpenses, tvCount;
    private LinearLayout layoutEmpty;
    private ProgressBar progressBar;

    private Chip chipAll, chipIncome, chipExpense;
    private String currentFilter = "all"; // "all" | "income" | "expense"

    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_transactions);

        db = FirebaseFirestore.getInstance();

        bindViews();
        setupRecyclerView();
        setupChips();
        setupBackButton();
        loadTransactions();
    }

    private void bindViews() {
        rvTransactions  = findViewById(R.id.rvTransactions);
        tvTotalIncome   = findViewById(R.id.tvTotalIncome);
        tvTotalExpenses = findViewById(R.id.tvTotalExpenses);
        tvCount         = findViewById(R.id.tvCount);
        layoutEmpty     = findViewById(R.id.layoutEmpty);
        progressBar     = findViewById(R.id.progressBar);
        chipAll         = findViewById(R.id.chipAll);
        chipIncome      = findViewById(R.id.chipIncome);
        chipExpense     = findViewById(R.id.chipExpense);
    }

    private void setupRecyclerView() {
        adapter = new TransactionAdapter(this, filteredList);
        rvTransactions.setLayoutManager(new LinearLayoutManager(this));
        rvTransactions.setAdapter(adapter);
    }

    private void setupChips() {
        chipAll.setOnClickListener(v -> {
            currentFilter = "all";
            applyFilter();
        });
        chipIncome.setOnClickListener(v -> {
            currentFilter = "income";
            applyFilter();
        });
        chipExpense.setOnClickListener(v -> {
            currentFilter = "expense";
            applyFilter();
        });
    }

    private void setupBackButton() {
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
    }

    private void loadTransactions() {
        String uid = SessionManager.getCurrentUserId();
        if (uid == null) return;

        progressBar.setVisibility(View.VISIBLE);

        // Real-time listener — updates list instantly when data changes
        db.collection("transactions")
                .whereEqualTo("userId", uid)
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .addSnapshotListener((snapshot, error) -> {
                    progressBar.setVisibility(View.GONE);
                    if (error != null || snapshot == null) return;

                    allTransactions.clear();
                    double totalIncome = 0, totalExpenses = 0;

                    for (DocumentSnapshot doc : snapshot.getDocuments()) {
                        Transaction t = doc.toObject(Transaction.class);
                        if (t != null) {
                            t.setId(doc.getId());
                            allTransactions.add(t);
                            if (t.isIncome()) totalIncome   += t.getAmount();
                            else              totalExpenses += t.getAmount();
                        }
                    }

                    // Update summary bar
                    tvTotalIncome.setText(FormatUtils.formatKES(totalIncome));
                    tvTotalExpenses.setText(FormatUtils.formatKES(totalExpenses));
                    tvCount.setText(String.valueOf(allTransactions.size()));

                    applyFilter();
                });
    }

    private void applyFilter() {
        filteredList.clear();

        for (Transaction t : allTransactions) {
            if (currentFilter.equals("all")) {
                filteredList.add(t);
            } else if (currentFilter.equals("income") && t.isIncome()) {
                filteredList.add(t);
            } else if (currentFilter.equals("expense") && !t.isIncome()) {
                filteredList.add(t);
            }
        }

        adapter.notifyDataSetChanged();

        boolean empty = filteredList.isEmpty();
        layoutEmpty.setVisibility(empty ? View.VISIBLE : View.GONE);
        rvTransactions.setVisibility(empty ? View.GONE : View.VISIBLE);
    }
}