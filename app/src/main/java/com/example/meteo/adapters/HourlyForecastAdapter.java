package com.example.meteo.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.meteo.R;
import com.example.meteo.models.HourlyForecast;
import com.example.meteo.utils.UnitFormatter;
import com.example.meteo.utils.WeatherMapper;

import java.util.ArrayList;
import java.util.List;

public class HourlyForecastAdapter
        extends RecyclerView.Adapter<HourlyForecastAdapter.ViewHolder> {

    private final List<HourlyForecast> items = new ArrayList<>();
    private boolean fahrenheit = false;

    public void submit(List<HourlyForecast> newItems, boolean fahrenheit) {
        items.clear();
        items.addAll(newItems);
        this.fahrenheit = fahrenheit;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_hourly_forecast, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        HourlyForecast item = items.get(position);
        Context context = holder.itemView.getContext();
        holder.tvTime.setText(position == 0
                ? context.getString(R.string.now)
                : UnitFormatter.timeOfDay(item.time));
        holder.ivIcon.setImageResource(WeatherMapper.getIconRes(item.weatherCode, item.isDay));
        holder.tvTemp.setText(UnitFormatter.temp(item.temperature, fahrenheit));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        final TextView tvTime;
        final ImageView ivIcon;
        final TextView tvTemp;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTime = itemView.findViewById(R.id.tvTime);
            ivIcon = itemView.findViewById(R.id.ivIcon);
            tvTemp = itemView.findViewById(R.id.tvTemp);
        }
    }
}