package com.petsy.app;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class SaleAdapter extends RecyclerView.Adapter<SaleAdapter.VH> {

    public interface Listener {
        void onSaleClick(Sale sale);
    }

    private final List<Sale> items = new ArrayList<>();
    private final Listener listener;

    public SaleAdapter(Listener listener) {
        this.listener = listener;
    }

    public void setItems(List<Sale> sales) {
        items.clear();
        items.addAll(sales);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new VH(LayoutInflater.from(parent.getContext()).inflate(R.layout.item_sale, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        Sale s = items.get(position);
        h.tvInvoice.setText(Fmt.invoiceNo(s.id));
        h.tvCustomer.setText(s.customerName == null || s.customerName.isEmpty()
                ? "Walk-in customer" : s.customerName);
        h.tvDate.setText(Fmt.date(s.createdAt));
        h.tvTotal.setText(Fmt.rupees(s.total));
        h.tvPayment.setText(s.payment);
        h.itemView.setOnClickListener(v -> listener.onSaleClick(s));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class VH extends RecyclerView.ViewHolder {
        final TextView tvInvoice, tvCustomer, tvDate, tvTotal, tvPayment;

        VH(@NonNull View itemView) {
            super(itemView);
            tvInvoice = itemView.findViewById(R.id.tvInvoice);
            tvCustomer = itemView.findViewById(R.id.tvSaleCustomer);
            tvDate = itemView.findViewById(R.id.tvSaleDate);
            tvTotal = itemView.findViewById(R.id.tvSaleTotal);
            tvPayment = itemView.findViewById(R.id.tvSalePayment);
        }
    }
}
