package com.petsy.app;

import android.app.Activity;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Spinner;

import androidx.appcompat.app.AlertDialog;

import com.google.android.material.textfield.TextInputEditText;

/** Add / edit an accessory or food product. */
public final class ProductDialog {

    private ProductDialog() {}

    public static void show(Activity activity, Product existing, Runnable onSaved) {
        View view = activity.getLayoutInflater().inflate(R.layout.dialog_product, null);
        TextInputEditText etName = view.findViewById(R.id.etPName);
        TextInputEditText etPrice = view.findViewById(R.id.etPPrice);
        TextInputEditText etQty = view.findViewById(R.id.etPQty);
        TextInputEditText etLimit = view.findViewById(R.id.etPLimit);
        Spinner spCategory = view.findViewById(R.id.spPCategory);

        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(
                activity, R.array.product_categories, android.R.layout.simple_spinner_item);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spCategory.setAdapter(adapter);

        if (existing != null) {
            etName.setText(existing.name);
            etPrice.setText(String.valueOf((long) existing.price));
            etQty.setText(String.valueOf(existing.quantity));
            etLimit.setText(String.valueOf(existing.lowLimit));
            for (int i = 0; i < adapter.getCount(); i++) {
                if (String.valueOf(adapter.getItem(i)).equals(existing.category)) {
                    spCategory.setSelection(i);
                    break;
                }
            }
        }

        AlertDialog dialog = new AlertDialog.Builder(activity)
                .setTitle(existing == null ? "Add product" : "Edit product")
                .setView(view)
                .setPositiveButton("Save", null)
                .setNegativeButton("Cancel", null)
                .create();

        dialog.setOnShowListener(d -> dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(b -> {
            String name = String.valueOf(etName.getText()).trim();
            String priceText = String.valueOf(etPrice.getText()).trim();
            if (name.isEmpty()) {
                etName.setError("Name is required");
                return;
            }
            if (priceText.isEmpty()) {
                etPrice.setError("Enter a price");
                return;
            }
            Product p = existing != null ? existing : new Product();
            p.name = name;
            p.category = spCategory.getSelectedItem().toString();
            p.price = Double.parseDouble(priceText);
            p.quantity = parseInt(etQty, 0);
            p.lowLimit = parseInt(etLimit, 5);

            PetDBHelper db = new PetDBHelper(activity);
            if (existing != null) db.updateProduct(p);
            else db.insertProduct(p);
            dialog.dismiss();
            onSaved.run();
        }));
        dialog.show();
    }

    private static int parseInt(TextInputEditText field, int fallback) {
        try {
            return Math.max(0, Integer.parseInt(String.valueOf(field.getText()).trim()));
        } catch (NumberFormatException e) {
            return fallback;
        }
    }
}
