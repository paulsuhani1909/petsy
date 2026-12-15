package com.petsy.app;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class SalesActivity extends AppCompatActivity {

    private PetDBHelper db;
    private SaleAdapter adapter;
    private TextView tvSub, tvEmpty;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sales);

        db = new PetDBHelper(this);
        ((TextView) findViewById(R.id.tvHeaderTitle)).setText("Sales");
        tvSub = findViewById(R.id.tvHeaderSub);
        tvEmpty = findViewById(R.id.tvEmpty);

        RecyclerView recycler = findViewById(R.id.recyclerSales);
        recycler.setLayoutManager(new LinearLayoutManager(this));
        adapter = new SaleAdapter(sale -> {
            Intent intent = new Intent(this, InvoiceActivity.class);
            intent.putExtra(Keys.SALE_ID, sale.id);
            startActivity(intent);
        });
        recycler.setAdapter(adapter);

        findViewById(R.id.fabNewSale).setOnClickListener(v ->
                startActivity(new Intent(this, NewSaleActivity.class)));
        NavHelper.setup(this, R.id.navSales);
    }

    @Override
    protected void onResume() {
        super.onResume();
        List<Sale> sales = db.getSales(0);
        adapter.setItems(sales);
        tvSub.setText("Today: " + Fmt.rupees(db.todayTotal()));
        tvEmpty.setVisibility(sales.isEmpty() ? View.VISIBLE : View.GONE);
    }
}
