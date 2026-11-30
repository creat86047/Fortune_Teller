package com.example.fortuneteller.engine;

import com.example.fortuneteller.model.CoinResult;
import com.example.fortuneteller.model.Hexagram;
import com.example.fortuneteller.model.RecordCalendar;
import com.example.fortuneteller.model.RecordLine;

import java.util.ArrayList;
import java.util.List;

public class LiuYaoPaipanEngine {

    // Trigram Najia definitions
    // Stems: 1=甲, 2=乙, 3=丙, 4=丁, 5=戊, 6=己, 7=庚, 8=辛, 9=壬, 10=癸
    // Branches: 1=子, 2=丑, 3=寅, 4=卯, 5=辰, 6=巳, 7=午, 8=未, 9=申, 10=酉, 11=戌, 12=亥
    // Elements: 1=木, 2=火, 3=土, 4=金, 5=水

    private static final int[][] TRIGRAM_LOWER_BRANCHES = {
        {1, 3, 5},   // 1 乾: 子水, 寅木, 辰土
        {6, 4, 2},   // 2 兌: 巳火, 卯木, 丑土
        {4, 2, 12},  // 3 離: 卯木, 丑土, 亥水
        {1, 3, 5},   // 4 震: 子水, 寅木, 辰土
        {2, 12, 10}, // 5 巽: 丑土, 亥水, 酉金
        {3, 5, 7},   // 6 坎: 寅木, 辰土, 午火
        {5, 7, 9},   // 7 艮: 辰土, 午火, 申金
        {8, 6, 4}    // 8 坤: 未土, 巳火, 卯木
    };

    private static final int[][] TRIGRAM_UPPER_BRANCHES = {
        {7, 9, 11},  // 1 乾: 午火, 申金, 戌土
        {12, 10, 8}, // 2 兌: 亥水, 酉金, 未土
        {10, 8, 6},  // 3 離: 酉金, 未土, 巳火
        {7, 9, 11},  // 4 震: 午火, 申金, 戌土
        {8, 6, 4},   // 5 巽: 未土, 巳火, 卯木
        {9, 11, 1},  // 6 坎: 申金, 戌土, 子水
        {11, 1, 3},  // 7 艮: 戌土, 子水, 寅木
        {2, 12, 10}  // 8 坤: 丑土, 亥水, 酉金
    };

    private static final int[] TRIGRAM_LOWER_STEMS = {1, 4, 6, 7, 8, 5, 3, 2}; // 乾甲 兌丁 離己 震庚 巽辛 坎戊 艮丙 坤乙
    private static final int[] TRIGRAM_UPPER_STEMS = {9, 4, 6, 7, 8, 5, 3, 10}; // 乾壬 兌丁 離己 震庚 巽辛 坎戊 艮丙 坤癸

    private static final String[] FIVE_ELEMENT_NAMES = {"木", "火", "土", "金", "水"};
    private static final String[] STEM_NAMES = {"甲", "乙", "丙", "丁", "戊", "己", "庚", "辛", "壬", "癸"};
    private static final String[] BRANCH_NAMES = {"子", "丑", "寅", "卯", "辰", "巳", "午", "未", "申", "酉", "戌", "亥"};
    private static final int[] BRANCH_ELEMENTS = {5, 3, 1, 1, 3, 2, 2, 3, 4, 4, 3, 5}; // 子水, 丑土, 寅木, 卯木, 辰土, 巳火, 午火, 未土, 申金, 酉金, 戌土, 亥水

    /**
     * Generate full Liu Yao lines for a Hexagram (original or changed).
     */
    public static List<RecordLine> generateRecordLines(Hexagram hexagram, CoinResult[] coinResults, RecordCalendar calendar, String chartType) {
        List<RecordLine> lines = new ArrayList<>();
        String binaryCode = hexagram.getBinaryCode(); // 6 bits bottom-up

        // 1. Calculate Shi / Ying line positions for the original hexagram
        int shiPos = calculateShiPosition(binaryCode);
        int yingPos = (shiPos + 3 - 1) % 6 + 1;

        int lowerTrigramId = hexagram.getLowerTrigramId();
        int upperTrigramId = hexagram.getUpperTrigramId();
        String palaceElement = hexagram.getPalaceElement();

        int dayStemId = calendar.getDayStemId() != null ? calendar.getDayStemId() : 1;
        int monthBranchId = calendar.getMonthBranchId() != null ? calendar.getMonthBranchId() : 1;
        int monthElement = BRANCH_ELEMENTS[monthBranchId - 1];

        // Process 6 lines from line 1 (初爻) to line 6 (上爻)
        for (int i = 0; i < 6; i++) {
            int linePos = i + 1;
            RecordLine line = new RecordLine();
            line.setLinePosition(linePos);
            line.setChartType(chartType);

            int bitVal = binaryCode.charAt(i) == '1' ? 1 : 0;
            line.setBitValue(bitVal);

            // Is moving
            boolean isMoving = coinResults != null && i < coinResults.length && coinResults[i].isMoving();
            line.setMoving(isMoving);

            // Shi / Ying
            line.setShi(linePos == shiPos);
            line.setYing(linePos == yingPos);

            // 2. Najia (Stem & Branch & Element)
            int stemId, branchId;
            if (linePos <= 3) {
                stemId = TRIGRAM_LOWER_STEMS[lowerTrigramId - 1];
                branchId = TRIGRAM_LOWER_BRANCHES[lowerTrigramId - 1][linePos - 1];
            } else {
                stemId = TRIGRAM_UPPER_STEMS[upperTrigramId - 1];
                branchId = TRIGRAM_UPPER_BRANCHES[upperTrigramId - 1][linePos - 4];
            }

            int lineElement = BRANCH_ELEMENTS[branchId - 1];

            line.setHeavenlyStemId(stemId);
            line.setEarthlyBranchId(branchId);
            line.setFiveElementId(lineElement);

            line.setHeavenlyStemName(STEM_NAMES[stemId - 1]);
            line.setEarthlyBranchName(BRANCH_NAMES[branchId - 1]);
            line.setFiveElementName(FIVE_ELEMENT_NAMES[lineElement - 1]);

            // 3. Six Relatives (六親)
            String sixRelative = calculateSixRelative(palaceElement, FIVE_ELEMENT_NAMES[lineElement - 1]);
            line.setSixRelative(sixRelative);

            // 4. Six Spirits (六神)
            int spiritId = calculateSixSpiritId(dayStemId, linePos);
            line.setSixSpiritId(spiritId);
            line.setSixSpiritName(getSixSpiritName(spiritId));

            // 5. Strength (旺相休囚死)
            String strength = calculateStrengthStatus(monthElement, lineElement);
            line.setStrengthStatus(strength);

            // 6. Twelve Growth (十二長生)
            String growth = calculateTwelveGrowth(lineElement, branchId);
            line.setTwelveGrowth(growth);

            lines.add(line);
        }

        return lines;
    }

    /**
     * Calculate Shi position (1~6) using 8-Palace transformation logic.
     */
    private static int calculateShiPosition(String binaryCode) {
        String lower = binaryCode.substring(0, 3);
        String upper = binaryCode.substring(3, 6);

        if (lower.equals(upper)) {
            return 6; // 本宮卦：世在六爻
        }

        boolean b1 = binaryCode.charAt(0) == binaryCode.charAt(3);
        boolean b2 = binaryCode.charAt(1) == binaryCode.charAt(4);
        boolean b3 = binaryCode.charAt(2) == binaryCode.charAt(5);

        int code = (b1 ? 4 : 0) + (b2 ? 2 : 0) + (b3 ? 1 : 0);
        switch (code) {
            case 6: return 1; // 一世卦 (1,1,0)
            case 4: return 2; // 二世卦 (1,0,0)
            case 0: return 3; // 三世卦 (0,0,0)
            case 1: return 4; // 四世卦 (0,0,1)
            case 3: return 5; // 五世卦 (0,1,1)
            case 5: return 4; // 遊魂卦 (1,0,1)
            case 2: return 3; // 歸魂卦 (0,1,0)
            default: return 6;
        }
    }

    /**
     * Calculate Six Relative based on Palace Element vs Line Element.
     */
    public static String calculateSixRelative(String palaceElement, String lineElement) {
        if (palaceElement.equals(lineElement)) {
            return "兄弟";
        }
        if (isGenerates(lineElement, palaceElement)) {
            return "父母"; // 生我者
        }
        if (isGenerates(palaceElement, lineElement)) {
            return "子孫"; // 我生者
        }
        if (isControls(lineElement, palaceElement)) {
            return "官鬼"; // 剋我者
        }
        if (isControls(palaceElement, lineElement)) {
            return "妻財"; // 我剋者
        }
        return "兄弟";
    }

    private static boolean isGenerates(String e1, String e2) {
        return (e1.equals("木") && e2.equals("火")) ||
               (e1.equals("火") && e2.equals("土")) ||
               (e1.equals("土") && e2.equals("金")) ||
               (e1.equals("金") && e2.equals("水")) ||
               (e1.equals("水") && e2.equals("木"));
    }

    private static boolean isControls(String e1, String e2) {
        return (e1.equals("木") && e2.equals("土")) ||
               (e1.equals("土") && e2.equals("水")) ||
               (e1.equals("水") && e2.equals("火")) ||
               (e1.equals("火") && e2.equals("金")) ||
               (e1.equals("金") && e2.equals("木"));
    }

    /**
     * Calculate Six Spirit ID (1~6) based on Day Stem (1~10) and Line Position (1~6).
     */
    private static int calculateSixSpiritId(int dayStemId, int linePos) {
        int startSpirit;
        switch (dayStemId) {
            case 1: case 2: startSpirit = 1; break; // 甲乙起青龍(1)
            case 3: case 4: startSpirit = 2; break; // 丙丁起朱雀(2)
            case 5:         startSpirit = 3; break; // 戊起勾陳(3)
            case 6:         startSpirit = 4; break; // 己起螣蛇(4)
            case 7: case 8: startSpirit = 5; break; // 庚辛起白虎(5)
            case 9: case 10:startSpirit = 6; break; // 壬癸起玄武(6)
            default:        startSpirit = 1; break;
        }
        return (startSpirit - 1 + linePos - 1) % 6 + 1;
    }

    private static String getSixSpiritName(int spiritId) {
        String[] spirits = {"青龍", "朱雀", "勾陳", "螣蛇", "白虎", "玄武"};
        return spirits[(spiritId - 1) % 6];
    }

    /**
     * Calculate Strength Status (旺相休囚死) based on Month Element vs Line Element.
     */
    private static String calculateStrengthStatus(int monthElement, int lineElement) {
        String mStr = FIVE_ELEMENT_NAMES[monthElement - 1];
        String lStr = FIVE_ELEMENT_NAMES[lineElement - 1];

        if (mStr.equals(lStr)) return "旺";
        if (isGenerates(mStr, lStr)) return "相";
        if (isGenerates(lStr, mStr)) return "休";
        if (isControls(lStr, mStr)) return "囚";
        if (isControls(mStr, lStr)) return "死";
        return "旺";
    }

    /**
     * Calculate Twelve Growth Stage.
     */
    private static String calculateTwelveGrowth(int lineElement, int branchId) {
        String[] stages = {"長生", "沐浴", "冠帶", "臨官", "帝旺", "衰", "病", "死", "墓", "絕", "胎", "養"};
        int startBranch;
        switch (lineElement) {
            case 1: startBranch = 12; break; // 木長生在亥(12)
            case 2: startBranch = 3;  break; // 火長生在寅(3)
            case 3: startBranch = 3;  break; // 土長生在寅(3)
            case 4: startBranch = 6;  break; // 金長生在巳(6)
            case 5: startBranch = 9;  break; // 水長生在申(9)
            default: startBranch = 1; break;
        }
        int idx = (branchId - startBranch + 12) % 12;
        return stages[idx];
    }
}
