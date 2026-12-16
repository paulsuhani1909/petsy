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
        findViewById(R.id.tvSignUp).setOnClickListener(v ->
                startActivity(new Intent(this, SignUpActivity.class)));
    }

    private void attemptLogin() {
        String name = String.valueOf(etUsername.getText()).trim();
        String pass = String.valueOf(etPassword.getText());
        tilPassword.setError(null);

        if (name.isEmpty() || pass.isEmpty()) {
            Toast.makeText(this, "Enter username and password", Toast.LENGTH_SHORT).show();
            return;
        }

        User user = db.login(name, pass);
        if (user == null) {
            tilPassword.setError("Wrong username or password");
            return;
        }

        Session.username = user.username;
        Session.role = user.role;
        Session.customerId = user.customerId;

        // Customers get their own screens; staff and admins get the shop screens.
        boolean customer = Keys.ROLE_CUSTOMER.equals(user.role);
        Intent intent = new Intent(this, customer ? CustomerHomeActivity.class : MainActivity.class);
        intent.putExtra(Keys.USERNAME, user.username);
        intent.putExtra(Keys.ROLE, user.role);
        startActivity(intent);
        finish();
    }
}
