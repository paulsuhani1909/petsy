package com.petsy.app;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class CustomerAdapter extends RecyclerView.Adapter<CustomerAdapter.VH> {

    public interface Listener {
        void onCustomerClick(Customer customer);
    }

    private final List<Customer> items = new ArrayList<>();
    private final Listener listener;

    public CustomerAdapter(Listener listener) {
        this.listener = listener;
    }

    public void setItems(List<Customer> customers) {
        items.clear();
        items.addAll(customers);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new VH(LayoutInflater.from(parent.getContext()).inflate(R.layout.item_customer, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        Customer c = items.get(position);
        h.tvInitial.setText(c.name.isEmpty() ? "?" : c.name.substring(0, 1).toUpperCase());
        h.tvName.setText(c.name);
        String phone = c.phone == null || c.phone.isEmpty() ? "No phone number" : c.phone;
        h.tvPhone.setText(phone);
        h.itemView.setOnClickListener(v -> listener.onCustomerClick(c));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class VH extends RecyclerView.ViewHolder {
        final TextView tvInitial, tvName, tvPhone;

        VH(@NonNull View itemView) {
            super(itemView);
            tvInitial = itemView.findViewById(R.id.tvInitial);
            tvName = itemView.findViewById(R.id.tvCustName);
            tvPhone = itemView.findViewById(R.id.tvCustPhone);
        }
    }
}
