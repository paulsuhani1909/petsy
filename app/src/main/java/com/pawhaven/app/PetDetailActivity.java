package com.pawhaven.app;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import java.util.Locale;

public class PetDetailActivity extends AppCompatActivity {

    private PetDBHelper db;
    private long petId;
    private Pet pet;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detail);

        db = new PetDBHelper(this);
        petId = getIntent().getLongExtra(Keys.PET_ID, -1);
        String role = getIntent().getStringExtra(Keys.ROLE);

        findViewById(R.id.tvBack).setOnClickListener(v -> finish());

        // Only admins can delete pets.
        View btnDelete = findViewById(R.id.btnDelete);
        if (!Keys.ROLE_ADMIN.equals(role)) {
            btnDelete.setVisibility(View.GONE);
        }
        btnDelete.setOnClickListener(v -> confirmDelete());

        findViewById(R.id.btnEdit).setOnClickListener(v -> {
            Intent intent = new Intent(this, AddEditPetActivity.class);
            intent.putExtra(Keys.PET_ID, petId);
            startActivity(intent);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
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
