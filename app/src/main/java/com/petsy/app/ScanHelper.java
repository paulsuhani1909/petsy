package com.petsy.app;

import android.app.Activity;
import android.content.Intent;
import android.widget.Toast;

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
        long id;
        try {
            id = Long.parseLong(contents.substring(QrHelper.PREFIX.length()));
        } catch (NumberFormatException e) {
            Toast.makeText(a, "That is not a Petsy pet tag", Toast.LENGTH_SHORT).show();
            return;
        }
        Pet pet = new PetDBHelper(a).getPet(id);
        boolean customer = Keys.ROLE_CUSTOMER.equals(Session.role);
        if (pet == null) {
            Toast.makeText(a, "Pet not found", Toast.LENGTH_SHORT).show();
        } else if (customer && (pet.sold || (pet.reservedFor > 0 && pet.reservedFor != Session.customerId))) {
            Toast.makeText(a, "That pet is no longer available", Toast.LENGTH_SHORT).show();
        } else {
            Intent intent = new Intent(a, PetDetailActivity.class);
            intent.putExtra(Keys.PET_ID, pet.id);
            intent.putExtra(Keys.ROLE, Session.role);
            a.startActivity(intent);
        }
    }
}
