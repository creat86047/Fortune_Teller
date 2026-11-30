package com.example.fortuneteller.ui;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.fortuneteller.MainActivity;
import com.example.fortuneteller.R;
import com.example.fortuneteller.db.FortuneRepository;
import com.example.fortuneteller.engine.CoinTossEngine;
import com.example.fortuneteller.engine.GanzhiCalendarEngine;
import com.example.fortuneteller.engine.LiuYaoPaipanEngine;
import com.example.fortuneteller.model.CoinResult;
import com.example.fortuneteller.model.DivinationRecord;
import com.example.fortuneteller.model.Hexagram;
import com.example.fortuneteller.model.RecordCalendar;
import com.example.fortuneteller.model.RecordLine;

import java.util.Date;
import java.util.List;

public class DivinationFragment extends Fragment {

    private EditText etQuestion;
    private TextView tvTossStatus;
    private TextView tvCoin1, tvCoin2, tvCoin3;
    private Button btnTossCoins, btnResetToss, btnGenerateChart;

    private TextView tvLine1, tvLine2, tvLine3, tvLine4, tvLine5, tvLine6;

    private final CoinResult[] coinResults = new CoinResult[6];
    private int currentLineIndex = 0; // 0 to 5 (Line 1 to 6)

    private FortuneRepository repository;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View root = inflater.inflate(R.layout.fragment_divination, container, false);
        repository = new FortuneRepository(requireContext());

        initViews(root);
        setupListeners();
        resetDivination();

        return root;
    }

    private void initViews(View root) {
        etQuestion = root.findViewById(R.id.et_question);
        tvTossStatus = root.findViewById(R.id.tv_toss_status);

        tvCoin1 = root.findViewById(R.id.tv_coin_1);
        tvCoin2 = root.findViewById(R.id.tv_coin_2);
        tvCoin3 = root.findViewById(R.id.tv_coin_3);

        btnTossCoins = root.findViewById(R.id.btn_toss_coins);
        btnResetToss = root.findViewById(R.id.btn_reset_toss);
        btnGenerateChart = root.findViewById(R.id.btn_generate_chart);

        tvLine1 = root.findViewById(R.id.tv_line_1_result);
        tvLine2 = root.findViewById(R.id.tv_line_2_result);
        tvLine3 = root.findViewById(R.id.tv_line_3_result);
        tvLine4 = root.findViewById(R.id.tv_line_4_result);
        tvLine5 = root.findViewById(R.id.tv_line_5_result);
        tvLine6 = root.findViewById(R.id.tv_line_6_result);
    }

    private void setupListeners() {
        btnTossCoins.setOnClickListener(v -> performCoinToss());
        btnResetToss.setOnClickListener(v -> resetDivination());
        btnGenerateChart.setOnClickListener(v -> generateAndSaveChart());
    }

    private void performCoinToss() {
        if (currentLineIndex >= 6) return;

        int linePos = currentLineIndex + 1;
        CoinResult result = CoinTossEngine.tossCoins(linePos);
        coinResults[currentLineIndex] = result;

        // Update coin views
        tvCoin1.setText(result.getCoin1() == 1 ? "正面" : "反面");
        tvCoin2.setText(result.getCoin2() == 1 ? "正面" : "反面");
        tvCoin3.setText(result.getCoin3() == 1 ? "正面" : "反面");

        // Update line display table (clean without binary code)
        String lineText = result.getLineName() + "：" + result.getLineTypeDesc();
        getLineTextView(linePos).setText(lineText);

        currentLineIndex++;

        if (currentLineIndex < 6) {
            String nextLineName = getLineNameByPos(currentLineIndex + 1);
            tvTossStatus.setText("準備投擲第 " + (currentLineIndex + 1) + " 爻 (" + nextLineName + ")");
        } else {
            tvTossStatus.setText("六爻已完成！可點擊生成完整排盤。");
            btnTossCoins.setEnabled(false);
            btnGenerateChart.setEnabled(true);
        }
    }

    private void resetDivination() {
        currentLineIndex = 0;
        for (int i = 0; i < 6; i++) {
            coinResults[i] = null;
        }

        tvTossStatus.setText("準備投擲第 1 爻 (初爻)");
        tvCoin1.setText("正面");
        tvCoin2.setText("正面");
        tvCoin3.setText("正面");

        tvLine1.setText("（尚未投擲）");
        tvLine2.setText("（尚未投擲）");
        tvLine3.setText("（尚未投擲）");
        tvLine4.setText("（尚未投擲）");
        tvLine5.setText("（尚未投擲）");
        tvLine6.setText("（尚未投擲）");

        btnTossCoins.setEnabled(true);
        btnGenerateChart.setEnabled(false);
    }

    private void generateAndSaveChart() {
        if (currentLineIndex < 6) {
            Toast.makeText(requireContext(), "請先完成六次搖卦！", Toast.LENGTH_SHORT).show();
            return;
        }

        String question = etQuestion.getText().toString().trim();
        if (TextUtils.isEmpty(question)) {
            question = "未設定占卜問題";
        }

        // 1. Derive Original & Changed Hexagram binary codes
        String origBinary = CoinTossEngine.getOriginalBinaryCode(coinResults);
        String chgBinary = CoinTossEngine.getChangedBinaryCode(coinResults);
        boolean hasMoving = CoinTossEngine.hasMovingLines(coinResults);

        // 2. Fetch Hexagram models from DB
        Hexagram origHex = repository.getHexagramByBinary(origBinary);
        Hexagram chgHex = hasMoving ? repository.getHexagramByBinary(chgBinary) : null;

        if (origHex == null) {
            Toast.makeText(requireContext(), "無法找到對應卦象二進位：" + origBinary, Toast.LENGTH_SHORT).show();
            return;
        }

        // 3. Ganzhi Calendar Snapshot
        RecordCalendar calendar = GanzhiCalendarEngine.calculateCalendar(new Date());

        // 4. Calculate Liu Yao lines
        List<RecordLine> origLines = LiuYaoPaipanEngine.generateRecordLines(origHex, coinResults, calendar, "original");
        List<RecordLine> chgLines = chgHex != null ? LiuYaoPaipanEngine.generateRecordLines(chgHex, coinResults, calendar, "changed") : null;

        // 5. Build DivinationRecord
        DivinationRecord record = new DivinationRecord();
        record.setQuestion(question);
        record.setOriginalHexagramId(origHex.getId());
        if (chgHex != null) {
            record.setChangedHexagramId(chgHex.getId());
        }
        record.setNotes("");
        record.setOriginalHexagram(origHex);
        record.setChangedHexagram(chgHex);

        record.setCalendar(calendar);
        record.setOriginalLines(origLines);
        record.setChangedLines(chgLines);

        java.util.ArrayList<CoinResult> coinsList = new java.util.ArrayList<>();
        for (CoinResult cr : coinResults) {
            coinsList.add(cr);
        }
        record.setCoinResults(coinsList);

        // 6. Save into Local SQLite
        long recordId = repository.saveDivinationRecord(record);
        record.setId(recordId);

        Toast.makeText(requireContext(), "起卦完成並已成功儲存紀錄！", Toast.LENGTH_SHORT).show();

        // 7. Open Chart detail view
        if (getActivity() instanceof MainActivity) {
            ((MainActivity) getActivity()).showDivinationChart(record);
        }
    }

    private TextView getLineTextView(int linePos) {
        switch (linePos) {
            case 1: return tvLine1;
            case 2: return tvLine2;
            case 3: return tvLine3;
            case 4: return tvLine4;
            case 5: return tvLine5;
            case 6: return tvLine6;
            default: return tvLine1;
        }
    }

    private String getLineNameByPos(int pos) {
        switch (pos) {
            case 1: return "初爻";
            case 2: return "二爻";
            case 3: return "三爻";
            case 4: return "四爻";
            case 5: return "五爻";
            case 6: return "上爻";
            default: return "爻" + pos;
        }
    }
}
