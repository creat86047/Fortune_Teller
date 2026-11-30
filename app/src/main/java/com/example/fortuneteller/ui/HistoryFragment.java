package com.example.fortuneteller.ui;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.fortuneteller.MainActivity;
import com.example.fortuneteller.R;
import com.example.fortuneteller.db.FortuneRepository;
import com.example.fortuneteller.model.DivinationRecord;

import java.util.List;

public class HistoryFragment extends Fragment implements HistoryAdapter.OnRecordClickListener {

    private RecyclerView rvHistory;
    private TextView tvHistoryEmpty;
    private HistoryAdapter adapter;
    private FortuneRepository repository;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View root = inflater.inflate(R.layout.fragment_history, container, false);
        repository = new FortuneRepository(requireContext());

        rvHistory = root.findViewById(R.id.rv_history);
        tvHistoryEmpty = root.findViewById(R.id.tv_history_empty);

        rvHistory.setLayoutManager(new LinearLayoutManager(requireContext()));
        adapter = new HistoryAdapter(this);
        rvHistory.setAdapter(adapter);

        loadHistoryData();

        return root;
    }

    @Override
    public void onResume() {
        super.onResume();
        loadHistoryData();
    }

    private void loadHistoryData() {
        List<DivinationRecord> records = repository.getAllDivinationRecords();
        if (records.isEmpty()) {
            tvHistoryEmpty.setVisibility(View.VISIBLE);
            rvHistory.setVisibility(View.GONE);
        } else {
            tvHistoryEmpty.setVisibility(View.GONE);
            rvHistory.setVisibility(View.VISIBLE);
            adapter.setRecords(records);
        }
    }

    @Override
    public void onRecordClick(DivinationRecord record) {
        if (getActivity() instanceof MainActivity) {
            ((MainActivity) getActivity()).showDivinationChart(record);
        }
    }

    @Override
    public void onDeleteClick(DivinationRecord record) {
        new AlertDialog.Builder(requireContext())
            .setTitle("確認刪除紀錄")
            .setMessage("確定要刪除此筆占卜紀錄嗎？刪除後無法復原。")
            .setPositiveButton("刪除", (dialog, which) -> {
                boolean deleted = repository.deleteDivinationRecord(record.getId());
                if (deleted) {
                    Toast.makeText(requireContext(), "已刪除紀錄", Toast.LENGTH_SHORT).show();
                    loadHistoryData();
                } else {
                    Toast.makeText(requireContext(), "刪除失敗", Toast.LENGTH_SHORT).show();
                }
            })
            .setNegativeButton("取消", null)
            .show();
    }
}
