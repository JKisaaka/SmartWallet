package com.example.smartwallet;

import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.example.smartwallet.models.Transaction;
import com.example.smartwallet.utils.FormatUtils;
import com.example.smartwallet.utils.SessionManager;
import com.github.mikephil.charting.charts.BarChart;
import com.github.mikephil.charting.charts.PieChart;
import com.github.mikephil.charting.components.Legend;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.data.BarData;
import com.github.mikephil.charting.data.BarDataSet;
import com.github.mikephil.charting.data.BarEntry;
import com.github.mikephil.charting.data.PieData;
import com.github.mikephil.charting.data.PieDataSet;
import com.github.mikephil.charting.data.PieEntry;
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter;
import com.github.mikephil.charting.utils.ColorTemplate;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

// Fixed filename casing
public class chartsActivity extends AppCompatActivity {

    private PieChart pieChart;
    private BarChart barChart;
    private ProgressBar progressBar;
    private TextView tvTotalSpent, tvTopCategory, tvMonthLabel;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_charts);

        db = FirebaseFirestore.getInstance();

        bindViews();
        loadChartData();

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
    }

    private void bindViews() {
        pieChart      = findViewById(R.id.pieChart);
        barChart      = findViewById(R.id.barChart);
        progressBar   = findViewById(R.id.progressBar);
        tvTotalSpent  = findViewById(R.id.tvTotalSpent);
        tvTopCategory = findViewById(R.id.tvTopCategory);
        tvMonthLabel  = findViewById(R.id.tvMonthLabel);

        // Set current month label
        Calendar cal = Calendar.getInstance();
        String[] months = {"January","February","March","April","May","June",
                "July","August","September","October","November","December"};
        tvMonthLabel.setText(months[cal.get(Calendar.MONTH)]
                + " " + cal.get(Calendar.YEAR));
    }

    private void loadChartData() {
        String uid = SessionManager.getCurrentUserId();
        if (uid == null) return;

        progressBar.setVisibility(View.VISIBLE);

        db.collection("transactions")
                .whereEqualTo("userId", uid)
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .get()
                .addOnSuccessListener(snapshot -> {
                    progressBar.setVisibility(View.GONE);

                    // Category totals for pie chart (expenses only)
                    Map<String, Double> categoryTotals = new HashMap<>();

                    // Monthly totals for bar chart (last 6 months)
                    Map<Integer, Double> monthlyIncome   = new HashMap<>();
                    Map<Integer, Double> monthlyExpenses = new HashMap<>();

                    double totalSpent = 0;

                    Calendar now = Calendar.getInstance();
                    int currentMonth = now.get(Calendar.MONTH);
                    int currentYear  = now.get(Calendar.YEAR);

                    for (DocumentSnapshot doc : snapshot.getDocuments()) {
                        Transaction t = doc.toObject(Transaction.class);
                        if (t == null) continue;

                        // ── Pie chart data (expense categories) ──
                        if (!t.isIncome()) {
                            totalSpent += t.getAmount();
                            String cat = t.getCategory() != null
                                    ? t.getCategory() : "Other";
                            categoryTotals.put(cat,
                                    categoryTotals.getOrDefault(cat, 0.0)
                                            + t.getAmount());
                        }

                        // ── Bar chart data (last 6 months) ──
                        if (t.getCreatedAt() != null) {
                            Calendar txCal = Calendar.getInstance();
                            txCal.setTime(t.getCreatedAt());
                            int txMonth = txCal.get(Calendar.MONTH);
                            int txYear  = txCal.get(Calendar.YEAR);

                            // Only include last 6 months
                            int monthDiff = (currentYear - txYear) * 12
                                    + (currentMonth - txMonth);
                            if (monthDiff >= 0 && monthDiff < 6) {
                                int key = 5 - monthDiff; // 0=oldest, 5=current
                                if (t.isIncome()) {
                                    monthlyIncome.put(key,
                                            monthlyIncome.getOrDefault(key, 0.0)
                                                    + t.getAmount());
                                } else {
                                    monthlyExpenses.put(key,
                                            monthlyExpenses.getOrDefault(key, 0.0)
                                                    + t.getAmount());
                                }
                            }
                        }
                    }

                    // Update summary
                    tvTotalSpent.setText(FormatUtils.formatKES(totalSpent));

                    // Top category
                    String topCat = "None";
                    double topAmt = 0;
                    for (Map.Entry<String, Double> e : categoryTotals.entrySet()) {
                        if (e.getValue() > topAmt) {
                            topAmt = e.getValue();
                            topCat = e.getKey();
                        }
                    }
                    tvTopCategory.setText(topCat);

                    setupPieChart(categoryTotals);
                    setupBarChart(monthlyIncome, monthlyExpenses, currentMonth);
                });
    }

    // ── PIE CHART ─────────────────────────────────────────────────────
    private void setupPieChart(Map<String, Double> categoryTotals) {
        if (categoryTotals.isEmpty()) {
            pieChart.setVisibility(View.GONE);
            return;
        }

        List<PieEntry> entries = new ArrayList<>();
        for (Map.Entry<String, Double> e : categoryTotals.entrySet()) {
            if (e.getValue() > 0) {
                entries.add(new PieEntry(e.getValue().floatValue(), e.getKey()));
            }
        }

        PieDataSet dataSet = new PieDataSet(entries, "");
        dataSet.setColors(
                Color.parseColor("#4CAF50"),
                Color.parseColor("#F44336"),
                Color.parseColor("#2196F3"),
                Color.parseColor("#FF9800"),
                Color.parseColor("#9C27B0"),
                Color.parseColor("#00BCD4"),
                Color.parseColor("#8BC34A"),
                Color.parseColor("#FF5722"),
                Color.parseColor("#607D8B"),
                Color.parseColor("#E91E63")
        );
        dataSet.setValueTextSize(11f);
        dataSet.setValueTextColor(Color.WHITE);
        dataSet.setSliceSpace(3f);
        dataSet.setSelectionShift(6f);

        PieData data = new PieData(dataSet);

        pieChart.setData(data);
        pieChart.setDrawHoleEnabled(true);
        pieChart.setHoleColor(Color.WHITE);
        pieChart.setHoleRadius(45f);
        pieChart.setTransparentCircleRadius(50f);
        pieChart.setDrawCenterText(true);
        pieChart.setCenterText("Expenses\nby Category");
        pieChart.setCenterTextSize(13f);
        pieChart.setCenterTextColor(
                ContextCompat.getColor(this, R.color.green_700));
        pieChart.getDescription().setEnabled(false);
        pieChart.setEntryLabelTextSize(10f);
        pieChart.setEntryLabelColor(Color.WHITE);
        pieChart.animateY(1000);

        Legend legend = pieChart.getLegend();
        legend.setVerticalAlignment(Legend.LegendVerticalAlignment.BOTTOM);
        legend.setHorizontalAlignment(Legend.LegendHorizontalAlignment.CENTER);
        legend.setOrientation(Legend.LegendOrientation.HORIZONTAL);
        legend.setDrawInside(false);
        legend.setTextSize(11f);
        legend.setFormSize(10f);
        legend.setXEntrySpace(12f);
        legend.setWordWrapEnabled(true);

        pieChart.invalidate();
    }

    // ── BAR CHART ─────────────────────────────────────────────────────
    private void setupBarChart(Map<Integer, Double> monthlyIncome,
                               Map<Integer, Double> monthlyExpenses,
                               int currentMonth) {

        List<BarEntry> incomeEntries   = new ArrayList<>();
        List<BarEntry> expenseEntries  = new ArrayList<>();

        Calendar cal = Calendar.getInstance();
        String[] monthLabels = new String[6];
        String[] allMonths = {"Jan","Feb","Mar","Apr","May","Jun",
                "Jul","Aug","Sep","Oct","Nov","Dec"};

        for (int i = 0; i < 6; i++) {
            int monthIndex = (currentMonth - 5 + i + 12) % 12;
            monthLabels[i] = allMonths[monthIndex];

            float income   = monthlyIncome.getOrDefault(i, 0.0).floatValue();
            float expenses = monthlyExpenses.getOrDefault(i, 0.0).floatValue();

            incomeEntries.add(new BarEntry(i * 2f, income));
            expenseEntries.add(new BarEntry(i * 2f + 0.5f, expenses));
        }

        BarDataSet incomeSet = new BarDataSet(incomeEntries, "Income");
        incomeSet.setColor(ContextCompat.getColor(this, R.color.income_green));
        incomeSet.setValueTextSize(9f);
        incomeSet.setValueTextColor(Color.DKGRAY);

        BarDataSet expenseSet = new BarDataSet(expenseEntries, "Expenses");
        expenseSet.setColor(ContextCompat.getColor(this, R.color.expense_red));
        expenseSet.setValueTextSize(9f);
        expenseSet.setValueTextColor(Color.DKGRAY);

        BarData barData = new BarData(incomeSet, expenseSet);
        barData.setBarWidth(0.45f);

        barChart.setData(barData);
        barChart.getDescription().setEnabled(false);
        barChart.setDrawGridBackground(false);
        barChart.setDrawBarShadow(false);
        barChart.setFitBars(true);
        barChart.animateY(1000);
        barChart.setScaleEnabled(false);
        barChart.setPinchZoom(false);

        // X axis labels
        String[] xLabels = new String[12];
        for (int i = 0; i < 6; i++) {
            xLabels[i * 2]     = monthLabels[i];
            xLabels[i * 2 + 1] = "";
        }

        XAxis xAxis = barChart.getXAxis();
        xAxis.setValueFormatter(new IndexAxisValueFormatter(xLabels));
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
        xAxis.setDrawGridLines(false);
        xAxis.setGranularity(1f);
        xAxis.setTextSize(11f);

        barChart.getAxisLeft().setDrawGridLines(true);
        barChart.getAxisLeft().setTextSize(9f);
        barChart.getAxisRight().setEnabled(false);

        Legend legend = barChart.getLegend();
        legend.setVerticalAlignment(Legend.LegendVerticalAlignment.TOP);
        legend.setHorizontalAlignment(Legend.LegendHorizontalAlignment.RIGHT);
        legend.setTextSize(11f);

        barChart.invalidate();
    }
}
