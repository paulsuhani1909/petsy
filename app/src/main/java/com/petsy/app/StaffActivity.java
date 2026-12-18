package com.petsy.app;

import android.os.Bundle;
import android.text.InputType;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.textfield.TextInputEditText;

import java.util.ArrayList;
import java.util.List;

/** Admin only: add staff and admin accounts, reset passwords, delete accounts. */
public class StaffActivity extends AppCompatActivity {

    private PetDBHelper db;
    private RequestAdapter adapter;
    private TextView tvEmpty;
    private List<User> users = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (!AuthHelper.requireLogin(this)) return;
        if (!Keys.ROLE_ADMIN.equals(Session.role)) {
            Toast.makeText(this, "Only admins can manage staff accounts", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        setContentView(R.layout.activity_simple_list);

        db = new PetDBHelper(this);
        ((TextView) findViewById(R.id.tvHeaderTitle)).setText("Staff accounts");
        ((TextView) findViewById(R.id.tvHeaderSub)).setText("Admins and staff who can sign in");
        tvEmpty = findViewById(R.id.tvEmpty);
        TextView back = findViewById(R.id.tvHeaderBack);
        back.setVisibility(View.VISIBLE);
        back.setOnClickListener(v -> finish());

        RecyclerView recycler = findViewById(R.id.recyclerList);
        recycler.setLayoutManager(new LinearLayoutManager(this));
        adapter = new RequestAdapter(this::showActions);
        recycler.setAdapter(adapter);

        findViewById(R.id.fabAddItem).setOnClickListener(v -> showAddDialog());
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (db != null) load();
    }

    private void load() {
        users = db.getStaffUsers();
        List<RequestAdapter.Row> rows = new ArrayList<>();
        for (User u : users) {
            RequestAdapter.Row r = new RequestAdapter.Row();
            r.id = u.id;
            r.title = u.username + (u.username.equals(Session.username) ? " (you)" : "");
            r.subtitle = u.role;
            r.status = "";
            rows.add(r);
        }
        adapter.setItems(rows);
        tvEmpty.setText("No accounts");
        tvEmpty.setVisibility(rows.isEmpty() ? View.VISIBLE : View.GONE);
    }

    private User find(long id) {
        for (User u : users) if (u.id == id) return u;
        return null;
    }

    private int adminCount() {
        int n = 0;
        for (User u : users) if (Keys.ROLE_ADMIN.equals(u.role)) n++;
        return n;
    }

    private void showActions(RequestAdapter.Row row) {
        User u = find(row.id);
        if (u == null) return;
        String[] labels = {"Reset password", "Delete account"};
        new AlertDialog.Builder(this)
                .setTitle(u.username)
                .setItems(labels, (d, which) -> {
                    if (which == 0) {
                        askPassword(u);
                    } else if (u.username.equals(Session.username)) {
                        Toast.makeText(this, "You can't delete the account you are signed in with", Toast.LENGTH_LONG).show();
                    } else if (Keys.ROLE_ADMIN.equals(u.role) && adminCount() <= 1) {
                        Toast.makeText(this, "Keep at least one admin account", Toast.LENGTH_LONG).show();
                    } else {
                        db.deleteUser(u.id);
                        load();
                    }
                })
                .setNegativeButton("Close", null)
                .show();
    }

    private void askPassword(User u) {
        EditText input = new EditText(this);
        input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        input.setHint("New password (6 or more characters)");
        FrameLayout box = new FrameLayout(this);
        int pad = (int) (20 * getResources().getDisplayMetrics().density);
        box.setPadding(pad, pad / 2, pad, 0);
        box.addView(input);

        new AlertDialog.Builder(this)
                .setTitle("Reset password: " + u.username)
                .setView(box)
                .setPositiveButton("Save", (d, w) -> {
                    String pass = input.getText().toString();
                    if (pass.length() < 6) {
                        Toast.makeText(this, "Password must be at least 6 characters", Toast.LENGTH_LONG).show();
                    } else {
                        db.resetPassword(u.id, pass);
                        Toast.makeText(this, "Password changed", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void showAddDialog() {
        View view = getLayoutInflater().inflate(R.layout.dialog_staff, null);
        TextInputEditText etUser = view.findViewById(R.id.etStUser);
        TextInputEditText etPass = view.findViewById(R.id.etStPass);
        Spinner spRole = view.findViewById(R.id.spStRole);
        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(
                this, R.array.staff_roles, android.R.layout.simple_spinner_item);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spRole.setAdapter(adapter);

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle("Add account")
                .setView(view)
                .setPositiveButton("Save", null)
                .setNegativeButton("Cancel", null)
                .create();
        dialog.setOnShowListener(d -> dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(b -> {
            String user = String.valueOf(etUser.getText()).trim();
            String pass = String.valueOf(etPass.getText());
            if (user.length() < 3) {
                etUser.setError("At least 3 characters");
                return;
            }
            if (pass.length() < 6) {
                etPass.setError("At least 6 characters");
                return;
            }
            String role = spRole.getSelectedItem().toString();
            if (!db.addStaffUser(user, pass, role)) {
                etUser.setError("That username is taken");
                return;
            }
            dialog.dismiss();
            load();
        }));
        dialog.show();
    }
}
