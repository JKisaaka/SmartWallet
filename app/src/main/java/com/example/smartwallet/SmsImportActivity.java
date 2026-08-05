package com.example.smartwallet;

import android.Manifest;
import android.content.ContentResolver;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.smartwallet.adapters.TransactionAdapter;
import com.example.smartwallet.models.Transaction;
import com.example.smartwallet.utils.SessionManager;
import com.google.android.material.button.MaterialButton;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.WriteBatch;

import java.util.ArrayList;
import java.util.List;

public class SmsImportActivity extends AppCompatActivity {

    private static final int SMS_PERMISSION_CODE = 101;
    
    private TextView tvStatus, tvCount;
    private ProgressBar progressBar;
    private MaterialButton btnRequestPermission, btnImportAll;
    private RecyclerView rvSmsTransactions;
    private View layoutEmpty;
    
    private TransactionAdapter adapter;
    private final List<Transaction> smsTransactions = new ArrayList<>();
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sms_import);

        db = FirebaseFirestore.getInstance();

        // Initialize views
        tvStatus = findViewById(R.id.tvStatus);
        tvCount = findViewById(R.id.tvCount);
        progressBar = findViewById(R.id.progressBar);
        btnRequestPermission = findViewById(R.id.btnRequestPermission);
        btnImportAll = findViewById(R.id.btnImportAll);
        rvSmsTransactions = findViewById(R.id.rvSmsTransactions);
        layoutEmpty = findViewById(R.id.layoutEmpty);

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        // Setup RecyclerView
        adapter = new TransactionAdapter(this, smsTransactions);
        rvSmsTransactions.setLayoutManager(new LinearLayoutManager(this));
        rvSmsTransactions.setAdapter(adapter);

        btnRequestPermission.setOnClickListener(v -> requestSmsPermission());
        
        btnImportAll.setOnClickListener(v -> importTransactions());

        checkPermissionAndLoadSms();
    }

    private void checkPermissionAndLoadSms() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_SMS) == PackageManager.PERMISSION_GRANTED) {
            btnRequestPermission.setVisibility(View.GONE);
            loadSmsMessages();
        } else {
            btnRequestPermission.setVisibility(View.VISIBLE);
            tvStatus.setText("Permission required to read SMS");
        }
    }

    private void requestSmsPermission() {
        ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.READ_SMS}, SMS_PERMISSION_CODE);
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == SMS_PERMISSION_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                btnRequestPermission.setVisibility(View.GONE);
                loadSmsMessages();
            } else {
                Toast.makeText(this, "Permission denied", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void loadSmsMessages() {
        smsTransactions.clear();
        progressBar.setVisibility(View.VISIBLE);
        tvStatus.setText("Scanning inbox...");

        String userId = SessionManager.getCurrentUserId();
        ContentResolver contentResolver = getContentResolver();
        Cursor cursor = contentResolver.query(
                Uri.parse("content://sms/inbox"),
                null, null, null, "date DESC");

        if (cursor != null && cursor.moveToFirst()) {
            int bodyIndex = cursor.getColumnIndex("body");
            int addressIndex = cursor.getColumnIndex("address");

            do {
                String address = cursor.getString(addressIndex);
                String body = cursor.getString(bodyIndex);

                if (MpesaSmsParser.isMpesaSms(address)) {
                    Transaction t = MpesaSmsParser.parse(body, userId);
                    if (t != null) {
                        smsTransactions.add(t);
                    }
                }
            } while (cursor.moveToNext());
            cursor.close();
        }

        progressBar.setVisibility(View.GONE);
        updateUI();
    }

    private void updateUI() {
        if (smsTransactions.isEmpty()) {
            layoutEmpty.setVisibility(View.VISIBLE);
            rvSmsTransactions.setVisibility(View.GONE);
            btnImportAll.setVisibility(View.GONE);
            tvCount.setText("No transactions found");
        } else {
            layoutEmpty.setVisibility(View.GONE);
            rvSmsTransactions.setVisibility(View.VISIBLE);
            btnImportAll.setVisibility(View.VISIBLE);
            tvCount.setText("Found " + smsTransactions.size() + " transactions");
            adapter.notifyDataSetChanged();
        }
        tvStatus.setText("Scan complete");
    }

    private void importTransactions() {
        if (smsTransactions.isEmpty()) return;

        btnImportAll.setEnabled(false);
        btnImportAll.setText("Importing...");
        
        WriteBatch batch = db.batch();
        for (Transaction t : smsTransactions) {
            batch.set(db.collection("transactions").document(), t);
        }

        batch.commit().addOnSuccessListener(aVoid -> {
            Toast.makeText(SmsImportActivity.this, "Successfully imported " + smsTransactions.size() + " transactions", Toast.LENGTH_LONG).show();
            finish();
        }).addOnFailureListener(e -> {
            Toast.makeText(SmsImportActivity.this, "Failed to import: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            btnImportAll.setEnabled(true);
            btnImportAll.setText("Import All Transactions");
        });
    }
}
