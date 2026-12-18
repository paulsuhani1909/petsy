package com.petsy.app;

import android.graphics.Bitmap;
import android.graphics.drawable.GradientDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class PetAdapter extends RecyclerView.Adapter<PetAdapter.VH> {

    public interface OnPetClickListener {
        void onPetClick(Pet pet);
    }

    private final List<Pet> items = new ArrayList<>();
    private final OnPetClickListener listener;

    public PetAdapter(OnPetClickListener listener) {
        this.listener = listener;
    }

    public void setItems(List<Pet> pets) {
        items.clear();
        items.addAll(pets);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_pet, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        Pet p = items.get(position);
        h.tvName.setText(p.name);
        h.tvInfo.setText(p.getAgeText() + " · " + p.gender);
        h.tvPrice.setText(String.format(Locale.getDefault(), "₹%,.0f", p.price));

        if (p.sold) {
            h.tvStatus.setText("Sold");
            h.tvStatus.setTextColor(ContextCompat.getColor(h.itemView.getContext(), R.color.muted));
        } else if (p.reservedFor > 0) {
            h.tvStatus.setText("Reserved");
            h.tvStatus.setTextColor(ContextCompat.getColor(h.itemView.getContext(), R.color.accent));
        } else if (p.vaccinated) {
            h.tvStatus.setText("Vaccinated");
            h.tvStatus.setTextColor(ContextCompat.getColor(h.itemView.getContext(), R.color.teal));
        } else {
            h.tvStatus.setText("Not vaccinated");
            h.tvStatus.setTextColor(ContextCompat.getColor(h.itemView.getContext(), R.color.accent));
        }

        GradientDrawable bg = (GradientDrawable) h.tile.getBackground().mutate();
        bg.setColor(ContextCompat.getColor(h.itemView.getContext(), tileColor(p.category)));

        Bitmap photo = PhotoHelper.toBitmap(p.photo);
        if (photo != null) {
            h.ivPhoto.setImageBitmap(photo);
            h.ivPhoto.setVisibility(View.VISIBLE);
            h.ivPaw.setVisibility(View.GONE);
        } else {
            h.ivPhoto.setVisibility(View.GONE);
            h.ivPaw.setVisibility(View.VISIBLE);
        }

        h.itemView.setOnClickListener(v -> listener.onPetClick(p));
    }

    private int tileColor(String category) {
        if ("Dogs".equals(category)) return R.color.tile_dogs;
        if ("Cats".equals(category)) return R.color.tile_cats;
        if ("Birds".equals(category)) return R.color.tile_birds;
        if ("Fish".equals(category)) return R.color.tile_fish;
        return R.color.tile_other;
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class VH extends RecyclerView.ViewHolder {
        final View tile;
        final ImageView ivPhoto, ivPaw;
        final TextView tvName, tvInfo, tvStatus, tvPrice;

        VH(@NonNull View itemView) {
            super(itemView);
            tile = itemView.findViewById(R.id.tile);
            ivPhoto = itemView.findViewById(R.id.ivPhoto);
            ivPaw = itemView.findViewById(R.id.ivPaw);
            tvName = itemView.findViewById(R.id.tvName);
            tvInfo = itemView.findViewById(R.id.tvInfo);
            tvStatus = itemView.findViewById(R.id.tvStatus);
            tvPrice = itemView.findViewById(R.id.tvPrice);
        }
    }
}
