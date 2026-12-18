package com.petsy.app;

import android.content.Intent;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import java.util.Locale;

/** Pet details. Staff get Edit and Delete plus a QR tag; customers get Wishlist and Reserve. */
public class PetDetailActivity extends AppCompatActivity {

    private PetDBHelper db;
    private long petId;
    private Pet pet;
    private boolean customer;
    private Button btnSecondary; // Delete for staff, Wishlist for customers

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (!AuthHelper.requireLogin(this)) return;
        setContentView(R.layout.activity_detail);

        db = new PetDBHelper(this);
        petId = getIntent().getLongExtra(Keys.PET_ID, -1);
        customer = Keys.ROLE_CUSTOMER.equals(Session.role);

        View btnHealth = findViewById(R.id.btnHealth);
        if (!customer) {
            btnHealth.setVisibility(View.VISIBLE);
            btnHealth.setOnClickListener(v -> {
                Intent intent = new Intent(this, HealthActivity.class);
                intent.putExtra(Keys.PET_ID, petId);
                startActivity(intent);
            });
        }

        findViewById(R.id.tvBack).setOnClickListener(v -> finish());
        btnSecondary = findViewById(R.id.btnDelete);
        Button btnPrimary = findViewById(R.id.btnEdit);

        if (customer) {
            btnPrimary.setText("Reserve pet");
            btnPrimary.setOnClickListener(v -> reserve());
            btnSecondary.setOnClickListener(v -> toggleWishlist());
        } else {
            // Only admins can delete pets.
            if (!Keys.ROLE_ADMIN.equals(Session.role)) {
                btnSecondary.setVisibility(View.GONE);
            }
            btnSecondary.setOnClickListener(v -> confirmDelete());
            btnPrimary.setOnClickListener(v -> {
                Intent intent = new Intent(this, AddEditPetActivity.class);
                intent.putExtra(Keys.PET_ID, petId);
                startActivity(intent);
            });
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (db == null) return;
        pet = db.getPet(petId);
        if (pet == null) {
            finish();
            return;
        }
        ((TextView) findViewById(R.id.tvName)).setText(pet.name);
        ((TextView) findViewById(R.id.tvPrice)).setText(
                String.format(Locale.getDefault(), "₹%,.0f", pet.price));
        ((TextView) findViewById(R.id.tvCategory)).setText(pet.category);
        ((TextView) findViewById(R.id.tvAge)).setText(pet.getAgeText());
        ((TextView) findViewById(R.id.tvGender)).setText(pet.gender);
        ((TextView) findViewById(R.id.tvVaccinated)).setText(pet.vaccinated ? "Vaccinated" : "Not vaccinated");
        String notes = pet.notes == null || pet.notes.trim().isEmpty() ? "None" : pet.notes;
        ((TextView) findViewById(R.id.tvNotes)).setText(notes);

        Bitmap photo = PhotoHelper.toBitmap(pet.photo);
        ImageView ivPhoto = findViewById(R.id.ivPhotoDetail);
        if (photo != null) {
            ivPhoto.setImageBitmap(photo);
            ivPhoto.setVisibility(View.VISIBLE);
        } else {
            ivPhoto.setVisibility(View.GONE);
        }

        if (customer) {
            updateWishlistButton();
        } else {
            Bitmap qr = QrHelper.make(pet, 480);
            ImageView iv = findViewById(R.id.ivQr);
            if (qr != null) {
                iv.setImageBitmap(qr);
                iv.setVisibility(View.VISIBLE);
                findViewById(R.id.tvQrLabel).setVisibility(View.VISIBLE);
            }
        }
    }

    private void updateWishlistButton() {
        btnSecondary.setText(db.isWished(Session.customerId, petId) ? "Remove from wishlist" : "Add to wishlist");
    }

    private void toggleWishlist() {
        boolean now = !db.isWished(Session.customerId, petId);
        db.setWished(Session.customerId, petId, now);
        updateWishlistButton();
        Toast.makeText(this, now ? "Added to wishlist" : "Removed from wishlist", Toast.LENGTH_SHORT).show();
    }

    private void reserve() {
        Customer c = db.getCustomer(Session.customerId);
        if (c == null) {
            Toast.makeText(this, "Customer profile not found", Toast.LENGTH_SHORT).show();
        } else if (pet.sold) {
            Toast.makeText(this, "This pet has been sold", Toast.LENGTH_SHORT).show();
        } else if (pet.reservedFor > 0 && pet.reservedFor != c.id) {
            Toast.makeText(this, "This pet is reserved for someone else", Toast.LENGTH_SHORT).show();
        } else if (db.addReservation(pet, c) < 0) {
            Toast.makeText(this, "This pet already has an active reservation", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, "Reservation requested. The shop will confirm it.", Toast.LENGTH_LONG).show();
        }
    }

    private void confirmDelete() {
        new AlertDialog.Builder(this)
                .setTitle("Delete pet?")
                .setMessage("This will remove " + pet.name + " from the inventory.")
                .setPositiveButton("Delete", (d, w) -> {
                    db.deletePet(petId);
                    Toast.makeText(this, "Pet deleted", Toast.LENGTH_SHORT).show();
                    finish();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}
