package com.petsy.app;

import android.app.Activity;
import android.view.View;

import androidx.appcompat.app.AlertDialog;

import com.google.android.material.textfield.TextInputEditText;

/** Add / edit customer popup, shared by the customer list and the customer detail screen. */
public final class CustomerDialog {

    private CustomerDialog() {}

    public static void show(Activity activity, Customer existing, Runnable onSaved) {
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
                .setTitle(existing == null ? "Add customer" : "Edit customer")
                .setView(view)
                .setPositiveButton("Save", null) // set below so the dialog stays open on errors
                .setNegativeButton("Cancel", null)
                .create();

        dialog.setOnShowListener(d -> dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(b -> {
            String name = String.valueOf(etName.getText()).trim();
            if (name.isEmpty()) {
                etName.setError("Name is required");
                return;
            }
            Customer c = existing != null ? existing : new Customer();
            c.name = name;
            c.phone = String.valueOf(etPhone.getText()).trim();
            c.email = String.valueOf(etEmail.getText()).trim();
            c.address = String.valueOf(etAddress.getText()).trim();

            PetDBHelper db = new PetDBHelper(activity);
            if (existing != null) {
                db.updateCustomer(c);
            } else {
                db.insertCustomer(c);
            }
            dialog.dismiss();
            onSaved.run();
        }));
        dialog.show();
    }
}
