package com.petsy.app;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.chip.ChipGroup;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class DashboardActivity extends AppCompatActivity {

    private PetDBHelper db;
    private BarChartView salesChart;
    private HBarChartView topChart, stockChart;
    private TextView tvSalesTitle;
    private int mode = Stats.DAILY;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        db = new PetDBHelper(this);
        ((TextView) findViewById(R.id.tvHeaderTitle)).setText("Dashboard");
        ((TextView) findViewById(R.id.tvHeaderSub)).setText("Sales and stock at a glance");

        salesChart = findViewById(R.id.salesChart);
        topChart = findViewById(R.id.topChart);
        stockChart = findViewById(R.id.stockChart);
        tvSalesTitle = findViewById(R.id.tvSalesTitle);

        ChipGroup chips = findViewById(R.id.chipPeriod);
        chips.setOnCheckedStateChangeListener((group, ids) -> {
            if (ids.isEmpty()) return;
            int id = ids.get(0);
            if (id == R.id.chipWeekly) mode = Stats.WEEKLY;
            else if (id == R.id.chipMonthly) mode = Stats.MONTHLY;
            else mode = Stats.DAILY;
            load();
        });

        findViewById(R.id.btnReports).setOnClickListener(v ->
                startActivity(new Intent(this, ReportsActivity.class)));
        findViewById(R.id.btnProducts).setOnClickListener(v ->
                startActivity(new Intent(this, ProductsActivity.class)));
        findViewById(R.id.btnSuppliers).setOnClickListener(v ->
                startActivity(new Intent(this, SuppliersActivity.class)));
        View btnStaff = findViewById(R.id.btnStaff);
        if (Keys.ROLE_ADMIN.equals(Session.role)) {
            btnStaff.setOnClickListener(v -> startActivity(new Intent(this, StaffActivity.class)));
        } else {
            btnStaff.setVisibility(View.GONE);
        }
        NavHelper.setup(this, R.id.navDashboard);
    }

    @Override
    protected void onResume() {
        super.onResume();
        load();
    }

    private void load() {
        List<Sale> sales = db.getSales(0);

        ((TextView) findViewById(R.id.tvToday)).setText(Fmt.rupees(Stats.sumSince(sales, Stats.startOfToday())));
        ((TextView) findViewById(R.id.tvMonth)).setText(Fmt.rupees(Stats.sumSince(sales, Stats.startOfMonth())));
        ((TextView) findViewById(R.id.tvRevenue)).setText(Fmt.rupees(Stats.sumSince(sales, 0)));

        Map<String, Integer> stock = db.getCategoryStock();
        int inStock = 0;
        List<String> stockLabels = new ArrayList<>();
        List<Double> stockValues = new ArrayList<>();
        for (Map.Entry<String, Integer> e : stock.entrySet()) {
            inStock += e.getValue();
            stockLabels.add(e.getKey());
            stockValues.add((double) e.getValue());
        }
        ((TextView) findViewById(R.id.tvStock)).setText(String.valueOf(inStock));
        stockChart.setData(stockLabels, stockValues, false);

        Stats.Series series = Stats.series(sales, mode);
        salesChart.setData(series.labels, series.values);
        tvSalesTitle.setText(mode == Stats.DAILY ? "Sales: last 7 days"
                : mode == Stats.WEEKLY ? "Sales: last 8 weeks" : "Sales: last 6 months");

        List<String> topLabels = new ArrayList<>();
        List<Double> topValues = new ArrayList<>();
        for (CategorySales cs : db.getCategorySales()) {
            topLabels.add(cs.name);
            topValues.add(cs.revenue);
        }
        topChart.setData(topLabels, topValues, true);
    }
}
