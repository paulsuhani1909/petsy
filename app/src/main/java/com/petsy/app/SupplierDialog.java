package com.petsy.app;

import android.app.Activity;
import android.view.View;

import androidx.appcompat.app.AlertDialog;

import com.google.android.material.textfield.TextInputEditText;

/** Add / edit supplier popup (it reuses the customer form layout: name, phone, email, address). */
public final class SupplierDialog {

    private SupplierDialog() {}

    public static void show(Activity activity, Supplier existing, Runnable onSaved) {
        View view = activity.getLayoutInflater().inflate(R.layout.dialog_customer, null);
        TextInputEditText etName = view.findViewById(R.id.etCName);
        TextInputEditText etPhone = view.findViewById(R.id.etCPhone);
        TextInputEditText etEmail = view.findViewById(R.id.etCEmail);
        TextInputEditText etAddress = view.findViewById(R.id.etCAddress);

        if (existing != null) {
            etName.setText(existing.name);
            etPhone.setText(existing.phone);
            etEmail.setText(existing.email);
            etAddress.setText(existing.address);
        }

        AlertDialog dialog = new AlertDialog.Builder(activity)
                .setTitle(existing == null ? "Add supplier" : "Edit supplier")
                .setView(view)
                .setPositiveButton("Save", null)
                .setNegativeButton("Cancel", null)
                .create();

        dialog.setOnShowListener(d -> dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(b -> {
            String name = String.valueOf(etName.getText()).trim();
            if (name.isEmpty()) {
                etName.setError("Name is required");
                return;
            }
            Supplier s = existing != null ? existing : new Supplier();
            s.name = name;
            s.phone = String.valueOf(etPhone.getText()).trim();
            s.email = String.valueOf(etEmail.getText()).trim();
            s.address = String.valueOf(etAddress.getText()).trim();

            PetDBHelper db = new PetDBHelper(activity);
            if (existing != null) db.updateSupplier(s);
            else db.insertSupplier(s);
            dialog.dismiss();
            onSaved.run();
        }));
        dialog.show();
    }
}
