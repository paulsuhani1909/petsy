package com.petsy.app;

import android.app.Activity;
import android.app.DatePickerDialog;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;

import androidx.appcompat.app.AlertDialog;

import com.google.android.material.textfield.TextInputEditText;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

/** Add a vaccination, medication or check-up record for a pet. */
public final class HealthDialog {

    private HealthDialog() {}

    private static String day(Calendar c) {
        return new SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(c.getTime());
    }

    public static void show(Activity activity, long petId, Runnable onSaved) {
        View view = activity.getLayoutInflater().inflate(R.layout.dialog_health, null);
        Spinner spType = view.findViewById(R.id.spHType);
        TextInputEditText etTitle = view.findViewById(R.id.etHTitle);
        TextInputEditText etNotes = view.findViewById(R.id.etHNotes);
        Button btnDate = view.findViewById(R.id.btnHDate);
        Button btnNext = view.findViewById(R.id.btnHNext);

        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(
                activity, R.array.health_types, android.R.layout.simple_spinner_item);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spType.setAdapter(adapter);

        final Calendar date = Calendar.getInstance();
        final Calendar[] next = {null}; // null means no follow-up
        btnDate.setText("Date: " + day(date));
        btnNext.setText("Follow-up due: none");

        btnDate.setOnClickListener(v -> new DatePickerDialog(activity, (p, y, m, d) -> {
            date.set(y, m, d);
            btnDate.setText("Date: " + day(date));
        }, date.get(Calendar.YEAR), date.get(Calendar.MONTH), date.get(Calendar.DAY_OF_MONTH)).show());

        btnNext.setOnClickListener(v -> {
            Calendar start = next[0] != null ? next[0] : Calendar.getInstance();
            new DatePickerDialog(activity, (p, y, m, d) -> {
                Calendar c = Calendar.getInstance();
                c.set(y, m, d, 9, 0, 0);
                next[0] = c;
                btnNext.setText("Follow-up due: " + day(c));
            }, start.get(Calendar.YEAR), start.get(Calendar.MONTH), start.get(Calendar.DAY_OF_MONTH)).show();
        });
        view.findViewById(R.id.btnHClear).setOnClickListener(v -> {
            next[0] = null;
            btnNext.setText("Follow-up due: none");
        });

        AlertDialog dialog = new AlertDialog.Builder(activity)
                .setTitle("Add health record")
                .setView(view)
                .setPositiveButton("Save", null)
                .setNegativeButton("Cancel", null)
                .create();

        dialog.setOnShowListener(d -> dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(b -> {
            HealthRecord r = new HealthRecord();
            r.petId = petId;
            r.type = spType.getSelectedItem().toString();
            String title = String.valueOf(etTitle.getText()).trim();
            r.title = title.isEmpty() ? r.type : title;
            r.date = date.getTimeInMillis();
            r.nextDue = next[0] == null ? 0 : next[0].getTimeInMillis();
            r.notes = String.valueOf(etNotes.getText()).trim();
            new PetDBHelper(activity).addHealthRecord(r);
            dialog.dismiss();
            onSaved.run();
        }));
        dialog.show();
    }
}
