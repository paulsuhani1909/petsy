package com.petsy.app;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.chip.ChipGroup;

import java.util.ArrayList;
import java.util.List;

/** Reservations and appointments. Staff manage everyone's; customers see and cancel their own. */
public class RequestsActivity extends AppCompatActivity {

    private PetDBHelper db;
    private RequestAdapter adapter;
    private TextView tvEmpty;
    private boolean customer;
    private boolean showAppointments = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (!AuthHelper.requireLogin(this)) return;
        setContentView(R.layout.activity_requests);

        db = new PetDBHelper(this);
        customer = Keys.ROLE_CUSTOMER.equals(Session.role);
        ((TextView) findViewById(R.id.tvHeaderTitle)).setText(customer ? "My bookings" : "Requests");
        ((TextView) findViewById(R.id.tvHeaderSub)).setText("Reservations and appointments");
        tvEmpty = findViewById(R.id.tvEmpty);

        RecyclerView recycler = findViewById(R.id.recyclerRequests);
        recycler.setLayoutManager(new LinearLayoutManager(this));
        adapter = new RequestAdapter(this::showActions);
        recycler.setAdapter(adapter);

        ChipGroup chips = findViewById(R.id.chipType);
        chips.setOnCheckedStateChangeListener((group, ids) -> {
            if (ids.isEmpty()) return;
            showAppointments = ids.get(0) == R.id.chipAppointments;
            load();
        });

        View fab = findViewById(R.id.fabBook);
        if (customer) {
            fab.setOnClickListener(v -> startActivity(new Intent(this, BookAppointmentActivity.class)));
            findViewById(R.id.staffNav).setVisibility(View.GONE);
            CustomerNavHelper.setup(this, R.id.cnavBookings);
        } else {
            fab.setVisibility(View.GONE);
            findViewById(R.id.customerNav).setVisibility(View.GONE);
            NavHelper.setup(this, R.id.navRequests);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (db != null) load();
    }

    private void load() {
        long customerId = customer ? Session.customerId : 0;
        List<RequestAdapter.Row> rows = new ArrayList<>();
        if (showAppointments) {
            for (Appointment a : db.getAppointments(customerId)) {
                RequestAdapter.Row r = new RequestAdapter.Row();
                r.id = a.id;
                r.appointment = true;
                r.title = a.type;
                r.subtitle = (customer ? "" : a.customerName + "  ·  ") + Fmt.date(a.scheduledAt);
                r.status = a.status;
                rows.add(r);
            }
        } else {
            for (Reservation res : db.getReservations(customerId)) {
                RequestAdapter.Row r = new RequestAdapter.Row();
                r.id = res.id;
                r.appointment = false;
                r.title = res.petName;
                r.subtitle = (customer ? "" : res.customerName + "  ·  ") + Fmt.date(res.createdAt);
                r.status = res.status;
                rows.add(r);
            }
        }
        adapter.setItems(rows);
        tvEmpty.setText(showAppointments ? "No appointments yet" : "No reservations yet");
        tvEmpty.setVisibility(rows.isEmpty() ? View.VISIBLE : View.GONE);
    }

    /** Offers the actions that make sense for this status and this kind of user. */
    private void showActions(RequestAdapter.Row row) {
        List<String> labels = new ArrayList<>();
        List<String> statuses = new ArrayList<>();
        String s = row.status;

        if (!row.appointment) {
            if (!customer && s.equals("Pending")) {
                labels.add("Approve and hold the pet");
                statuses.add("Approved");
                labels.add("Reject");
                statuses.add("Rejected");
            } else if (!customer && s.equals("Approved")) {
                labels.add("Cancel reservation");
                statuses.add("Cancelled");
            } else if (customer && (s.equals("Pending") || s.equals("Approved"))) {
                labels.add("Cancel my reservation");
                statuses.add("Cancelled");
            }
        } else {
            if (!customer && s.equals("Requested")) {
                labels.add("Confirm appointment");
                statuses.add("Confirmed");
                labels.add("Decline");
                statuses.add("Cancelled");
            } else if (!customer && s.equals("Confirmed")) {
                labels.add("Mark as completed");
                statuses.add("Completed");
                labels.add("Cancel appointment");
                statuses.add("Cancelled");
            } else if (customer && (s.equals("Requested") || s.equals("Confirmed"))) {
                labels.add("Cancel my appointment");
                statuses.add("Cancelled");
            }
        }

        if (labels.isEmpty()) {
            Toast.makeText(this, "No actions for a " + s.toLowerCase() + " item", Toast.LENGTH_SHORT).show();
            return;
        }

        new AlertDialog.Builder(this)
                .setTitle(row.title)
                .setItems(labels.toArray(new String[0]), (d, which) -> apply(row, statuses.get(which)))
                .setNegativeButton("Close", null)
                .show();
    }

    private void apply(RequestAdapter.Row row, String status) {
        if (row.appointment) {
            db.setAppointmentStatus(row.id, status);
            if (status.equals("Cancelled") || status.equals("Completed")) {
                ReminderScheduler.cancel(this, row.id);
            }
        } else {
            db.setReservationStatus(row.id, status);
        }
        load();
    }
}
