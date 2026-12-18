package com.petsy.app;

import android.app.Activity;
import android.content.Intent;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;

import com.journeyapps.barcodescanner.ScanOptions;

/** Shared QR scan options and the "open the scanned pet" logic. */
public final class ScanHelper {
    private ScanHelper() {}

    public static ScanOptions options() {
        ScanOptions o = new ScanOptions();
        o.setDesiredBarcodeFormats(ScanOptions.QR_CODE);
        o.setPrompt("Scan a Petsy pet tag");
        o.setBeepEnabled(false);
        o.setOrientationLocked(true);
        return o;
    }

    public static void openPet(Activity a, String contents) {
        if (contents == null || !contents.startsWith(QrHelper.PREFIX)) {
            Toast.makeText(a, "That is not a Petsy pet tag", Toast.LENGTH_SHORT).show();
            return;
        }

        // First line is "PETSY:<id>"; older tags contain only that line.
        String[] lines = contents.split("\n");
        long id;
        try {
            id = Long.parseLong(lines[0].substring(QrHelper.PREFIX.length()).trim());
        } catch (NumberFormatException e) {
            Toast.makeText(a, "That is not a Petsy pet tag", Toast.LENGTH_SHORT).show();
            return;
        }

        Pet pet = new PetDBHelper(a).getPet(id);
        boolean customer = Keys.ROLE_CUSTOMER.equals(Session.role);
        if (pet == null) {
            showTagDetails(a, lines);
        } else if (customer && (pet.sold || (pet.reservedFor > 0 && pet.reservedFor != Session.customerId))) {
            Toast.makeText(a, "That pet is no longer available", Toast.LENGTH_SHORT).show();
        } else {
            Intent intent = new Intent(a, PetDetailActivity.class);
            intent.putExtra(Keys.PET_ID, pet.id);
            intent.putExtra(Keys.ROLE, Session.role);
            a.startActivity(intent);
        }
    }

    /** The pet is not in this phone's database, so show what the tag itself says. */
    private static void showTagDetails(Activity a, String[] lines) {
        StringBuilder details = new StringBuilder();
        for (int i = 1; i < lines.length; i++) {
            if (details.length() > 0) details.append('\n');
            details.append(lines[i]);
        }
        if (details.length() == 0) {
            Toast.makeText(a, "Pet not found in this phone's database", Toast.LENGTH_LONG).show();
            return;
        }
        new AlertDialog.Builder(a)
                .setTitle("Pet tag")
                .setMessage(details + "\n\nThis pet is not in this phone's database.")
                .setPositiveButton("OK", null)
                .show();
    }
}
