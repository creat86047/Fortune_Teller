package com.example.fortuneteller.db;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public final class FortuneDatabase extends SQLiteOpenHelper {
    public static final String DATABASE_NAME = "fortune_teller.db";
    public static final int DATABASE_VERSION = 2;

    private static FortuneDatabase instance;

    public static synchronized FortuneDatabase getInstance(Context context) {
        if (instance == null) {
            instance = new FortuneDatabase(context.getApplicationContext());
        }
        return instance;
    }

    public FortuneDatabase(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onConfigure(SQLiteDatabase db) {
        super.onConfigure(db);
        db.setForeignKeyConstraintsEnabled(true);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.beginTransaction();
        try {
            // 1. Create Tables
            createTables(db);

            // 2. Insert Base Static Data
            insertTrigrams(db);
            insertFiveElements(db);
            insertHeavenlyStems(db);
            insertEarthlyBranches(db);
            insertSixSpirits(db);
            insertSolarTerms(db);
            insertHexagrams(db);

            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
        }
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion < 2) {
            db.execSQL("DROP TABLE IF EXISTS record_calendar;");
            db.execSQL("DROP TABLE IF EXISTS record_lines;");
            db.execSQL("DROP TABLE IF EXISTS coin_results;");
            db.execSQL("DROP TABLE IF EXISTS divination_records;");
            db.execSQL("DROP TABLE IF EXISTS calendar_rules;");
            db.execSQL("DROP TABLE IF EXISTS strength_rules;");
            db.execSQL("DROP TABLE IF EXISTS twelve_growth_rules;");
            db.execSQL("DROP TABLE IF EXISTS palace_rules;");
            db.execSQL("DROP TABLE IF EXISTS six_spirit_rules;");
            db.execSQL("DROP TABLE IF EXISTS six_spirits;");
            db.execSQL("DROP TABLE IF EXISTS six_relative_rules;");
            db.execSQL("DROP TABLE IF EXISTS najia_rules;");
            db.execSQL("DROP TABLE IF EXISTS solar_terms;");
            db.execSQL("DROP TABLE IF EXISTS wuxing_relations;");
            db.execSQL("DROP TABLE IF EXISTS five_elements;");
            db.execSQL("DROP TABLE IF EXISTS earthly_branches;");
            db.execSQL("DROP TABLE IF EXISTS heavenly_stems;");
            db.execSQL("DROP TABLE IF EXISTS line_texts;");
            db.execSQL("DROP TABLE IF EXISTS hexagram_texts;");
            db.execSQL("DROP TABLE IF EXISTS hexagrams;");
            db.execSQL("DROP TABLE IF EXISTS trigrams;");
            onCreate(db);
        }
    }

    private void createTables(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE trigrams(id INTEGER PRIMARY KEY, name TEXT NOT NULL UNIQUE, binary_code TEXT NOT NULL UNIQUE CHECK(length(binary_code)=3 AND binary_code NOT GLOB '*[^01]*'), element TEXT NOT NULL, direction TEXT NOT NULL, natural_symbol TEXT NOT NULL, description TEXT NOT NULL);");
        db.execSQL("CREATE TABLE hexagrams(id INTEGER PRIMARY KEY, name TEXT NOT NULL UNIQUE, binary_code TEXT NOT NULL UNIQUE CHECK(length(binary_code)=6 AND binary_code NOT GLOB '*[^01]*'), upper_trigram_id INTEGER NOT NULL REFERENCES trigrams(id), lower_trigram_id INTEGER NOT NULL REFERENCES trigrams(id), palace_id INTEGER NOT NULL CHECK(palace_id BETWEEN 1 AND 8), palace_element TEXT NOT NULL CHECK(palace_element IN ('木','火','土','金','水')), sequence_number INTEGER NOT NULL UNIQUE CHECK(sequence_number BETWEEN 1 AND 64));");
        db.execSQL("CREATE TABLE hexagram_texts(id INTEGER PRIMARY KEY, hexagram_id INTEGER NOT NULL REFERENCES hexagrams(id) ON DELETE CASCADE, text_type TEXT NOT NULL CHECK(text_type IN ('gua_ci','tuan_zhuan','xiang_zhuan')), original_text TEXT NOT NULL, translation TEXT, source TEXT NOT NULL, edition TEXT, version TEXT NOT NULL, UNIQUE(hexagram_id,text_type,version));");
        db.execSQL("CREATE TABLE line_texts(id INTEGER PRIMARY KEY, hexagram_id INTEGER NOT NULL REFERENCES hexagrams(id) ON DELETE CASCADE, line_position INTEGER NOT NULL CHECK(line_position BETWEEN 1 AND 6), text_type TEXT NOT NULL CHECK(text_type IN ('yao_ci','xiao_xiang','yong_jiu','yong_liu')), original_text TEXT NOT NULL, translation TEXT, source TEXT NOT NULL, edition TEXT, UNIQUE(hexagram_id,line_position,text_type));");
        db.execSQL("CREATE TABLE heavenly_stems(id INTEGER PRIMARY KEY, name TEXT NOT NULL UNIQUE, element TEXT NOT NULL CHECK(element IN ('木','火','土','金','水')), polarity TEXT NOT NULL CHECK(polarity IN ('陽','陰')));");
        db.execSQL("CREATE TABLE earthly_branches(id INTEGER PRIMARY KEY, name TEXT NOT NULL UNIQUE, element TEXT NOT NULL CHECK(element IN ('木','火','土','金','水')), zodiac TEXT NOT NULL UNIQUE);");
        db.execSQL("CREATE TABLE five_elements(id INTEGER PRIMARY KEY, name TEXT NOT NULL UNIQUE, display_order INTEGER NOT NULL UNIQUE CHECK(display_order BETWEEN 1 AND 5));");
        db.execSQL("CREATE TABLE wuxing_relations(id INTEGER PRIMARY KEY, source_element_id INTEGER NOT NULL REFERENCES five_elements(id), target_element_id INTEGER NOT NULL REFERENCES five_elements(id), relation TEXT NOT NULL CHECK(relation IN ('same','generates','generated_by','controls','controlled_by')), UNIQUE(source_element_id,target_element_id));");
        db.execSQL("CREATE TABLE solar_terms(id INTEGER PRIMARY KEY, name TEXT NOT NULL UNIQUE, sequence_number INTEGER NOT NULL UNIQUE CHECK(sequence_number BETWEEN 1 AND 24), solar_longitude REAL NOT NULL UNIQUE CHECK(solar_longitude>=0 AND solar_longitude<360));");
        db.execSQL("CREATE TABLE najia_rules(id INTEGER PRIMARY KEY, trigram_id INTEGER NOT NULL REFERENCES trigrams(id), line_position INTEGER NOT NULL CHECK(line_position BETWEEN 1 AND 3), polarity TEXT NOT NULL CHECK(polarity IN ('陽','陰')), heavenly_stem_id INTEGER NOT NULL REFERENCES heavenly_stems(id), earthly_branch_id INTEGER NOT NULL REFERENCES earthly_branches(id), rule_version TEXT NOT NULL, UNIQUE(trigram_id,line_position,rule_version));");
        db.execSQL("CREATE TABLE six_relative_rules(id INTEGER PRIMARY KEY, palace_element_id INTEGER NOT NULL REFERENCES five_elements(id), line_element_id INTEGER NOT NULL REFERENCES five_elements(id), six_relative TEXT NOT NULL CHECK(six_relative IN ('父母','兄弟','子孫','妻財','官鬼')), rule_version TEXT NOT NULL, UNIQUE(palace_element_id,line_element_id,rule_version));");
        db.execSQL("CREATE TABLE six_spirits(id INTEGER PRIMARY KEY, name TEXT NOT NULL UNIQUE, display_order INTEGER NOT NULL UNIQUE CHECK(display_order BETWEEN 1 AND 6));");
        db.execSQL("CREATE TABLE six_spirit_rules(id INTEGER PRIMARY KEY, day_stem_id INTEGER NOT NULL REFERENCES heavenly_stems(id), line_position INTEGER NOT NULL CHECK(line_position BETWEEN 1 AND 6), six_spirit_id INTEGER NOT NULL REFERENCES six_spirits(id), rule_version TEXT NOT NULL, UNIQUE(day_stem_id,line_position,rule_version));");
        db.execSQL("CREATE TABLE palace_rules(id INTEGER PRIMARY KEY, hexagram_id INTEGER NOT NULL REFERENCES hexagrams(id), palace_id INTEGER NOT NULL CHECK(palace_id BETWEEN 1 AND 8), shi_position INTEGER NOT NULL CHECK(shi_position BETWEEN 1 AND 6), ying_position INTEGER NOT NULL CHECK(ying_position BETWEEN 1 AND 6), sequence_number INTEGER NOT NULL CHECK(sequence_number BETWEEN 1 AND 8), rule_version TEXT NOT NULL, UNIQUE(hexagram_id,rule_version));");
        db.execSQL("CREATE TABLE twelve_growth_rules(id INTEGER PRIMARY KEY, stem_or_element TEXT NOT NULL, earthly_branch_id INTEGER NOT NULL REFERENCES earthly_branches(id), growth_stage TEXT NOT NULL CHECK(growth_stage IN ('長生','沐浴','冠帶','臨官','帝旺','衰','病','死','墓','絕','胎','養')), rule_version TEXT NOT NULL, UNIQUE(stem_or_element,earthly_branch_id,rule_version));");
        db.execSQL("CREATE TABLE strength_rules(id INTEGER PRIMARY KEY, month_element_id INTEGER NOT NULL REFERENCES five_elements(id), line_element_id INTEGER NOT NULL REFERENCES five_elements(id), strength_status TEXT NOT NULL CHECK(strength_status IN ('旺','相','休','囚','死')), rule_version TEXT NOT NULL, UNIQUE(month_element_id,line_element_id,rule_version));");
        db.execSQL("CREATE TABLE calendar_rules(id INTEGER PRIMARY KEY, rule_key TEXT NOT NULL, rule_value TEXT NOT NULL, source TEXT NOT NULL, rule_version TEXT NOT NULL, UNIQUE(rule_key,rule_version));");

        // User Data Tables
        db.execSQL("CREATE TABLE divination_records(id INTEGER PRIMARY KEY AUTOINCREMENT, question TEXT NOT NULL, created_at TEXT NOT NULL DEFAULT (strftime('%Y-%m-%dT%H:%M:%fZ','now')), original_hexagram_id INTEGER NOT NULL REFERENCES hexagrams(id), changed_hexagram_id INTEGER REFERENCES hexagrams(id), notes TEXT, calculation_version TEXT NOT NULL);");
        db.execSQL("CREATE TABLE coin_results(id INTEGER PRIMARY KEY AUTOINCREMENT, record_id INTEGER NOT NULL REFERENCES divination_records(id) ON DELETE CASCADE, line_position INTEGER NOT NULL CHECK(line_position BETWEEN 1 AND 6), coin_1 INTEGER NOT NULL CHECK(coin_1 IN (0,1)), coin_2 INTEGER NOT NULL CHECK(coin_2 IN (0,1)), coin_3 INTEGER NOT NULL CHECK(coin_3 IN (0,1)), binary_result TEXT NOT NULL CHECK(length(binary_result)=3 AND binary_result NOT GLOB '*[^01]*'), total_value INTEGER NOT NULL CHECK(total_value IN (6,7,8,9)), UNIQUE(record_id,line_position), CHECK(binary_result=printf('%d%d%d',coin_1,coin_2,coin_3)), CHECK(total_value=6+coin_1+coin_2+coin_3));");
        db.execSQL("CREATE TABLE record_lines(id INTEGER PRIMARY KEY AUTOINCREMENT, record_id INTEGER NOT NULL REFERENCES divination_records(id) ON DELETE CASCADE, line_position INTEGER NOT NULL CHECK(line_position BETWEEN 1 AND 6), chart_type TEXT NOT NULL CHECK(chart_type IN ('original','changed')), heavenly_stem_id INTEGER REFERENCES heavenly_stems(id), earthly_branch_id INTEGER REFERENCES earthly_branches(id), five_element_id INTEGER REFERENCES five_elements(id), six_relative TEXT CHECK(six_relative IN ('父母','兄弟','子孫','妻財','官鬼')), six_spirit_id INTEGER REFERENCES six_spirits(id), twelve_growth TEXT CHECK(twelve_growth IN ('長生','沐浴','冠帶','臨官','帝旺','衰','病','死','墓','絕','胎','養')), strength_status TEXT CHECK(strength_status IN ('旺','相','休','囚','死')), is_moving INTEGER NOT NULL DEFAULT 0 CHECK(is_moving IN (0,1)), is_shi INTEGER NOT NULL DEFAULT 0 CHECK(is_shi IN (0,1)), is_ying INTEGER NOT NULL DEFAULT 0 CHECK(is_ying IN (0,1)), is_hidden INTEGER NOT NULL DEFAULT 0 CHECK(is_hidden IN (0,1)), UNIQUE(record_id,chart_type,line_position));");
        db.execSQL("CREATE TABLE record_calendar(id INTEGER PRIMARY KEY AUTOINCREMENT, record_id INTEGER NOT NULL UNIQUE REFERENCES divination_records(id) ON DELETE CASCADE, local_datetime TEXT NOT NULL, timezone_id TEXT NOT NULL, year_stem_id INTEGER REFERENCES heavenly_stems(id), year_branch_id INTEGER REFERENCES earthly_branches(id), month_stem_id INTEGER REFERENCES heavenly_stems(id), month_branch_id INTEGER REFERENCES earthly_branches(id), day_stem_id INTEGER REFERENCES heavenly_stems(id), day_branch_id INTEGER REFERENCES earthly_branches(id), hour_stem_id INTEGER REFERENCES heavenly_stems(id), hour_branch_id INTEGER REFERENCES earthly_branches(id), solar_term_id INTEGER REFERENCES solar_terms(id), solar_longitude REAL CHECK(solar_longitude>=0 AND solar_longitude<360), calendar_rule_version TEXT NOT NULL);");

        // Indexes
        db.execSQL("CREATE INDEX idx_records_created_at ON divination_records(created_at DESC);");
        db.execSQL("CREATE INDEX idx_records_hexagram ON divination_records(original_hexagram_id);");
        db.execSQL("CREATE INDEX idx_coin_results_record ON coin_results(record_id);");
        db.execSQL("CREATE INDEX idx_record_lines_record ON record_lines(record_id,chart_type);");
    }

    private void insertTrigrams(SQLiteDatabase db) {
        String[][] trigrams = {
            {"1", "乾", "111", "金", "西北", "天", "健"},
            {"2", "兌", "110", "金", "西", "澤", "悅"},
            {"3", "離", "101", "火", "南", "火", "明"},
            {"4", "震", "100", "木", "東", "雷", "動"},
            {"5", "巽", "011", "木", "東南", "風", "入"},
            {"6", "坎", "010", "水", "北", "水", "陷"},
            {"7", "艮", "001", "土", "東北", "山", "止"},
            {"8", "坤", "000", "土", "西南", "地", "順"}
        };
        for (String[] t : trigrams) {
            db.execSQL("INSERT INTO trigrams VALUES(?,?,?,?,?,?,?);", (Object[]) t);
        }
    }

    private void insertFiveElements(SQLiteDatabase db) {
        String[][] elements = {
            {"1", "木", "1"}, {"2", "火", "2"}, {"3", "土", "3"}, {"4", "金", "4"}, {"5", "水", "5"}
        };
        for (String[] e : elements) {
            db.execSQL("INSERT INTO five_elements VALUES(?,?,?);", (Object[]) e);
        }
    }

    private void insertHeavenlyStems(SQLiteDatabase db) {
        String[][] stems = {
            {"1", "甲", "木", "陽"}, {"2", "乙", "木", "陰"},
            {"3", "丙", "火", "陽"}, {"4", "丁", "火", "陰"},
            {"5", "戊", "土", "陽"}, {"6", "己", "土", "陰"},
            {"7", "庚", "金", "陽"}, {"8", "辛", "金", "陰"},
            {"9", "壬", "水", "陽"}, {"10", "癸", "水", "陰"}
        };
        for (String[] s : stems) {
            db.execSQL("INSERT INTO heavenly_stems VALUES(?,?,?,?);", (Object[]) s);
        }
    }

    private void insertEarthlyBranches(SQLiteDatabase db) {
        String[][] branches = {
            {"1", "子", "水", "鼠"}, {"2", "丑", "土", "牛"},
            {"3", "寅", "木", "虎"}, {"4", "卯", "木", "兔"},
            {"5", "辰", "土", "龍"}, {"6", "巳", "火", "蛇"},
            {"7", "午", "火", "馬"}, {"8", "未", "土", "羊"},
            {"9", "申", "金", "猴"}, {"10", "酉", "金", "雞"},
            {"11", "戌", "土", "狗"}, {"12", "亥", "水", "豬"}
        };
        for (String[] b : branches) {
            db.execSQL("INSERT INTO earthly_branches VALUES(?,?,?,?);", (Object[]) b);
        }
    }

    private void insertSixSpirits(SQLiteDatabase db) {
        String[][] spirits = {
            {"1", "青龍", "1"}, {"2", "朱雀", "2"}, {"3", "勾陳", "3"},
            {"4", "螣蛇", "4"}, {"5", "白虎", "5"}, {"6", "玄武", "6"}
        };
        for (String[] s : spirits) {
            db.execSQL("INSERT INTO six_spirits VALUES(?,?,?);", (Object[]) s);
        }
    }

    private void insertSolarTerms(SQLiteDatabase db) {
        String[] terms = {
            "立春","雨水","驚蟄","春分","清明","穀雨",
            "立夏","小滿","芒種","夏至","小暑","大暑",
            "立秋","處暑","白露","秋分","寒露","霜降",
            "立冬","小雪","大雪","冬至","小寒","大寒"
        };
        for (int i = 0; i < 24; i++) {
            double longitude = (315 + i * 15) % 360;
            db.execSQL("INSERT INTO solar_terms VALUES(?,?,?,?);", new Object[]{i + 1, terms[i], i + 1, longitude});
        }
    }

    private void insertHexagrams(SQLiteDatabase db) {
        // Trigram binary codes (1=乾:111, 2=兌:110, 3=離:101, 4=震:100, 5=巽:011, 6=坎:010, 7=艮:001, 8=坤:000)
        String[] trigramCodes = {"", "111", "110", "101", "100", "011", "010", "001", "000"};

        // 64 Hexagrams definitions: {Sequence, Name, UpperTrigramId, LowerTrigramId, PalaceId, PalaceElement}
        // Elements: 1=金, 2=木, 3=水, 4=火, 5=土 -> "金", "木", "水", "火", "土"
        Object[][] hexData = {
            {1, "乾為天", 1, 1, 1, "金"}, {2, "坤為地", 8, 8, 8, "土"},
            {3, "水雷屯", 6, 4, 6, "水"}, {4, "山水蒙", 7, 6, 3, "火"},
            {5, "水天需", 6, 1, 8, "土"}, {6, "天水訟", 1, 6, 3, "火"},
            {7, "地水師", 8, 6, 6, "水"}, {8, "水地比", 6, 8, 8, "土"},
            {9, "風天小畜", 5, 1, 5, "木"}, {10, "天澤履", 1, 2, 7, "土"},
            {11, "地天泰", 8, 1, 8, "土"}, {12, "天地否", 1, 8, 1, "金"},
            {13, "天火同人", 1, 3, 3, "火"}, {14, "火天大有", 3, 1, 1, "金"},
            {15, "地山謙", 8, 7, 2, "金"}, {16, "雷地豫", 4, 8, 4, "木"},
            {17, "澤雷隨", 2, 4, 4, "木"}, {18, "山風蠱", 7, 5, 5, "木"},
            {19, "地澤臨", 8, 2, 8, "土"}, {20, "風地觀", 5, 8, 1, "金"},
            {21, "火雷噬嗑", 3, 4, 5, "木"}, {22, "山火賁", 7, 3, 7, "土"},
            {23, "山地剝", 7, 8, 1, "金"}, {24, "地雷復", 8, 4, 8, "土"},
            {25, "天雷無妄", 1, 4, 5, "木"}, {26, "山天大畜", 7, 1, 7, "土"},
            {27, "山雷頤", 7, 4, 5, "木"}, {28, "澤風大過", 2, 5, 4, "木"},
            {29, "坎為水", 6, 6, 6, "水"}, {30, "離為火", 3, 3, 3, "火"},
            {31, "澤山咸", 2, 7, 2, "金"}, {32, "雷風恆", 4, 5, 4, "木"},
            {33, "天山遯", 1, 7, 1, "金"}, {34, "雷天大壯", 4, 1, 8, "土"},
            {35, "火地晉", 3, 8, 1, "金"}, {36, "地火明夷", 8, 3, 6, "水"},
            {37, "風火家人", 5, 3, 5, "木"}, {38, "火澤睽", 3, 2, 7, "土"},
            {39, "水山蹇", 6, 7, 2, "金"}, {40, "雷水解", 4, 6, 4, "木"},
            {41, "山澤損", 7, 2, 7, "土"}, {42, "風雷益", 5, 4, 5, "木"},
            {43, "澤天嬖", 2, 1, 8, "土"}, {44, "天風姤", 1, 5, 1, "金"},
            {45, "澤地萃", 2, 8, 2, "金"}, {46, "地風升", 8, 5, 4, "木"},
            {47, "澤水困", 2, 6, 2, "金"}, {48, "水風井", 6, 5, 4, "木"},
            {49, "澤火革", 2, 3, 6, "水"}, {50, "火風鼎", 3, 5, 3, "火"},
            {51, "震為雷", 4, 4, 4, "木"}, {52, "艮為山", 7, 7, 7, "土"},
            {53, "風山漸", 5, 7, 7, "土"}, {54, "雷澤歸妹", 4, 2, 2, "金"},
            {55, "雷火豐", 4, 3, 6, "水"}, {56, "火山旅", 3, 7, 3, "火"},
            {57, "巽為風", 5, 5, 5, "木"}, {58, "兌為澤", 2, 2, 2, "金"},
            {59, "風水渙", 5, 6, 3, "火"}, {60, "水澤節", 6, 2, 6, "水"},
            {61, "風澤中孚", 5, 2, 7, "土"}, {62, "雷山小過", 4, 7, 2, "金"},
            {63, "水火既濟", 6, 3, 6, "水"}, {64, "火水未濟", 3, 6, 3, "火"}
        };

        for (Object[] h : hexData) {
            int seq = (int) h[0];
            String name = (String) h[1];
            int upId = (int) h[2];
            int loId = (int) h[3];
            int palaceId = (int) h[4];
            String palaceElement = (String) h[5];

            // binary_code = lowerTrigramCode + upperTrigramCode (6 bits bottom-up)
            String binaryCode = trigramCodes[loId] + trigramCodes[upId];

            db.execSQL("INSERT INTO hexagrams VALUES(?,?,?,?,?,?,?,?);",
                new Object[]{seq, name, binaryCode, upId, loId, palaceId, palaceElement, seq});
        }
    }
}
