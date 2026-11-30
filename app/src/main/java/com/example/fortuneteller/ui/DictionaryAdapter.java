package com.example.fortuneteller.ui;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.fortuneteller.R;
import com.example.fortuneteller.model.Hexagram;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class DictionaryAdapter extends RecyclerView.Adapter<DictionaryAdapter.ViewHolder> {

    public interface OnHexagramClickListener {
        void onHexagramClick(Hexagram hexagram);
    }

    private List<Hexagram> hexagrams = new ArrayList<>();
    private final OnHexagramClickListener listener;

    public DictionaryAdapter(OnHexagramClickListener listener) {
        this.listener = listener;
    }

    public void setHexagrams(List<Hexagram> list) {
        this.hexagrams = list != null ? list : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_hexagram_dict, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Hexagram h = hexagrams.get(position);
        holder.tvSeq.setText(String.format(Locale.getDefault(), "%02d", h.getSequenceNumber()));
        holder.tvName.setText(h.getName());
        holder.tvTrigrams.setText(h.getUpperTrigramName() + "上 " + h.getLowerTrigramName() + "下");

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onHexagramClick(h);
        });
    }

    @Override
    public int getItemCount() {
        return hexagrams.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvSeq, tvName, tvTrigrams;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvSeq = itemView.findViewById(R.id.tv_dict_seq);
            tvName = itemView.findViewById(R.id.tv_dict_name);
            tvTrigrams = itemView.findViewById(R.id.tv_dict_trigrams);
        }
    }
}
