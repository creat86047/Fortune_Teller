package com.example.fortuneteller.db;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.example.fortuneteller.model.CoinResult;
import com.example.fortuneteller.model.DivinationRecord;
import com.example.fortuneteller.model.Hexagram;
import com.example.fortuneteller.model.HexagramText;
import com.example.fortuneteller.model.LineText;
import com.example.fortuneteller.model.RecordCalendar;
import com.example.fortuneteller.model.RecordLine;
import com.example.fortuneteller.model.Trigram;

import org.json.JSONArray;
import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class FortuneRepository {
    private final FortuneDatabase dbHelper;

    public FortuneRepository(Context context) {
        this.dbHelper = FortuneDatabase.getInstance(context);
    }

    // ----------------------------------------------------
    // Hexagram & Dictionary Operations
    // ----------------------------------------------------

    public Hexagram getHexagramByBinary(String binaryCode) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.rawQuery(
            "SELECT h.*, u.name as up_name, l.name as lo_name " +
            "FROM hexagrams h " +
            "JOIN trigrams u ON h.upper_trigram_id = u.id " +
            "JOIN trigrams l ON h.lower_trigram_id = l.id " +
            "WHERE h.binary_code = ?", new String[]{binaryCode});

        Hexagram hexagram = null;
        if (cursor.moveToFirst()) {
            hexagram = parseHexagramCursor(cursor);
        }
        cursor.close();
        return hexagram;
    }

    public Hexagram getHexagramById(int id) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.rawQuery(
            "SELECT h.*, u.name as up_name, l.name as lo_name " +
            "FROM hexagrams h " +
            "JOIN trigrams u ON h.upper_trigram_id = u.id " +
            "JOIN trigrams l ON h.lower_trigram_id = l.id " +
            "WHERE h.id = ?", new String[]{String.valueOf(id)});

        Hexagram hexagram = null;
        if (cursor.moveToFirst()) {
            hexagram = parseHexagramCursor(cursor);
        }
        cursor.close();
        return hexagram;
    }

    public List<Hexagram> getAllHexagrams() {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.rawQuery(
            "SELECT h.*, u.name as up_name, l.name as lo_name " +
            "FROM hexagrams h " +
            "JOIN trigrams u ON h.upper_trigram_id = u.id " +
            "JOIN trigrams l ON h.lower_trigram_id = l.id " +
            "ORDER BY h.sequence_number ASC", null);

        List<Hexagram> list = new ArrayList<>();
        while (cursor.moveToNext()) {
            list.add(parseHexagramCursor(cursor));
        }
        cursor.close();
        return list;
    }

    private Hexagram parseHexagramCursor(Cursor c) {
        Hexagram h = new Hexagram();
        h.setId(c.getInt(c.getColumnIndexOrThrow("id")));
        h.setName(c.getString(c.getColumnIndexOrThrow("name")));
        h.setBinaryCode(c.getString(c.getColumnIndexOrThrow("binary_code")));
        h.setUpperTrigramId(c.getInt(c.getColumnIndexOrThrow("upper_trigram_id")));
        h.setLowerTrigramId(c.getInt(c.getColumnIndexOrThrow("lower_trigram_id")));
        h.setPalaceId(c.getInt(c.getColumnIndexOrThrow("palace_id")));
        h.setPalaceElement(c.getString(c.getColumnIndexOrThrow("palace_element")));
        h.setSequenceNumber(c.getInt(c.getColumnIndexOrThrow("sequence_number")));
        h.setUpperTrigramName(c.getString(c.getColumnIndexOrThrow("up_name")));
        h.setLowerTrigramName(c.getString(c.getColumnIndexOrThrow("lo_name")));
        return h;
    }

    // ----------------------------------------------------
    // User Divination Record Operations
    // ----------------------------------------------------

    public long saveDivinationRecord(DivinationRecord record) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        db.beginTransaction();
        long recordId = -1;
        try {
            ContentValues cv = new ContentValues();
            cv.put("question", record.getQuestion());
            if (record.getCreatedAt() != null) {
                cv.put("created_at", record.getCreatedAt());
            } else {
                SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.US);
                cv.put("created_at", sdf.format(new Date()));
            }
            cv.put("original_hexagram_id", record.getOriginalHexagramId());
            if (record.getChangedHexagramId() != null) {
                cv.put("changed_hexagram_id", record.getChangedHexagramId());
            }
            cv.put("notes", record.getNotes());
            cv.put("calculation_version", record.getCalculationVersion());

            recordId = db.insert("divination_records", null, cv);
            record.setId(recordId);

            // 1. Insert Coin Results
            if (record.getCoinResults() != null) {
                for (CoinResult coin : record.getCoinResults()) {
                    ContentValues coinCv = new ContentValues();
                    coinCv.put("record_id", recordId);
                    coinCv.put("line_position", coin.getLinePosition());
                    coinCv.put("coin_1", coin.getCoin1());
                    coinCv.put("coin_2", coin.getCoin2());
                    coinCv.put("coin_3", coin.getCoin3());
                    coinCv.put("binary_result", coin.getBinaryResult());
                    coinCv.put("total_value", coin.getTotalValue());
                    db.insert("coin_results", null, coinCv);
                }
            }

            // 2. Insert Record Lines (Original & Changed)
            if (record.getOriginalLines() != null) {
                insertRecordLines(db, recordId, "original", record.getOriginalLines());
            }
            if (record.getChangedLines() != null) {
                insertRecordLines(db, recordId, "changed", record.getChangedLines());
            }

            // 3. Insert Record Calendar Snapshot
            if (record.getCalendar() != null) {
                RecordCalendar cal = record.getCalendar();
                ContentValues calCv = new ContentValues();
                calCv.put("record_id", recordId);
                calCv.put("local_datetime", cal.getLocalDatetime() != null ? cal.getLocalDatetime() : new Date().toString());
                calCv.put("timezone_id", cal.getTimezoneId() != null ? cal.getTimezoneId() : "Asia/Taipei");
                if (cal.getYearStemId() != null) calCv.put("year_stem_id", cal.getYearStemId());
                if (cal.getYearBranchId() != null) calCv.put("year_branch_id", cal.getYearBranchId());
                if (cal.getMonthStemId() != null) calCv.put("month_stem_id", cal.getMonthStemId());
                if (cal.getMonthBranchId() != null) calCv.put("month_branch_id", cal.getMonthBranchId());
                if (cal.getDayStemId() != null) calCv.put("day_stem_id", cal.getDayStemId());
                if (cal.getDayBranchId() != null) calCv.put("day_branch_id", cal.getDayBranchId());
                if (cal.getHourStemId() != null) calCv.put("hour_stem_id", cal.getHourStemId());
                if (cal.getHourBranchId() != null) calCv.put("hour_branch_id", cal.getHourBranchId());
                if (cal.getSolarTermId() != null) calCv.put("solar_term_id", cal.getSolarTermId());
                if (cal.getSolarLongitude() != null) calCv.put("solar_longitude", cal.getSolarLongitude());
                calCv.put("calendar_rule_version", cal.getCalendarRuleVersion());

                db.insert("record_calendar", null, calCv);
            }

            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
        }
        return recordId;
    }

    private void insertRecordLines(SQLiteDatabase db, long recordId, String chartType, List<RecordLine> lines) {
        for (RecordLine line : lines) {
            ContentValues lineCv = new ContentValues();
            lineCv.put("record_id", recordId);
            lineCv.put("line_position", line.getLinePosition());
            lineCv.put("chart_type", chartType);
            if (line.getHeavenlyStemId() != null) lineCv.put("heavenly_stem_id", line.getHeavenlyStemId());
            if (line.getEarthlyBranchId() != null) lineCv.put("earthly_branch_id", line.getEarthlyBranchId());
            if (line.getFiveElementId() != null) lineCv.put("five_element_id", line.getFiveElementId());
            lineCv.put("six_relative", line.getSixRelative());
            if (line.getSixSpiritId() != null) lineCv.put("six_spirit_id", line.getSixSpiritId());
            lineCv.put("twelve_growth", line.getTwelveGrowth());
            lineCv.put("strength_status", line.getStrengthStatus());
            lineCv.put("is_moving", line.isMoving() ? 1 : 0);
            lineCv.put("is_shi", line.isShi() ? 1 : 0);
            lineCv.put("is_ying", line.isYing() ? 1 : 0);
            lineCv.put("is_hidden", line.isHidden() ? 1 : 0);
            db.insert("record_lines", null, lineCv);
        }
    }

    public List<DivinationRecord> getAllDivinationRecords() {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM divination_records ORDER BY created_at DESC", null);
        List<DivinationRecord> records = new ArrayList<>();
        while (cursor.moveToNext()) {
            records.add(loadRecordDetails(db, cursor));
        }
        cursor.close();
        return records;
    }

    public DivinationRecord getDivinationRecordById(long recordId) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM divination_records WHERE id = ?", new String[]{String.valueOf(recordId)});
        DivinationRecord record = null;
        if (cursor.moveToFirst()) {
            record = loadRecordDetails(db, cursor);
        }
        cursor.close();
        return record;
    }

    private DivinationRecord loadRecordDetails(SQLiteDatabase db, Cursor cursor) {
        DivinationRecord r = new DivinationRecord();
        long id = cursor.getLong(cursor.getColumnIndexOrThrow("id"));
        r.setId(id);
        r.setQuestion(cursor.getString(cursor.getColumnIndexOrThrow("question")));
        r.setCreatedAt(cursor.getString(cursor.getColumnIndexOrThrow("created_at")));
        r.setOriginalHexagramId(cursor.getInt(cursor.getColumnIndexOrThrow("original_hexagram_id")));
        if (!cursor.isNull(cursor.getColumnIndexOrThrow("changed_hexagram_id"))) {
            r.setChangedHexagramId(cursor.getInt(cursor.getColumnIndexOrThrow("changed_hexagram_id")));
        }
        r.setNotes(cursor.getString(cursor.getColumnIndexOrThrow("notes")));
        r.setCalculationVersion(cursor.getString(cursor.getColumnIndexOrThrow("calculation_version")));

        r.setOriginalHexagram(getHexagramById(r.getOriginalHexagramId()));
        if (r.getChangedHexagramId() != null) {
            r.setChangedHexagram(getHexagramById(r.getChangedHexagramId()));
        }

        // Load Coin Results
        Cursor coinCursor = db.rawQuery("SELECT * FROM coin_results WHERE record_id = ? ORDER BY line_position ASC", new String[]{String.valueOf(id)});
        List<CoinResult> coins = new ArrayList<>();
        while (coinCursor.moveToNext()) {
            CoinResult c = new CoinResult();
            c.setId(coinCursor.getLong(coinCursor.getColumnIndexOrThrow("id")));
            c.setRecordId(id);
            c.setLinePosition(coinCursor.getInt(coinCursor.getColumnIndexOrThrow("line_position")));
            c.setCoin1(coinCursor.getInt(coinCursor.getColumnIndexOrThrow("coin_1")));
            c.setCoin2(coinCursor.getInt(coinCursor.getColumnIndexOrThrow("coin_2")));
            c.setCoin3(coinCursor.getInt(coinCursor.getColumnIndexOrThrow("coin_3")));
            c.setBinaryResult(coinCursor.getString(coinCursor.getColumnIndexOrThrow("binary_result")));
            c.setTotalValue(coinCursor.getInt(coinCursor.getColumnIndexOrThrow("total_value")));
            coins.add(c);
        }
        coinCursor.close();
        r.setCoinResults(coins);

        // Load Lines
        r.setOriginalLines(loadRecordLines(db, id, "original"));
        if (r.getChangedHexagramId() != null) {
            r.setChangedLines(loadRecordLines(db, id, "changed"));
        }

        // Load Calendar
        Cursor calCursor = db.rawQuery("SELECT * FROM record_calendar WHERE record_id = ?", new String[]{String.valueOf(id)});
        if (calCursor.moveToFirst()) {
            RecordCalendar cal = new RecordCalendar();
            cal.setId(calCursor.getLong(calCursor.getColumnIndexOrThrow("id")));
            cal.setRecordId(id);
            cal.setLocalDatetime(calCursor.getString(calCursor.getColumnIndexOrThrow("local_datetime")));
            cal.setTimezoneId(calCursor.getString(calCursor.getColumnIndexOrThrow("timezone_id")));
            r.setCalendar(cal);
        }
        calCursor.close();

        return r;
    }

    private List<RecordLine> loadRecordLines(SQLiteDatabase db, long recordId, String chartType) {
        Cursor cursor = db.rawQuery(
            "SELECT rl.*, hs.name as stem_name, eb.name as branch_name, fe.name as element_name, ss.name as spirit_name " +
            "FROM record_lines rl " +
            "LEFT JOIN heavenly_stems hs ON rl.heavenly_stem_id = hs.id " +
            "LEFT JOIN earthly_branches eb ON rl.earthly_branch_id = eb.id " +
            "LEFT JOIN five_elements fe ON rl.five_element_id = fe.id " +
            "LEFT JOIN six_spirits ss ON rl.six_spirit_id = ss.id " +
            "WHERE rl.record_id = ? AND rl.chart_type = ? " +
            "ORDER BY rl.line_position ASC", new String[]{String.valueOf(recordId), chartType});

        List<RecordLine> lines = new ArrayList<>();
        while (cursor.moveToNext()) {
            RecordLine line = new RecordLine();
            line.setId(cursor.getLong(cursor.getColumnIndexOrThrow("id")));
            line.setRecordId(recordId);
            line.setLinePosition(cursor.getInt(cursor.getColumnIndexOrThrow("line_position")));
            line.setChartType(chartType);
            line.setSixRelative(cursor.getString(cursor.getColumnIndexOrThrow("six_relative")));
            line.setTwelveGrowth(cursor.getString(cursor.getColumnIndexOrThrow("twelve_growth")));
            line.setStrengthStatus(cursor.getString(cursor.getColumnIndexOrThrow("strength_status")));
            line.setMoving(cursor.getInt(cursor.getColumnIndexOrThrow("is_moving")) == 1);
            line.setShi(cursor.getInt(cursor.getColumnIndexOrThrow("is_shi")) == 1);
            line.setYing(cursor.getInt(cursor.getColumnIndexOrThrow("is_ying")) == 1);
            line.setHidden(cursor.getInt(cursor.getColumnIndexOrThrow("is_hidden")) == 1);

            line.setHeavenlyStemName(cursor.getString(cursor.getColumnIndexOrThrow("stem_name")));
            line.setEarthlyBranchName(cursor.getString(cursor.getColumnIndexOrThrow("branch_name")));
            line.setFiveElementName(cursor.getString(cursor.getColumnIndexOrThrow("element_name")));
            line.setSixSpiritName(cursor.getString(cursor.getColumnIndexOrThrow("spirit_name")));
            lines.add(line);
        }
        cursor.close();
        return lines;
    }

    public boolean updateDivinationNotes(long recordId, String question, String notes) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues cv = new ContentValues();
        if (question != null) cv.put("question", question);
        if (notes != null) cv.put("notes", notes);
        return db.update("divination_records", cv, "id = ?", new String[]{String.valueOf(recordId)}) > 0;
    }

    public boolean deleteDivinationRecord(long recordId) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        return db.delete("divination_records", "id = ?", new String[]{String.valueOf(recordId)}) > 0;
    }

    // ----------------------------------------------------
    // Export & Import Backup Operations (Local-First JSON)
    // ----------------------------------------------------

    public String exportBackupJson() throws Exception {
        List<DivinationRecord> records = getAllDivinationRecords();
        JSONArray jsonArray = new JSONArray();
        for (DivinationRecord r : records) {
            JSONObject obj = new JSONObject();
            obj.put("id", r.getId());
            obj.put("question", r.getQuestion());
            obj.put("created_at", r.getCreatedAt());
            obj.put("original_hexagram_id", r.getOriginalHexagramId());
            if (r.getChangedHexagramId() != null) {
                obj.put("changed_hexagram_id", r.getChangedHexagramId());
            }
            obj.put("notes", r.getNotes());
            jsonArray.put(obj);
        }
        JSONObject backup = new JSONObject();
        backup.put("version", "1.0");
        backup.put("app", "FortuneTeller");
        backup.put("records", jsonArray);
        return backup.toString(2);
    }
}
