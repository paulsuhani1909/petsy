package com.petsy.app;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/** Vaccination, medication and check-up timeline for one pet. */
public class HealthActivity extends AppCompatActivity {

    private static final long WEEK = 7L * 24 * 60 * 60 * 1000;

    private PetDBHelper db;
    private long petId;
    private RequestAdapter adapter;
    private TextView tvEmpty;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (!AuthHelper.requireLogin(this)) return;
        setContentView(R.layout.activity_simple_list);

        db = new PetDBHelper(this);
        petId = getIntent().getLongExtra(Keys.PET_ID, -1);
        Pet pet = db.getPet(petId);
        if (pet == null) {
            finish();
            return;
        }

        ((TextView) findViewById(R.id.tvHeaderTitle)).setText("Health records");
        ((TextView) findViewById(R.id.tvHeaderSub)).setText(pet.name);
        tvEmpty = findViewById(R.id.tvEmpty);
        tvEmpty.setText("No health records yet");
        TextView back = findViewById(R.id.tvHeaderBack);
        back.setVisibility(View.VISIBLE);
        back.setOnClickListener(v -> finish());

        RecyclerView recycler = findViewById(R.id.recyclerList);
        recycler.setLayoutManager(new LinearLayoutManager(this));
        adapter = new RequestAdapter(row -> new AlertDialog.Builder(this)
                .setTitle("Delete this record?")
                .setMessage(row.title)
                .setPositiveButton("Delete", (d, w) -> {
                    db.deleteHealthRecord(row.id);
                    load();
                })
                .setNegativeButton("Cancel", null)
                .show());
        recycler.setAdapter(adapter);

        findViewById(R.id.fabAddItem).setOnClickListener(v -> HealthDialog.show(this, petId, this::load));
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (db != null) load();
    }

    private String day(long millis) {
        return new SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(new Date(millis));
    }

    private void load() {
        long now = System.currentTimeMillis();
        Set<String> seenTypes = new HashSet<>();
        List<RequestAdapter.Row> rows = new ArrayList<>();
        for (HealthRecord r : db.getHealthRecords(petId)) {
            RequestAdapter.Row row = new RequestAdapter.Row();
            row.id = r.id;
            row.title = r.type + ": " + r.title;
            StringBuilder sub = new StringBuilder(day(r.date));
            if (r.nextDue > 0) sub.append("  ·  follow-up ").append(day(r.nextDue));
            if (r.notes != null && !r.notes.isEmpty()) sub.append("  ·  ").append(r.notes);
            row.subtitle = sub.toString();

            // Records come newest first, so the first one seen of each type is the latest.
            boolean latest = seenTypes.add(r.type);
            if (latest && r.nextDue > 0) {
                row.status = r.nextDue < now ? "Overdue" : (r.nextDue < now + WEEK ? "Due soon" : "");
            } else {
                row.status = "";
            }
            rows.add(row);
        }
        adapter.setItems(rows);
        tvEmpty.setVisibility(rows.isEmpty() ? View.VISIBLE : View.GONE);
    }
}
