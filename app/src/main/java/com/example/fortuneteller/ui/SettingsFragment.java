package com.example.fortuneteller.ui;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.fortuneteller.R;
import com.example.fortuneteller.db.FortuneRepository;

public class SettingsFragment extends Fragment {

    private Button btnExportJson;
    private EditText etJsonPreview;
    private FortuneRepository repository;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View root = inflater.inflate(R.layout.fragment_settings, container, false);
        repository = new FortuneRepository(requireContext());

        btnExportJson = root.findViewById(R.id.btn_export_json);
        etJsonPreview = root.findViewById(R.id.et_json_preview);

        btnExportJson.setOnClickListener(v -> exportBackupData());

        return root;
    }

    private void exportBackupData() {
        try {
            String json = repository.exportBackupJson();
            etJsonPreview.setText(json);
            Toast.makeText(requireContext(), "已成功匯出 JSON 備份資料！", Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            Toast.makeText(requireContext(), "匯出失敗：" + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }
}
