package com.petsy.app;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

public class LoginActivity extends AppCompatActivity {

    private TextInputEditText etUsername;
    private TextInputEditText etPassword;
    private TextInputLayout tilPassword;
    private PetDBHelper db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        db = new PetDBHelper(this);
        etUsername = findViewById(R.id.etUsername);
        etPassword = findViewById(R.id.etPassword);
        tilPassword = findViewById(R.id.tilPassword);
        Button btnLogin = findViewById(R.id.btnLogin);

        btnLogin.setOnClickListener(v -> attemptLogin());
    }

    private void attemptLogin() {
        String user = String.valueOf(etUsername.getText()).trim();
        String pass = String.valueOf(etPassword.getText());
        tilPassword.setError(null);

        if (user.isEmpty() || pass.isEmpty()) {
            Toast.makeText(this, "Enter username and password", Toast.LENGTH_SHORT).show();
            return;
        }

        String role = db.checkLogin(user, pass);
        if (role == null) {
            tilPassword.setError("Wrong username or password");
            return;
        }

        Session.username = user;
        Session.role = role;

        // Intent passes the logged-in user and role to the next screen.
        Intent intent = new Intent(this, MainActivity.class);
        intent.putExtra(Keys.USERNAME, user);
        intent.putExtra(Keys.ROLE, role);
        startActivity(intent);
        finish();
    }
}
