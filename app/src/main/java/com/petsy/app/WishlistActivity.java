package com.petsy.app;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class WishlistActivity extends AppCompatActivity {

    private PetDBHelper db;
    private PetAdapter adapter;
    private TextView tvSub, tvEmpty;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (!AuthHelper.requireLogin(this)) return;
        setContentView(R.layout.activity_wishlist);

        db = new PetDBHelper(this);
        ((TextView) findViewById(R.id.tvHeaderTitle)).setText("Wishlist");
        tvSub = findViewById(R.id.tvHeaderSub);
        tvEmpty = findViewById(R.id.tvEmpty);

        RecyclerView recycler = findViewById(R.id.recyclerWishlist);
        recycler.setLayoutManager(new LinearLayoutManager(this));
        adapter = new PetAdapter(pet -> {
            Intent intent = new Intent(this, PetDetailActivity.class);
            intent.putExtra(Keys.PET_ID, pet.id);
            intent.putExtra(Keys.ROLE, Session.role);
            startActivity(intent);
        });
        recycler.setAdapter(adapter);
        CustomerNavHelper.setup(this, R.id.cnavWishlist);
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (db == null) return;
        List<Pet> pets = db.getWishlist(Session.customerId);
        adapter.setItems(pets);
        tvSub.setText(pets.size() + (pets.size() == 1 ? " saved pet" : " saved pets"));
        tvEmpty.setVisibility(pets.isEmpty() ? View.VISIBLE : View.GONE);
    }
}
