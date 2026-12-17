package com.example.checkpoint;

import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.checkpoint.model.ActivityItem;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ActivityAdapter extends RecyclerView.Adapter<ActivityAdapter.ActivityViewHolder> {

    public interface OnActivityClickListener {
        void onActivityClick(ActivityItem item);
    }

    public interface OnActivityLongClickListener {
        boolean onActivityLongClick(ActivityItem item);
    }

    private final List<ActivityItem> items = new ArrayList<>();
    private final Map<Long, Integer> entryCounts = new HashMap<>();
    private final OnActivityClickListener clickListener;
    private OnActivityLongClickListener longClickListener;

    public ActivityAdapter(OnActivityClickListener clickListener) {
        this.clickListener = clickListener;
    }

    public void setOnActivityLongClickListener(OnActivityLongClickListener longClickListener) {
        this.longClickListener = longClickListener;
    }

    public void setItems(List<ActivityItem> newItems, Map<Long, Integer> newEntryCounts) {
        items.clear();
        if (newItems != null) {
            items.addAll(newItems);
        }
        entryCounts.clear();
        if (newEntryCounts != null) {
            entryCounts.putAll(newEntryCounts);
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
        int logCount = entryCounts.containsKey(item.getId()) ? entryCounts.get(item.getId()) : 0;
        String logLabel = logCount == 1 ? "1 log" : logCount + " logs";

        holder.textTitle.setText(item.getTitle());
        holder.textMeta.setText(item.getCategory() + " • " + item.getStartDate() + " • " + logLabel);
        holder.textStatus.setText(item.getStatus().getLabel());

        if (!TextUtils.isEmpty(item.getFinalComment())) {
            holder.textFinalComment.setText("Note: " + item.getFinalComment());
            holder.textFinalComment.setVisibility(View.VISIBLE);
        } else {
            holder.textFinalComment.setVisibility(View.GONE);
        }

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
        final TextView textFinalComment;

        ActivityViewHolder(@NonNull View itemView) {
            super(itemView);
            textTitle = itemView.findViewById(R.id.textActivityTitle);
            textMeta = itemView.findViewById(R.id.textActivityMeta);
            textStatus = itemView.findViewById(R.id.textActivityStatus);
            textFinalComment = itemView.findViewById(R.id.textActivityFinalComment);
        }
    }
}