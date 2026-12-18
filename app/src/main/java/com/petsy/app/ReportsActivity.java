package com.petsy.app;

import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class ReportsActivity extends AppCompatActivity {

    private PetDBHelper db;
    private Spinner spPeriod;

    private final ActivityResultLauncher<String> createBackup = registerForActivityResult(
            new ActivityResultContracts.CreateDocument("application/octet-stream"), uri -> {
                if (uri != null) doBackup(uri);
            });

    private final ActivityResultLauncher<String[]> openBackup = registerForActivityResult(
            new ActivityResultContracts.OpenDocument(), uri -> {
                if (uri != null) stageRestore(uri);
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reports);

        db = new PetDBHelper(this);
        ((TextView) findViewById(R.id.tvHeaderTitle)).setText("Reports and backup");
        ((TextView) findViewById(R.id.tvHeaderSub)).setText("Export data or save a copy of the database");
        TextView back = findViewById(R.id.tvHeaderBack);
        back.setVisibility(View.VISIBLE);
        back.setOnClickListener(v -> finish());

        spPeriod = findViewById(R.id.spPeriod);
        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(
                this, R.array.report_periods, android.R.layout.simple_spinner_item);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spPeriod.setAdapter(adapter);

        findViewById(R.id.btnSalesCsv).setOnClickListener(v -> exportSalesCsv());
        findViewById(R.id.btnSalesPdf).setOnClickListener(v -> exportSalesPdf());
        findViewById(R.id.btnInventoryCsv).setOnClickListener(v -> exportInventoryCsv());
        findViewById(R.id.btnProductsCsv).setOnClickListener(v -> exportProductsCsv());

        View btnBackup = findViewById(R.id.btnBackup);
        View btnRestore = findViewById(R.id.btnRestore);
        TextView note = findViewById(R.id.tvBackupNote);
        if (Keys.ROLE_ADMIN.equals(Session.role)) {
            btnBackup.setOnClickListener(v -> createBackup.launch(backupName()));
            btnRestore.setOnClickListener(v -> openBackup.launch(new String[]{"*/*"}));
        } else {
            btnBackup.setVisibility(View.GONE);
            btnRestore.setVisibility(View.GONE);
            note.setText("Backup and restore are for admins only.");
        }
    }

    private String backupName() {
        return "petsy-backup-" + new SimpleDateFormat("yyyyMMdd-HHmm", Locale.US).format(new Date()) + ".db";
    }

    private List<Sale> salesForPeriod() {
        long since = Stats.periodStart(spPeriod.getSelectedItemPosition());
        List<Sale> result = new ArrayList<>();
        for (Sale s : db.getSales(0)) {
            if (s.createdAt >= since) result.add(s);
        }
        return result;
    }

    private void exportSalesCsv() {
        List<Sale> sales = salesForPeriod();
        if (sales.isEmpty()) {
            Toast.makeText(this, "No sales in this period", Toast.LENGTH_SHORT).show();
            return;
        }
        try {
            File f = CsvExport.salesCsv(this, db, sales);
            ShareHelper.shareFile(this, f, "text/csv", "Petsy sales (CSV)");
        } catch (IOException e) {
            Toast.makeText(this, "Could not create the file", Toast.LENGTH_SHORT).show();
        }
    }

    private void exportSalesPdf() {
        List<Sale> sales = salesForPeriod();
        if (sales.isEmpty()) {
            Toast.makeText(this, "No sales in this period", Toast.LENGTH_SHORT).show();
            return;
        }
        try {
            String label = String.valueOf(spPeriod.getSelectedItem());
            File f = SalesReportPdf.create(this, sales, label);
            ShareHelper.shareFile(this, f, "application/pdf", "Petsy sales report");
        } catch (IOException e) {
            Toast.makeText(this, "Could not create the PDF", Toast.LENGTH_SHORT).show();
        }
    }

    private void exportProductsCsv() {
        try {
            File f = CsvExport.productsCsv(this, db.getProducts());
            ShareHelper.shareFile(this, f, "text/csv", "Petsy accessories stock (CSV)");
        } catch (IOException e) {
            Toast.makeText(this, "Could not create the file", Toast.LENGTH_SHORT).show();
        }
    }

    private void exportInventoryCsv() {
        try {
            File f = CsvExport.inventoryCsv(this, db.getPets("", "All"));
            ShareHelper.shareFile(this, f, "text/csv", "Petsy inventory (CSV)");
        } catch (IOException e) {
            Toast.makeText(this, "Could not create the file", Toast.LENGTH_SHORT).show();
        }
    }

    private void doBackup(android.net.Uri uri) {
        try {
            BackupHelper.backupTo(this, uri);
            Toast.makeText(this, "Backup saved", Toast.LENGTH_LONG).show();
        } catch (IOException e) {
            Toast.makeText(this, "Backup failed: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    private void stageRestore(android.net.Uri uri) {
        final File staged;
        try {
            staged = BackupHelper.stage(this, uri);
        } catch (IOException e) {
            Toast.makeText(this, e.getMessage(), Toast.LENGTH_LONG).show();
            return;
        }
        new AlertDialog.Builder(this)
                .setTitle("Restore this backup?")
                .setMessage("All current pets, customers and sales will be replaced by the backup. This cannot be undone.")
                .setPositiveButton("Restore", (d, w) -> applyRestore(staged))
                .setNegativeButton("Cancel", (d, w) -> {
                    //noinspection ResultOfMethodCallIgnored
                    staged.delete();
                })
                .show();
    }

    private void applyRestore(File staged) {
        try {
            BackupHelper.applyRestore(this, staged);
        } catch (IOException e) {
            Toast.makeText(this, "Restore failed: " + e.getMessage(), Toast.LENGTH_LONG).show();
            return;
        }
        new AlertDialog.Builder(this)
                .setTitle("Restore complete")
                .setMessage("Petsy will close now. Open it again to see the restored data.")
                .setCancelable(false)
                .setPositiveButton("OK", (d, w) -> {
                    finishAffinity();
                    Runtime.getRuntime().exit(0); // stops every open database connection
                })
                .show();
    }
}
