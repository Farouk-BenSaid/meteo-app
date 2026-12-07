package com.example.meteo.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.meteo.R;
import com.example.meteo.models.SavedLocation;

import java.util.ArrayList;
import java.util.List;

public class LocationAdapter extends RecyclerView.Adapter<LocationAdapter.ViewHolder> {

    public interface Listener {
        void onClick(SavedLocation location);

        void onDelete(SavedLocation location);
    }

    private final List<SavedLocation> items = new ArrayList<>();
    private final boolean showDelete;
    private final Listener listener;

    public LocationAdapter(boolean showDelete, Listener listener) {
        this.showDelete = showDelete;
        this.listener = listener;
    }

    public void submit(List<SavedLocation> newItems) {
        items.clear();
        items.addAll(newItems);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_location, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        SavedLocation item = items.get(position);
        String subtitle = item.getSubtitle();

        holder.tvName.setText(item.getName());
        holder.tvSubtitle.setText(subtitle);
        holder.tvSubtitle.setVisibility(subtitle.isEmpty() ? View.GONE : View.VISIBLE);
        holder.btnDelete.setVisibility(showDelete ? View.VISIBLE : View.GONE);

        holder.itemView.setOnClickListener(v -> listener.onClick(item));
        holder.btnDelete.setOnClickListener(v -> listener.onDelete(item));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        final TextView tvName;
        final TextView tvSubtitle;
        final ImageButton btnDelete;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvName);
            tvSubtitle = itemView.findViewById(R.id.tvSubtitle);
            btnDelete = itemView.findViewById(R.id.btnDelete);
        }
    }
}