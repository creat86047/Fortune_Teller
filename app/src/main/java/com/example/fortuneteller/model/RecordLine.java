package com.example.fortuneteller.model;

public class RecordLine {
    private long id;
    private long recordId;
    private int linePosition; // 1 ~ 6
    private String chartType; // "original" or "changed"
    private Integer heavenlyStemId;
    private Integer earthlyBranchId;
    private Integer fiveElementId;
    private String sixRelative; // 父母, 兄弟, 子孫, 妻財, 官鬼
    private Integer sixSpiritId; // 青龍, 朱雀, 勾陳, 螣蛇, 白虎, 玄武
    private String twelveGrowth; // 長生...
    private String strengthStatus; // 旺, 相, 休, 囚, 死
    private boolean isMoving;
    private boolean isShi;
    private boolean isYing;
    private boolean isHidden;

    // Display helpers
    private String heavenlyStemName;
    private String earthlyBranchName;
    private String fiveElementName;
    private String sixSpiritName;
    private int bitValue; // 0 (陰) or 1 (陽)

    public RecordLine() {}

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public long getRecordId() { return recordId; }
    public void setRecordId(long recordId) { this.recordId = recordId; }

    public int getLinePosition() { return linePosition; }
    public void setLinePosition(int linePosition) { this.linePosition = linePosition; }

    public String getChartType() { return chartType; }
    public void setChartType(String chartType) { this.chartType = chartType; }

    public Integer getHeavenlyStemId() { return heavenlyStemId; }
    public void setHeavenlyStemId(Integer heavenlyStemId) { this.heavenlyStemId = heavenlyStemId; }

    public Integer getEarthlyBranchId() { return earthlyBranchId; }
    public void setEarthlyBranchId(Integer earthlyBranchId) { this.earthlyBranchId = earthlyBranchId; }

    public Integer getFiveElementId() { return fiveElementId; }
    public void setFiveElementId(Integer fiveElementId) { this.fiveElementId = fiveElementId; }

    public String getSixRelative() { return sixRelative; }
    public void setSixRelative(String sixRelative) { this.sixRelative = sixRelative; }

    public Integer getSixSpiritId() { return sixSpiritId; }
    public void setSixSpiritId(Integer sixSpiritId) { this.sixSpiritId = sixSpiritId; }

    public String getTwelveGrowth() { return twelveGrowth; }
    public void setTwelveGrowth(String twelveGrowth) { this.twelveGrowth = twelveGrowth; }

    public String getStrengthStatus() { return strengthStatus; }
    public void setStrengthStatus(String strengthStatus) { this.strengthStatus = strengthStatus; }

    public boolean isMoving() { return isMoving; }
    public void setMoving(boolean moving) { isMoving = moving; }

    public boolean isShi() { return isShi; }
    public void setShi(boolean shi) { isShi = shi; }

    public boolean isYing() { return isYing; }
    public void setYing(boolean ying) { isYing = ying; }

    public boolean isHidden() { return isHidden; }
    public void setHidden(boolean hidden) { isHidden = hidden; }

    public String getHeavenlyStemName() { return heavenlyStemName; }
    public void setHeavenlyStemName(String heavenlyStemName) { this.heavenlyStemName = heavenlyStemName; }

    public String getEarthlyBranchName() { return earthlyBranchName; }
    public void setEarthlyBranchName(String earthlyBranchName) { this.earthlyBranchName = earthlyBranchName; }

    public String getFiveElementName() { return fiveElementName; }
    public void setFiveElementName(String fiveElementName) { this.fiveElementName = fiveElementName; }

    public String getSixSpiritName() { return sixSpiritName; }
    public void setSixSpiritName(String sixSpiritName) { this.sixSpiritName = sixSpiritName; }

    public int getBitValue() { return bitValue; }
    public void setBitValue(int bitValue) { this.bitValue = bitValue; }

    public String getLineName() {
        switch (linePosition) {
            case 1: return "初爻";
            case 2: return "二爻";
            case 3: return "三爻";
            case 4: return "四爻";
            case 5: return "五爻";
            case 6: return "上爻";
            default: return "爻" + linePosition;
        }
    }

    public String getYinYangSymbol() {
        if (bitValue == 1) {
            return isMoving ? "────── ◯" : "──────";
        } else {
            return isMoving ? "── ── ✕" : "── ──";
        }
    }
}
