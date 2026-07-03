package com.strangerbond.realtime_object;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.annotation.SuppressLint;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class DetectionAdapter extends RecyclerView.Adapter<DetectionAdapter.ViewHolder> {

    private List<DetectionResult> detectionResults = new ArrayList<>();

    @SuppressLint("NotifyDataSetChanged")
    public void setDetections(List<DetectionResult> results) {
        this.detectionResults = results;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_detection, parent, false);
        return new ViewHolder(view);
    }

    @SuppressLint("SetTextI18n")
    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        DetectionResult result = detectionResults.get(position);
        holder.tvObjectName.setText(result.getLabel());
        holder.tvConfidence.setText((int)(result.getConfidence() * 100) + "%");
        holder.tvTime.setText(Utils.formatTime(result.getTimestamp()));
    }

    @Override
    public int getItemCount() {
        return detectionResults.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvObjectName, tvConfidence, tvTime;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvObjectName = itemView.findViewById(R.id.tvObjectName);
            tvConfidence = itemView.findViewById(R.id.tvConfidence);
            tvTime = itemView.findViewById(R.id.tvTime);
        }
    }
}
