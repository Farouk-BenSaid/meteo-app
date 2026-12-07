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
import com.example.meteo.models.DailyForecast;
import com.example.meteo.utils.UnitFormatter;
import com.example.meteo.utils.WeatherMapper;

import java.util.ArrayList;
import java.util.List;

public class DailyForecastAdapter
        extends RecyclerView.Adapter<DailyForecastAdapter.ViewHolder> {

    private final List<DailyForecast> items = new ArrayList<>();
    private boolean fahrenheit = false;

    public void submit(List<DailyForecast> newItems, boolean fahrenheit) {
        items.clear();
        items.addAll(newItems);
        this.fahrenheit = fahrenheit;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_daily_forecast, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        DailyForecast item = items.get(position);
        Context context = holder.itemView.getContext();
        holder.tvDay.setText(position == 0
                ? context.getString(R.string.today)
                : UnitFormatter.weekday(item.date));
        holder.ivIcon.setImageResource(WeatherMapper.getIconRes(item.weatherCode, true));
        holder.tvRain.setText(UnitFormatter.percent(item.precipitationProbability));
        holder.tvMin.setText(UnitFormatter.temp(item.temperatureMin, fahrenheit));
        holder.tvMax.setText(UnitFormatter.temp(item.temperatureMax, fahrenheit));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        final TextView tvDay;
        final ImageView ivIcon;
        final TextView tvRain;
        final TextView tvMin;
        final TextView tvMax;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvDay = itemView.findViewById(R.id.tvDay);
            ivIcon = itemView.findViewById(R.id.ivIcon);
            tvRain = itemView.findViewById(R.id.tvRain);
            tvMin = itemView.findViewById(R.id.tvMin);
            tvMax = itemView.findViewById(R.id.tvMax);
        }
    }
}