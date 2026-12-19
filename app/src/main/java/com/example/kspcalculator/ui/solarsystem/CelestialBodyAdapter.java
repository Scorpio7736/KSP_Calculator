package com.example.kspcalculator.ui.solarsystem;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.kspcalculator.R;
import com.example.kspcalculator.model.Celestial_Body;

import java.util.List;

public class CelestialBodyAdapter extends RecyclerView.Adapter<CelestialBodyAdapter.ViewHolder> {

    private final List<Celestial_Body> celestialBodies;
    private OnItemClickListener listener;

    public interface OnItemClickListener {
        void onItemClick(Celestial_Body celestialBody);
    }

    public void setOnItemClickListener(OnItemClickListener listener) {
        this.listener = listener;
    }

    public CelestialBodyAdapter(List<Celestial_Body> celestialBodies) {
        this.celestialBodies = celestialBodies;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.list_item_celestial_body, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Celestial_Body celestialBody = celestialBodies.get(position);
        holder.name.setText(celestialBody.getName());
        holder.image.setImageResource(celestialBody.getImageResId());

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onItemClick(celestialBody);
            }
        });
    }

    @Override
    public int getItemCount() {
        return celestialBodies.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        public final ImageView image;
        public final TextView name;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            image = itemView.findViewById(R.id.celestial_body_image);
            name = itemView.findViewById(R.id.celestial_body_name);
        }
    }
}
