package com.example.fortuneteller.ui;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.cardview.widget.CardView;
import androidx.fragment.app.Fragment;

import com.example.fortuneteller.R;
import com.example.fortuneteller.db.FortuneRepository;
import com.example.fortuneteller.model.DivinationRecord;
import com.example.fortuneteller.model.Hexagram;
import com.example.fortuneteller.model.RecordLine;

import java.util.List;

public class ChartFragment extends Fragment {

    private TextView tvQuestion, tvDatetime, tvGanzhi;
    private TextView tvOrigHexName, tvOrigPalaceInfo;
    private TextView tvChgHexName, tvChgPalaceInfo;
    private LinearLayout llOriginalLinesContainer, llChangedLinesContainer;
    private CardView cardChangedHexagram;
    private TextView tvGuaCi;
    private EditText etChartNote;
    private Button btnSaveNote;

    private FortuneRepository repository;
    private DivinationRecord currentRecord;

    public static ChartFragment newInstance(DivinationRecord record) {
        ChartFragment fragment = new ChartFragment();
        fragment.currentRecord = record;
        return fragment;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View root = inflater.inflate(R.layout.fragment_chart, container, false);
        repository = new FortuneRepository(requireContext());

        initViews(root);

        if (currentRecord == null) {
            List<DivinationRecord> all = repository.getAllDivinationRecords();
            if (!all.isEmpty()) {
                currentRecord = all.get(0);
            }
        }

        displayRecordDetails(inflater);

        btnSaveNote.setOnClickListener(v -> saveNotes());

        return root;
    }

    private void initViews(View root) {
        tvQuestion = root.findViewById(R.id.tv_chart_question);
        tvDatetime = root.findViewById(R.id.tv_chart_datetime);
        tvGanzhi = root.findViewById(R.id.tv_chart_ganzhi);

        tvOrigHexName = root.findViewById(R.id.tv_original_hexagram_name);
        tvOrigPalaceInfo = root.findViewById(R.id.tv_original_palace_info);
        llOriginalLinesContainer = root.findViewById(R.id.ll_original_lines_container);

        cardChangedHexagram = root.findViewById(R.id.card_changed_hexagram);
        tvChgHexName = root.findViewById(R.id.tv_changed_hexagram_name);
        tvChgPalaceInfo = root.findViewById(R.id.tv_changed_palace_info);
        llChangedLinesContainer = root.findViewById(R.id.ll_changed_lines_container);

        tvGuaCi = root.findViewById(R.id.tv_gua_ci);
        etChartNote = root.findViewById(R.id.et_chart_note);
        btnSaveNote = root.findViewById(R.id.btn_save_note);
    }

    private void displayRecordDetails(LayoutInflater inflater) {
        if (currentRecord == null) {
            tvQuestion.setText("占卜問題：尚無占卜紀錄，請先前往「起卦」頁面。");
            tvDatetime.setText("起卦時間：--");
            tvGanzhi.setText("四柱干支：--");
            tvOrigHexName.setText("本卦：--");
            tvOrigPalaceInfo.setText("宮位：--");
            cardChangedHexagram.setVisibility(View.GONE);
            return;
        }

        // Header info
        tvQuestion.setText("占卜問題：" + currentRecord.getQuestion());
        if (currentRecord.getCalendar() != null) {
            tvDatetime.setText("起卦時間：" + currentRecord.getCalendar().getLocalDatetime());
            tvGanzhi.setText("四柱：" + currentRecord.getCalendar().getFullGanzhiDisplay());
        }

        // 1. Original Hexagram (本卦) Header & 6 Lines
        Hexagram orig = currentRecord.getOriginalHexagram();
        if (orig != null) {
            tvOrigHexName.setText("本卦：" + orig.getName());
            tvOrigPalaceInfo.setText(orig.getPalaceElement() + "宮 (" + orig.getUpperTrigramName() + "上 " + orig.getLowerTrigramName() + "下)");
        }

        llOriginalLinesContainer.removeAllViews();
        List<RecordLine> origLines = currentRecord.getOriginalLines();
        if (origLines != null && !origLines.isEmpty()) {
            // Populate from Line 6 (上爻) down to Line 1 (初爻)
            for (int i = origLines.size() - 1; i >= 0; i--) {
                View lineView = createLineRowView(inflater, origLines.get(i), llOriginalLinesContainer);
                llOriginalLinesContainer.addView(lineView);
            }
        }

        // 2. Changed Hexagram (變卦) Header & 6 Lines
        Hexagram chg = currentRecord.getChangedHexagram();
        List<RecordLine> chgLines = currentRecord.getChangedLines();

        if (chg != null && chgLines != null && !chgLines.isEmpty()) {
            cardChangedHexagram.setVisibility(View.VISIBLE);
            tvChgHexName.setText("變卦：" + chg.getName());
            tvChgPalaceInfo.setText(chg.getPalaceElement() + "宮 (" + chg.getUpperTrigramName() + "上 " + chg.getLowerTrigramName() + "下)");

            llChangedLinesContainer.removeAllViews();
            for (int i = chgLines.size() - 1; i >= 0; i--) {
                View lineView = createLineRowView(inflater, chgLines.get(i), llChangedLinesContainer);
                llChangedLinesContainer.addView(lineView);
            }
        } else {
            cardChangedHexagram.setVisibility(View.GONE);
        }

        // Gua Ci
        if (orig != null) {
            String text = "【" + orig.getName() + "】\n宮位屬性：" + orig.getPalaceElement() + "宮 (" + orig.getUpperTrigramName() + "上 " + orig.getLowerTrigramName() + "下)";
            if (chg != null) {
                text += "\n【變卦：" + chg.getName() + "】\n宮位屬性：" + chg.getPalaceElement() + "宮 (" + chg.getUpperTrigramName() + "上 " + chg.getLowerTrigramName() + "下)";
            }
            tvGuaCi.setText(text);
        }

        // Note
        etChartNote.setText(currentRecord.getNotes() != null ? currentRecord.getNotes() : "");
    }

    private View createLineRowView(LayoutInflater inflater, RecordLine line, ViewGroup parent) {
        View row = inflater.inflate(R.layout.item_hexagram_line, parent, false);

        TextView tvSpirit = row.findViewById(R.id.tv_line_spirit);
        TextView tvRelative = row.findViewById(R.id.tv_line_relative);
        TextView tvGanzhi = row.findViewById(R.id.tv_line_ganzhi);
        TextView tvPos = row.findViewById(R.id.tv_line_pos);
        ImageView ivLineImage = row.findViewById(R.id.iv_line_image);
        TextView tvShiying = row.findViewById(R.id.tv_line_shiying);
        TextView tvStrength = row.findViewById(R.id.tv_line_strength);

        tvSpirit.setText(line.getSixSpiritName() != null ? line.getSixSpiritName() : "");
        tvRelative.setText(line.getSixRelative() != null ? line.getSixRelative() : "");

        String ganzhiText = (line.getHeavenlyStemName() != null ? line.getHeavenlyStemName() : "") +
                            (line.getEarthlyBranchName() != null ? line.getEarthlyBranchName() : "") +
                            (line.getFiveElementName() != null ? line.getFiveElementName() : "");
        tvGanzhi.setText(ganzhiText);
        tvPos.setText(line.getLineName() != null ? line.getLineName() : "");

        // Select vector drawable image for Yang / Yin / Moving lines
        int imageRes;
        if (line.getBitValue() == 1) { // 陽爻
            imageRes = line.isMoving() ? R.drawable.ic_yang_moving_line : R.drawable.ic_yang_line;
        } else { // 陰爻 (中間斷開)
            imageRes = line.isMoving() ? R.drawable.ic_yin_moving_line : R.drawable.ic_yin_line;
        }
        ivLineImage.setImageResource(imageRes);

        tvShiying.setText(line.isShi() ? "[世]" : (line.isYing() ? "[應]" : ""));
        tvStrength.setText(line.getStrengthStatus() != null ? line.getStrengthStatus() : "");

        return row;
    }

    private void saveNotes() {
        if (currentRecord == null) return;
        String notes = etChartNote.getText().toString().trim();
        boolean success = repository.updateDivinationNotes(currentRecord.getId(), null, notes);
        if (success) {
            currentRecord.setNotes(notes);
            Toast.makeText(requireContext(), "已成功更新備註！", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(requireContext(), "更新備註失敗", Toast.LENGTH_SHORT).show();
        }
    }
}
