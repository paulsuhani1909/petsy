package com.petsy.app;

import android.os.Bundle;
import android.text.InputType;
import android.view.View;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

/** Accessories and food stock. */
public class ProductsActivity extends AppCompatActivity {

    private PetDBHelper db;
    private RequestAdapter adapter;
    private TextView tvEmpty, tvSub;
    private List<Product> products = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (!AuthHelper.requireLogin(this)) return;
        setContentView(R.layout.activity_simple_list);

        db = new PetDBHelper(this);
        ((TextView) findViewById(R.id.tvHeaderTitle)).setText("Accessories and food");
        tvSub = findViewById(R.id.tvHeaderSub);
        tvEmpty = findViewById(R.id.tvEmpty);
        tvEmpty.setText("No products yet");
        TextView back = findViewById(R.id.tvHeaderBack);
        back.setVisibility(View.VISIBLE);
        back.setOnClickListener(v -> finish());

        RecyclerView recycler = findViewById(R.id.recyclerList);
        recycler.setLayoutManager(new LinearLayoutManager(this));
        adapter = new RequestAdapter(this::showActions);
        recycler.setAdapter(adapter);

        findViewById(R.id.fabAddItem).setOnClickListener(v -> ProductDialog.show(this, null, this::load));
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (db != null) load();
    }

    private void load() {
        products = db.getProducts();
        List<RequestAdapter.Row> rows = new ArrayList<>();
        int low = 0;
        for (Product p : products) {
            RequestAdapter.Row r = new RequestAdapter.Row();
            r.id = p.id;
            r.title = p.name;
            r.subtitle = p.category + "  ·  " + Fmt.rupees(p.price);
            boolean isLow = p.quantity <= p.lowLimit;
            if (isLow) low++;
            r.status = (isLow ? "Low: " : "Stock: ") + p.quantity;
            rows.add(r);
        }
        adapter.setItems(rows);
        tvSub.setText(products.size() + " products" + (low > 0 ? "  ·  " + low + " low" : ""));
        tvEmpty.setVisibility(rows.isEmpty() ? View.VISIBLE : View.GONE);
    }

    private Product find(long id) {
        for (Product p : products) if (p.id == id) return p;
        return null;
    }

    private void showActions(RequestAdapter.Row row) {
        Product p = find(row.id);
        if (p == null) return;
        boolean admin = Keys.ROLE_ADMIN.equals(Session.role);
        List<String> labels = new ArrayList<>();
        labels.add("Edit");
        labels.add("Add stock");
        if (admin) labels.add("Delete");

        new AlertDialog.Builder(this)
                .setTitle(p.name)
                .setItems(labels.toArray(new String[0]), (d, which) -> {
                    String choice = labels.get(which);
                    if (choice.equals("Edit")) {
                        ProductDialog.show(this, p, this::load);
                    } else if (choice.equals("Add stock")) {
                        askStock(p);
                    } else {
                        new AlertDialog.Builder(this)
                                .setTitle("Delete product?")
                                .setMessage("Remove " + p.name + " from the stock list?")
                                .setPositiveButton("Delete", (dd, w) -> {
                                    db.deleteProduct(p.id);
                                    load();
                                })
                                .setNegativeButton("Cancel", null)
                                .show();
                    }
                })
                .setNegativeButton("Close", null)
                .show();
    }

    private void askStock(Product p) {
        EditText input = new EditText(this);
        input.setInputType(InputType.TYPE_CLASS_NUMBER);
        input.setHint("Quantity to add");
        FrameLayout box = new FrameLayout(this);
        int pad = (int) (20 * getResources().getDisplayMetrics().density);
        box.setPadding(pad, pad / 2, pad, 0);
        box.addView(input);

        new AlertDialog.Builder(this)
                .setTitle("Add stock: " + p.name)
                .setView(box)
                .setPositiveButton("Add", (d, w) -> {
                    try {
                        int qty = Integer.parseInt(input.getText().toString().trim());
                        if (qty > 0) {
                            db.addStock(p.id, qty);
                            load();
                        }
                    } catch (NumberFormatException e) {
                        Toast.makeText(this, "Enter a number", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}
