package com.petsy.app;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

/** One list for both reservations and appointments. */
public class RequestAdapter extends RecyclerView.Adapter<RequestAdapter.VH> {

    public static class Row {
        public long id;
        public boolean appointment;
        public String title;
        public String subtitle;
        public String status;
    }

    public interface Listener {
        void onRowClick(Row row);
    }

    private final List<Row> items = new ArrayList<>();
    private final Listener listener;

    public RequestAdapter(Listener listener) {
        this.listener = listener;
    }

    public void setItems(List<Row> rows) {
        items.clear();
        items.addAll(rows);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new VH(LayoutInflater.from(parent.getContext()).inflate(R.layout.item_request, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        Row r = items.get(position);
        h.tvTitle.setText(r.title);
        h.tvSub.setText(r.subtitle);
        h.tvStatus.setText(r.status);

        int color;
        switch (r.status) {
            case "Approved":
            case "Confirmed":
            case "Completed":
                color = R.color.teal;
                break;
            case "Pending":
            case "Requested":
            case "Overdue":
            case "Due soon":
                color = R.color.accent;
                break;
            default:
                color = r.status.startsWith("Low") ? R.color.accent : R.color.muted;
        }
        h.tvStatus.setTextColor(ContextCompat.getColor(h.itemView.getContext(), color));
        h.itemView.setOnClickListener(v -> listener.onRowClick(r));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class VH extends RecyclerView.ViewHolder {
        final TextView tvTitle, tvSub, tvStatus;

        VH(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tvReqTitle);
            tvSub = itemView.findViewById(R.id.tvReqSub);
            tvStatus = itemView.findViewById(R.id.tvReqStatus);
        }
    }
}
