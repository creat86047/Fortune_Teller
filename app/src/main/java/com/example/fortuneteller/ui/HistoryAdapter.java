package com.example.fortuneteller.ui;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.fortuneteller.R;
import com.example.fortuneteller.model.DivinationRecord;

import java.util.ArrayList;
import java.util.List;

public class HistoryAdapter extends RecyclerView.Adapter<HistoryAdapter.ViewHolder> {

    public interface OnRecordClickListener {
        void onRecordClick(DivinationRecord record);
        void onDeleteClick(DivinationRecord record);
    }

    private List<DivinationRecord> records = new ArrayList<>();
    private final OnRecordClickListener listener;

    public HistoryAdapter(OnRecordClickListener listener) {
        this.listener = listener;
    }

    public void setRecords(List<DivinationRecord> records) {
        this.records = records != null ? records : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_divination_record, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        DivinationRecord record = records.get(position);
        holder.tvQuestion.setText(record.getQuestion());

        String hexText = "";
        if (record.getOriginalHexagram() != null) {
            hexText = record.getOriginalHexagram().getName();
        }
        if (record.getChangedHexagram() != null) {
            hexText += " ➔ " + record.getChangedHexagram().getName();
        }
        holder.tvHexagrams.setText(hexText);

        holder.tvDatetime.setText(record.getCreatedAt() != null ? record.getCreatedAt() : "");
        holder.tvNote.setText(record.getNotes() != null && !record.getNotes().isEmpty() ? "備註: " + record.getNotes() : "無備註");

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onRecordClick(record);
        });

        holder.btnDelete.setOnClickListener(v -> {
            if (listener != null) listener.onDeleteClick(record);
        });
    }

    @Override
    public int getItemCount() {
        return records.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvQuestion, tvHexagrams, tvDatetime, tvNote;
        ImageButton btnDelete;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvQuestion = itemView.findViewById(R.id.tv_item_question);
            tvHexagrams = itemView.findViewById(R.id.tv_item_hexagrams);
            tvDatetime = itemView.findViewById(R.id.tv_item_datetime);
            tvNote = itemView.findViewById(R.id.tv_item_note);
            btnDelete = itemView.findViewById(R.id.btn_item_delete);
        }
    }
}
