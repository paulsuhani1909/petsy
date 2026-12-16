package com.petsy.app;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.TextInputEditText;

import java.util.Calendar;

public class BookAppointmentActivity extends AppCompatActivity {

    private PetDBHelper db;
    private Spinner spType;
    private Button btnDate, btnTime;
    private TextInputEditText etNotes;
    private final Calendar when = Calendar.getInstance();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (!AuthHelper.requireLogin(this)) return;
        setContentView(R.layout.activity_book);

        db = new PetDBHelper(this);
        ((TextView) findViewById(R.id.tvHeaderTitle)).setText("Book appointment");
        ((TextView) findViewById(R.id.tvHeaderSub)).setText("Grooming, vet check-up or boarding");
        TextView back = findViewById(R.id.tvHeaderBack);
        back.setVisibility(View.VISIBLE);
        back.setOnClickListener(v -> finish());

        spType = findViewById(R.id.spType);
        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(
                this, R.array.appointment_types, android.R.layout.simple_spinner_item);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spType.setAdapter(adapter);

        btnDate = findViewById(R.id.btnDate);
        btnTime = findViewById(R.id.btnTime);
        etNotes = findViewById(R.id.etApptNotes);

        // Start with tomorrow at 10:00.
        when.add(Calendar.DAY_OF_YEAR, 1);
        when.set(Calendar.HOUR_OF_DAY, 10);
        when.set(Calendar.MINUTE, 0);
        when.set(Calendar.SECOND, 0);
        when.set(Calendar.MILLISECOND, 0);
        refreshButtons();

        btnDate.setOnClickListener(v -> new DatePickerDialog(this, (view, y, m, d) -> {
            when.set(y, m, d);
            refreshButtons();
        }, when.get(Calendar.YEAR), when.get(Calendar.MONTH), when.get(Calendar.DAY_OF_MONTH)).show());

        btnTime.setOnClickListener(v -> new TimePickerDialog(this, (view, h, min) -> {
            when.set(Calendar.HOUR_OF_DAY, h);
            when.set(Calendar.MINUTE, min);
            refreshButtons();
        }, when.get(Calendar.HOUR_OF_DAY), when.get(Calendar.MINUTE), false).show());

        findViewById(R.id.btnBook).setOnClickListener(v -> book());
    }

    private void refreshButtons() {
        String full = Fmt.date(when.getTimeInMillis()); // "dd MMM yyyy, hh:mm a"
        int comma = full.indexOf(',');
        btnDate.setText(comma > 0 ? full.substring(0, comma) : full);
        btnTime.setText(comma > 0 ? full.substring(comma + 1).trim() : full);
    }

    private void book() {
        if (when.getTimeInMillis() <= System.currentTimeMillis()) {
            Toast.makeText(this, "Pick a time in the future", Toast.LENGTH_SHORT).show();
            return;
        }
        Customer c = db.getCustomer(Session.customerId);
        if (c == null) {
            Toast.makeText(this, "Customer profile not found", Toast.LENGTH_SHORT).show();
            return;
        }

        Appointment a = new Appointment();
        a.customerId = c.id;
        a.customerName = c.name;
        a.type = spType.getSelectedItem().toString();
        a.scheduledAt = when.getTimeInMillis();
        a.notes = String.valueOf(etNotes.getText()).trim();
        a.id = db.addAppointment(a);

        ReminderScheduler.schedule(this, a);
        Toast.makeText(this, "Appointment requested. A reminder is set.", Toast.LENGTH_LONG).show();
        finish();
    }
}
