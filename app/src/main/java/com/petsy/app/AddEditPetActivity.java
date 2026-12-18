package com.petsy.app;

import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.CheckBox;
import android.widget.ImageView;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.PickVisualMediaRequest;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.google.android.material.textfield.TextInputEditText;

import java.io.IOException;

public class AddEditPetActivity extends AppCompatActivity {

    private PetDBHelper db;
    private TextInputEditText etName, etAge, etPrice, etNotes;
    private Spinner spCategory;
    private RadioGroup rgGender;
    private CheckBox cbVaccinated;
    private ImageView ivPhoto;
    private Pet editing; // null when adding a new pet
    private byte[] photo; // the picture that will be saved, or null

    private final ActivityResultLauncher<PickVisualMediaRequest> pickPhoto =
            registerForActivityResult(new ActivityResultContracts.PickVisualMedia(), uri -> {
                if (uri != null) loadPhoto(uri);
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_edit);

        db = new PetDBHelper(this);
        etName = findViewById(R.id.etName);
        etAge = findViewById(R.id.etAge);
        etPrice = findViewById(R.id.etPrice);
        etNotes = findViewById(R.id.etNotes);
        spCategory = findViewById(R.id.spCategory);
        rgGender = findViewById(R.id.rgGender);
        cbVaccinated = findViewById(R.id.cbVaccinated);
        ivPhoto = findViewById(R.id.ivPhotoPreview);

        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(
                this, R.array.pet_categories, android.R.layout.simple_spinner_item);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spCategory.setAdapter(adapter);

        findViewById(R.id.tvCancel).setOnClickListener(v -> finish());
        findViewById(R.id.btnSave).setOnClickListener(v -> save());
        findViewById(R.id.btnPhoto).setOnClickListener(v -> pickPhoto.launch(
                new PickVisualMediaRequest.Builder()
                        .setMediaType(ActivityResultContracts.PickVisualMedia.ImageOnly.INSTANCE)
                        .build()));
        findViewById(R.id.btnRemovePhoto).setOnClickListener(v -> {
            photo = null;
            showPhoto();
        });

        long id = getIntent().getLongExtra(Keys.PET_ID, -1);
        if (id != -1) {
            editing = db.getPet(id);
            if (editing != null) {
                ((TextView) findViewById(R.id.tvTitle)).setText("Edit pet");
                photo = editing.photo;
                fillForm(editing, adapter);
            }
        }
        showPhoto();
    }

    private void loadPhoto(Uri uri) {
        try {
            photo = PhotoHelper.fromUri(this, uri);
            showPhoto();
        } catch (IOException e) {
            Toast.makeText(this, e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    private void showPhoto() {
        Bitmap bmp = PhotoHelper.toBitmap(photo);
        if (bmp != null) {
            ivPhoto.clearColorFilter();
            ivPhoto.setScaleType(ImageView.ScaleType.CENTER_CROP);
            ivPhoto.setImageBitmap(bmp);
        } else {
            ivPhoto.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
            ivPhoto.setImageResource(R.drawable.ic_paw);
            ivPhoto.setColorFilter(ContextCompat.getColor(this, R.color.teal));
        }
    }

    private void fillForm(Pet p, ArrayAdapter<CharSequence> adapter) {
        etName.setText(p.name);
        etAge.setText(String.valueOf(p.ageMonths));
        etPrice.setText(String.valueOf((long) p.price));
        etNotes.setText(p.notes);
        cbVaccinated.setChecked(p.vaccinated);
        rgGender.check("Female".equals(p.gender) ? R.id.rbFemale : R.id.rbMale);
        for (int i = 0; i < adapter.getCount(); i++) {
            if (String.valueOf(adapter.getItem(i)).equals(p.category)) {
                spCategory.setSelection(i);
                break;
            }
        }
    }

    private void save() {
        String name = String.valueOf(etName.getText()).trim();
        String ageText = String.valueOf(etAge.getText()).trim();
        String priceText = String.valueOf(etPrice.getText()).trim();

        if (name.isEmpty()) {
            etName.setError("Name is required");
            return;
        }
        if (ageText.isEmpty()) {
            etAge.setError("Enter age in months");
            return;
        }
        if (priceText.isEmpty()) {
            etPrice.setError("Enter a price");
            return;
        }

        Pet p = editing != null ? editing : new Pet();
        p.name = name;
        p.category = spCategory.getSelectedItem().toString();
        p.ageMonths = Integer.parseInt(ageText);
        p.gender = rgGender.getCheckedRadioButtonId() == R.id.rbFemale ? "Female" : "Male";
        p.price = Double.parseDouble(priceText);
        p.vaccinated = cbVaccinated.isChecked();
        p.notes = String.valueOf(etNotes.getText()).trim();
        p.photo = photo;

        if (editing != null) {
            db.updatePet(p);
            Toast.makeText(this, "Pet updated", Toast.LENGTH_SHORT).show();
        } else {
            db.insertPet(p);
            Toast.makeText(this, "Pet added", Toast.LENGTH_SHORT).show();
        }
        finish();
    }
}
