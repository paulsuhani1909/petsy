package com.petsy.app;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class CustomersActivity extends AppCompatActivity {

    private PetDBHelper db;
    private CustomerAdapter adapter;
    private TextView tvSub, tvEmpty;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_customers);

        db = new PetDBHelper(this);
        ((TextView) findViewById(R.id.tvHeaderTitle)).setText("Customers");
        tvSub = findViewById(R.id.tvHeaderSub);
        tvEmpty = findViewById(R.id.tvEmpty);

        RecyclerView recycler = findViewById(R.id.recyclerCustomers);
        recycler.setLayoutManager(new LinearLayoutManager(this));
        adapter = new CustomerAdapter(customer -> {
            Intent intent = new Intent(this, CustomerDetailActivity.class);
            intent.putExtra(Keys.CUSTOMER_ID, customer.id);
            startActivity(intent);
        });
        recycler.setAdapter(adapter);

        findViewById(R.id.fabAddCustomer).setOnClickListener(v ->
                CustomerDialog.show(this, null, this::loadCustomers));
        NavHelper.setup(this, R.id.navCustomers);
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadCustomers();
    }

    private void loadCustomers() {
        List<Customer> list = db.getCustomers();
        adapter.setItems(list);
        tvSub.setText(list.size() + (list.size() == 1 ? " customer" : " customers"));
        tvEmpty.setVisibility(list.isEmpty() ? View.VISIBLE : View.GONE);
    }
}
