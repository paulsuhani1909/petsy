package com.petsy.app;

import android.Manifest;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.journeyapps.barcodescanner.ScanContract;
import com.journeyapps.barcodescanner.ScanOptions;

import java.util.List;

/** Customer home: browse pets that are still available. */
public class CustomerHomeActivity extends AppCompatActivity {

    private PetDBHelper db;
    private PetAdapter adapter;
    private TextView tvEmpty, tvSub;
    private String category = "All";
    private String query = "";
    private int sort = 0;

    private final ActivityResultLauncher<String> notificationPermission =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), granted -> { });

    private final ActivityResultLauncher<ScanOptions> scanner =
            registerForActivityResult(new ScanContract(), result -> {
                if (result.getContents() != null) {
                    ScanHelper.openPet(this, result.getContents());
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (!AuthHelper.requireLogin(this)) return;
        setContentView(R.layout.activity_customer_home);

        db = new PetDBHelper(this);
        ((TextView) findViewById(R.id.tvHeaderTitle)).setText("Find a pet");
        tvSub = findViewById(R.id.tvHeaderSub);
        tvEmpty = findViewById(R.id.tvEmpty);

        RecyclerView recycler = findViewById(R.id.recyclerBrowse);
        recycler.setLayoutManager(new LinearLayoutManager(this));
        adapter = new PetAdapter(pet -> {
            Intent intent = new Intent(this, PetDetailActivity.class);
            intent.putExtra(Keys.PET_ID, pet.id);
            intent.putExtra(Keys.ROLE, Session.role);
            startActivity(intent);
        });
        recycler.setAdapter(adapter);

        EditText etSearch = findViewById(R.id.etSearch);
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int st, int c, int a) { }
            @Override public void onTextChanged(CharSequence s, int st, int b, int c) { }

            @Override
            public void afterTextChanged(Editable s) {
                query = s.toString();
                loadPets();
            }
        });

        ChipGroup chipGroup = findViewById(R.id.chipGroup);
        chipGroup.setOnCheckedStateChangeListener((group, ids) -> {
            if (!ids.isEmpty()) {
                Chip chip = group.findViewById(ids.get(0));
                category = chip.getText().toString();
                loadPets();
            }
        });

        final String[] sortNames = {"Newest first", "Price: low to high", "Price: high to low",
                "Youngest first", "Name A to Z"};
        TextView tvSort = findViewById(R.id.tvSort);
        tvSort.setOnClickListener(v -> new AlertDialog.Builder(this)
                .setTitle("Sort by")
                .setItems(sortNames, (d, which) -> {
                    sort = which;
                    tvSort.setText("Sort: " + sortNames[which] + " ▾");
                    loadPets();
                })
                .show());

        findViewById(R.id.tvScanTag).setOnClickListener(v -> scanner.launch(ScanHelper.options()));
        CustomerNavHelper.setup(this, R.id.cnavBrowse);

        // Needed for appointment reminders on Android 13+.
        if (Build.VERSION.SDK_INT >= 33 && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)
                != android.content.pm.PackageManager.PERMISSION_GRANTED) {
            notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (db != null) {
            db.releaseExpiredReservations();
            loadPets();
        }
    }

    private void loadPets() {
        List<Pet> pets = db.getBrowsePets(query, category, Session.customerId, sort);
        adapter.setItems(pets);
        tvSub.setText(pets.size() + (pets.size() == 1 ? " pet available" : " pets available"));
        tvEmpty.setVisibility(pets.isEmpty() ? View.VISIBLE : View.GONE);
    }
}
