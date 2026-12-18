package com.petsy.app;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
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
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.journeyapps.barcodescanner.ScanContract;

import java.util.List;

public class MainActivity extends AppCompatActivity {

    private PetDBHelper db;
    private PetAdapter adapter;
    private TextView tvCount, tvEmpty;
    private String category = "All";
    private String query = "";
    private int sort = 0;
    private int availability = 0;

    // Declared after "db" on purpose: the callback uses it.
    private final ActivityResultLauncher<String> notificationPermission =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), granted -> {
                if (granted) {
                    NotificationHelper.checkAndNotify(this, db);
                }
            });

    private final ActivityResultLauncher<com.journeyapps.barcodescanner.ScanOptions> scanner =
            registerForActivityResult(new ScanContract(), result -> {
                if (result.getContents() != null) {
                    ScanHelper.openPet(this, result.getContents());
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Keep the session when we arrive from login; send people back to login if there is none
        // (for example when a notification is tapped after the app was closed).
        String user = getIntent().getStringExtra(Keys.USERNAME);
        if (user != null) {
            Session.username = user;
            String role = getIntent().getStringExtra(Keys.ROLE);
            Session.role = role == null ? "staff" : role;
        }
        if (!AuthHelper.requireLogin(this)) return;
        if (Keys.ROLE_CUSTOMER.equals(Session.role)) {
            startActivity(new Intent(this, CustomerHomeActivity.class));
            finish();
            return;
        }

        setContentView(R.layout.activity_main);
        db = new PetDBHelper(this);

        ((TextView) findViewById(R.id.tvGreeting)).setText("Hi, " + Session.username + " (" + Session.role + ")");
        tvCount = findViewById(R.id.tvCount);
        tvEmpty = findViewById(R.id.tvEmpty);
        findViewById(R.id.tvScan).setOnClickListener(v -> scanner.launch(ScanHelper.options()));
        findViewById(R.id.tvLogout).setOnClickListener(v -> AuthHelper.logout(this));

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

        final String[] showNames = {"All pets", "Available only", "Sold only", "Reserved only"};
        TextView tvShow = findViewById(R.id.tvShow);
        tvShow.setOnClickListener(v -> new AlertDialog.Builder(this)
                .setTitle("Show")
                .setItems(showNames, (d, which) -> {
                    availability = which;
                    tvShow.setText("Show: " + showNames[which] + " ▾");
                    loadPets();
                })
                .show());

        RecyclerView recycler = findViewById(R.id.recyclerPets);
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
        chipGroup.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (!checkedIds.isEmpty()) {
                Chip chip = group.findViewById(checkedIds.get(0));
                category = chip.getText().toString();
                loadPets();
            }
        });

        FloatingActionButton fab = findViewById(R.id.fabAdd);
        fab.setOnClickListener(v -> startActivity(new Intent(this, AddEditPetActivity.class)));

        NavHelper.setup(this, R.id.navPets);
        ReminderScheduler.scheduleDailySummary(this);
        showAlerts();
    }

    /** Low stock and vaccination notifications; Android 13+ needs the user to allow them first. */
    private void showAlerts() {
        if (Build.VERSION.SDK_INT >= 33 && ContextCompat.checkSelfPermission(this,
                Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS);
        } else {
            NotificationHelper.checkAndNotify(this, db);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (db != null) {
            db.releaseExpiredReservations();
            loadPets(); // refresh after returning from add, edit, delete or a sale
        }
    }

    private void loadPets() {
        List<Pet> pets = db.getPets(query, category, sort, availability);
        adapter.setItems(pets);
        tvCount.setText(pets.size() + (pets.size() == 1 ? " pet" : " pets"));
        tvEmpty.setVisibility(pets.isEmpty() ? View.VISIBLE : View.GONE);
    }
}
