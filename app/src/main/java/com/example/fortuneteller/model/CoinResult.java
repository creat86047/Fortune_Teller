package com.example.fortuneteller.model;

public class CoinResult {
    private long id;
    private long recordId;
    private int linePosition; // 1 ~ 6
    private int coin1; // 0 or 1
    private int coin2; // 0 or 1
    private int coin3; // 0 or 1
    private String binaryResult; // e.g. "101"
    private int totalValue; // 6, 7, 8, 9

    public CoinResult() {}

    public CoinResult(int linePosition, int coin1, int coin2, int coin3) {
        this.linePosition = linePosition;
        this.coin1 = coin1;
        this.coin2 = coin2;
        this.coin3 = coin3;
        this.binaryResult = "" + coin1 + coin2 + coin3;
        this.totalValue = 6 + coin1 + coin2 + coin3;
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public long getRecordId() { return recordId; }
    public void setRecordId(long recordId) { this.recordId = recordId; }

    public int getLinePosition() { return linePosition; }
    public void setLinePosition(int linePosition) { this.linePosition = linePosition; }

    public int getCoin1() { return coin1; }
    public void setCoin1(int coin1) { this.coin1 = coin1; }

    public int getCoin2() { return coin2; }
    public void setCoin2(int coin2) { this.coin2 = coin2; }

    public int getCoin3() { return coin3; }
    public void setCoin3(int coin3) { this.coin3 = coin3; }

    public String getBinaryResult() { return binaryResult; }
    public void setBinaryResult(String binaryResult) { this.binaryResult = binaryResult; }

    public int getTotalValue() { return totalValue; }
    public void setTotalValue(int totalValue) { this.totalValue = totalValue; }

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

    public String getLineTypeDesc() {
        switch (totalValue) {
            case 6: return "老陰 (── ── ✕ 變陽)";
            case 7: return "少陽 (──────)";
            case 8: return "少陰 (── ──)";
            case 9: return "老陽 (────── ◯ 變陰)";
            default: return "";
        }
    }

    public boolean isMoving() {
        return totalValue == 6 || totalValue == 9;
    }
}
