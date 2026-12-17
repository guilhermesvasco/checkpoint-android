package com.example.checkpoint;

import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.checkpoint.model.CheckPointEntry;

import java.util.ArrayList;
import java.util.List;

public class CheckPointEntryAdapter extends RecyclerView.Adapter<CheckPointEntryAdapter.EntryViewHolder> {

    private final List<CheckPointEntry> entries = new ArrayList<>();

    public void setEntries(List<CheckPointEntry> newEntries) {
        entries.clear();
        if (newEntries != null) {
            entries.addAll(newEntries);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public EntryViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_checkpoint_entry, parent, false);
        return new EntryViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull EntryViewHolder holder, int position) {
        CheckPointEntry entry = entries.get(position);
        holder.textDate.setText(entry.getEntryDate());
        holder.textProgressNote.setText(entry.getProgressNote());

        if (!TextUtils.isEmpty(entry.getComment())) {
            holder.textComment.setText("Note: " + entry.getComment());
            holder.textComment.setVisibility(View.VISIBLE);
        } else {
            holder.textComment.setVisibility(View.GONE);
        }
    }

    @Override
    public int getItemCount() {
        return entries.size();
    }

    static class EntryViewHolder extends RecyclerView.ViewHolder {
        final TextView textDate;
        final TextView textProgressNote;
        final TextView textComment;

        EntryViewHolder(@NonNull View itemView) {
            super(itemView);
            textDate = itemView.findViewById(R.id.textEntryDate);
            textProgressNote = itemView.findViewById(R.id.textEntryProgressNote);
            textComment = itemView.findViewById(R.id.textEntryComment);
        }
    }
}