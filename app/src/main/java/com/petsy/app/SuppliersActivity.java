package com.petsy.app;

import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.textfield.TextInputEditText;

import java.util.ArrayList;
import java.util.List;

/** Suppliers and the purchases made from them. A purchase adds to the product's stock. */
public class SuppliersActivity extends AppCompatActivity {

    private PetDBHelper db;
    private RequestAdapter adapter;
    private TextView tvEmpty, tvSub;
    private boolean showPurchases = false;
    private List<Supplier> suppliers = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (!AuthHelper.requireLogin(this)) return;
        setContentView(R.layout.activity_simple_list);

        db = new PetDBHelper(this);
        ((TextView) findViewById(R.id.tvHeaderTitle)).setText("Suppliers");
        tvSub = findViewById(R.id.tvHeaderSub);
        tvEmpty = findViewById(R.id.tvEmpty);
        TextView back = findViewById(R.id.tvHeaderBack);
        back.setVisibility(View.VISIBLE);
        back.setOnClickListener(v -> finish());

        ChipGroup tabs = findViewById(R.id.chipTabs);
        tabs.setVisibility(View.VISIBLE);
        ((Chip) findViewById(R.id.chipFirst)).setText("Suppliers");
        ((Chip) findViewById(R.id.chipSecond)).setText("Purchases");
        tabs.setOnCheckedStateChangeListener((group, ids) -> {
            if (ids.isEmpty()) return;
            showPurchases = ids.get(0) == R.id.chipSecond;
            load();
        });

        RecyclerView recycler = findViewById(R.id.recyclerList);
        recycler.setLayoutManager(new LinearLayoutManager(this));
        adapter = new RequestAdapter(this::onRowClick);
        recycler.setAdapter(adapter);

        findViewById(R.id.fabAddItem).setOnClickListener(v -> {
            if (showPurchases) showPurchaseDialog();
            else SupplierDialog.show(this, null, this::load);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (db != null) load();
    }

    private void load() {
        suppliers = db.getSuppliers();
        List<RequestAdapter.Row> rows = new ArrayList<>();
        if (showPurchases) {
            for (Purchase p : db.getPurchases()) {
                RequestAdapter.Row r = new RequestAdapter.Row();
                r.id = p.id;
                r.appointment = true; // marks a purchase row
                r.title = p.productName + " ×" + p.quantity;
                r.subtitle = p.supplierName + "  ·  " + Fmt.date(p.createdAt);
                r.status = Fmt.rupees(p.quantity * p.unitCost);
                rows.add(r);
            }
            tvEmpty.setText("No purchases yet");
            tvSub.setText(rows.size() + " purchases");
        } else {
            for (Supplier s : suppliers) {
                RequestAdapter.Row r = new RequestAdapter.Row();
                r.id = s.id;
                r.title = s.name;
                String contact = (s.phone == null ? "" : s.phone)
                        + (s.email == null || s.email.isEmpty() ? "" : "  ·  " + s.email);
                r.subtitle = contact.isEmpty() ? "No contact details" : contact;
                r.status = "";
                rows.add(r);
            }
            tvEmpty.setText("No suppliers yet");
            tvSub.setText(rows.size() + " suppliers");
        }
        adapter.setItems(rows);
        tvEmpty.setVisibility(rows.isEmpty() ? View.VISIBLE : View.GONE);
    }

    private void onRowClick(RequestAdapter.Row row) {
        if (row.appointment) return; // purchases are a history list
        Supplier supplier = null;
        for (Supplier s : suppliers) if (s.id == row.id) supplier = s;
        if (supplier == null) return;
        final Supplier chosen = supplier;

        boolean admin = Keys.ROLE_ADMIN.equals(Session.role);
        List<String> labels = new ArrayList<>();
        labels.add("Edit");
        if (admin) labels.add("Delete");
        new AlertDialog.Builder(this)
                .setTitle(chosen.name)
                .setItems(labels.toArray(new String[0]), (d, which) -> {
                    if (labels.get(which).equals("Edit")) {
                        SupplierDialog.show(this, chosen, this::load);
                    } else {
                        db.deleteSupplier(chosen.id);
                        load();
                    }
                })
                .setNegativeButton("Close", null)
                .show();
    }

    private void showPurchaseDialog() {
        List<Supplier> sup = db.getSuppliers();
        List<Product> prod = db.getProducts();
        if (sup.isEmpty()) {
            Toast.makeText(this, "Add a supplier first", Toast.LENGTH_SHORT).show();
            return;
        }
        if (prod.isEmpty()) {
            Toast.makeText(this, "Add a product first", Toast.LENGTH_SHORT).show();
            return;
        }

        View view = getLayoutInflater().inflate(R.layout.dialog_purchase, null);
        Spinner spSupplier = view.findViewById(R.id.spSupplier);
        Spinner spProduct = view.findViewById(R.id.spProduct);
        TextInputEditText etQty = view.findViewById(R.id.etBuyQty);
        TextInputEditText etCost = view.findViewById(R.id.etBuyCost);

        List<String> supNames = new ArrayList<>();
        for (Supplier s : sup) supNames.add(s.name);
        List<String> prodNames = new ArrayList<>();
        for (Product p : prod) prodNames.add(p.name);
        spSupplier.setAdapter(spinnerAdapter(supNames));
        spProduct.setAdapter(spinnerAdapter(prodNames));

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle("Record purchase")
                .setView(view)
                .setPositiveButton("Save", null)
                .setNegativeButton("Cancel", null)
                .create();
        dialog.setOnShowListener(d -> dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(b -> {
            int qty;
            double cost;
            try {
                qty = Integer.parseInt(String.valueOf(etQty.getText()).trim());
            } catch (NumberFormatException e) {
                etQty.setError("Enter a quantity");
                return;
            }
            try {
                cost = Double.parseDouble(String.valueOf(etCost.getText()).trim());
            } catch (NumberFormatException e) {
                etCost.setError("Enter the cost per item");
                return;
            }
            if (qty <= 0) {
                etQty.setError("Must be more than 0");
                return;
            }
            Supplier s = sup.get(spSupplier.getSelectedItemPosition());
            Product p = prod.get(spProduct.getSelectedItemPosition());
            Purchase purchase = new Purchase();
            purchase.supplierId = s.id;
            purchase.supplierName = s.name;
            purchase.productId = p.id;
            purchase.productName = p.name;
            purchase.quantity = qty;
            purchase.unitCost = cost;
            purchase.createdAt = System.currentTimeMillis();
            db.addPurchase(purchase);
            Toast.makeText(this, "Purchase saved, stock updated", Toast.LENGTH_SHORT).show();
            dialog.dismiss();
            load();
        }));
        dialog.show();
    }

    private ArrayAdapter<String> spinnerAdapter(List<String> names) {
        ArrayAdapter<String> a = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, names);
        a.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        return a;
    }
}
