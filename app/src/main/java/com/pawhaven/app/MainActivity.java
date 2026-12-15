package com.pawhaven.app;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.List;

public class MainActivity extends AppCompatActivity {

    private PetDBHelper db;
    private PetAdapter adapter;
    private TextView tvCount, tvEmpty;
    private String category = "All";
    private String query = "";
    private String username;
    private String role;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        db = new PetDBHelper(this);
        username = getIntent().getStringExtra(Keys.USERNAME);
        role = getIntent().getStringExtra(Keys.ROLE);

        TextView tvGreeting = findViewById(R.id.tvGreeting);
        tvGreeting.setText("Hi, " + username + " (" + role + ")");
        tvCount = findViewById(R.id.tvCount);
        tvEmpty = findViewById(R.id.tvEmpty);

        RecyclerView recycler = findViewById(R.id.recyclerPets);
        recycler.setLayoutManager(new LinearLayoutManager(this));
        adapter = new PetAdapter(pet -> {
            Intent intent = new Intent(this, PetDetailActivity.class);
            intent.putExtra(Keys.PET_ID, pet.id);
            intent.putExtra(Keys.ROLE, role);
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

        View.OnClickListener comingSoon = v ->
                Toast.makeText(this, "Coming in Phase 2", Toast.LENGTH_SHORT).show();
        findViewById(R.id.navSales).setOnClickListener(comingSoon);
        findViewById(R.id.navCustomers).setOnClickListener(comingSoon);
        findViewById(R.id.navDashboard).setOnClickListener(comingSoon);
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadPets(); // refresh after returning from add, edit or delete
    }

    private void loadPets() {
        List<Pet> pets = db.getPets(query, category);
        adapter.setItems(pets);
        tvCount.setText(pets.size() + (pets.size() == 1 ? " pet" : " pets"));
        tvEmpty.setVisibility(pets.isEmpty() ? View.VISIBLE : View.GONE);
    }
}
