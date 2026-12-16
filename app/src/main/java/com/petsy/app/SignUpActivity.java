package com.petsy.app;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

public class SignUpActivity extends AppCompatActivity {

    private TextInputEditText etName, etPhone, etEmail, etUser, etPass;
    private TextInputLayout tilUser;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_signup);

        ((TextView) findViewById(R.id.tvHeaderTitle)).setText("Create account");
        ((TextView) findViewById(R.id.tvHeaderSub)).setText("Sign up as a Petsy customer");
        TextView back = findViewById(R.id.tvHeaderBack);
        back.setVisibility(View.VISIBLE);
        back.setOnClickListener(v -> finish());

        etName = findViewById(R.id.etSName);
        etPhone = findViewById(R.id.etSPhone);
        etEmail = findViewById(R.id.etSEmail);
        etUser = findViewById(R.id.etSUser);
        etPass = findViewById(R.id.etSPass);
        tilUser = findViewById(R.id.tilSUser);

        findViewById(R.id.btnCreate).setOnClickListener(v -> createAccount());
    }

    private void createAccount() {
        String name = String.valueOf(etName.getText()).trim();
        String user = String.valueOf(etUser.getText()).trim();
        String pass = String.valueOf(etPass.getText());
        tilUser.setError(null);

        if (name.isEmpty()) {
            etName.setError("Name is required");
            return;
        }
        if (user.length() < 3) {
            tilUser.setError("At least 3 characters");
            return;
        }
        if (pass.length() < 6) {
            etPass.setError("At least 6 characters");
            return;
        }

        Customer c = new Customer();
        c.name = name;
        c.phone = String.valueOf(etPhone.getText()).trim();
        c.email = String.valueOf(etEmail.getText()).trim();
        c.address = "";

        if (new PetDBHelper(this).registerCustomer(c, user, pass)) {
            Toast.makeText(this, "Account created. Please sign in.", Toast.LENGTH_LONG).show();
            finish();
        } else {
            tilUser.setError("That username is taken");
        }
    }
}
