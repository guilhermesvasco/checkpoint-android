package com.example.checkpoint;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.checkpoint.model.ActivityItem;

import java.util.ArrayList;
import java.util.List;

public class ActivityAdapter extends RecyclerView.Adapter<ActivityAdapter.ActivityViewHolder> {

    public interface OnActivityClickListener {
        void onActivityClick(ActivityItem item);
    }

    public interface OnActivityLongClickListener {
        boolean onActivityLongClick(ActivityItem item);
    }

    private final List<ActivityItem> items = new ArrayList<>();
    private final OnActivityClickListener clickListener;
    private OnActivityLongClickListener longClickListener;

    public ActivityAdapter(OnActivityClickListener clickListener) {
        this.clickListener = clickListener;
    }

    public void setOnActivityLongClickListener(OnActivityLongClickListener longClickListener) {
        this.longClickListener = longClickListener;
    }

    public void setItems(List<ActivityItem> newItems) {
        items.clear();
        if (newItems != null) {
            items.addAll(newItems);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ActivityViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_activity, parent, false);
        return new ActivityViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ActivityViewHolder holder, int position) {
        ActivityItem item = items.get(position);
        holder.textTitle.setText(item.getTitle());
        holder.textMeta.setText(item.getCategory() + " • " + item.getStartDate());
        holder.textStatus.setText(item.getStatus().name());

        holder.itemView.setOnClickListener(v -> {
            if (clickListener != null) {
                clickListener.onActivityClick(item);
            }
        });

        holder.itemView.setOnLongClickListener(v -> {
            if (longClickListener != null) {
                return longClickListener.onActivityLongClick(item);
            }
            return false;
        });
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class ActivityViewHolder extends RecyclerView.ViewHolder {
        final TextView textTitle;
        final TextView textMeta;
        final TextView textStatus;

        ActivityViewHolder(@NonNull View itemView) {
            super(itemView);
            textTitle = itemView.findViewById(R.id.textActivityTitle);
            textMeta = itemView.findViewById(R.id.textActivityMeta);
            textStatus = itemView.findViewById(R.id.textActivityStatus);
        }
    }
}