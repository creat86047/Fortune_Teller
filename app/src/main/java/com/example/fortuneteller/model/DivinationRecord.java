package com.example.fortuneteller.model;

import java.util.List;

public class DivinationRecord {
    private long id;
    private String question;
    private String createdAt;
    private int originalHexagramId;
    private Integer changedHexagramId;
    private String notes;
    private String calculationVersion;

    // Joined object models
    private Hexagram originalHexagram;
    private Hexagram changedHexagram;
    private List<CoinResult> coinResults;
    private List<RecordLine> originalLines;
    private List<RecordLine> changedLines;
    private RecordCalendar calendar;

    public DivinationRecord() {
        this.calculationVersion = "1.0";
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public String getQuestion() { return question; }
    public void setQuestion(String question) { this.question = question; }

    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }

    public int getOriginalHexagramId() { return originalHexagramId; }
    public void setOriginalHexagramId(int originalHexagramId) { this.originalHexagramId = originalHexagramId; }

    public Integer getChangedHexagramId() { return changedHexagramId; }
    public void setChangedHexagramId(Integer changedHexagramId) { this.changedHexagramId = changedHexagramId; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    public String getCalculationVersion() { return calculationVersion; }
    public void setCalculationVersion(String calculationVersion) { this.calculationVersion = calculationVersion; }

    public Hexagram getOriginalHexagram() { return originalHexagram; }
    public void setOriginalHexagram(Hexagram originalHexagram) { this.originalHexagram = originalHexagram; }

    public Hexagram getChangedHexagram() { return changedHexagram; }
    public void setChangedHexagram(Hexagram changedHexagram) { this.changedHexagram = changedHexagram; }

    public List<CoinResult> getCoinResults() { return coinResults; }
    public void setCoinResults(List<CoinResult> coinResults) { this.coinResults = coinResults; }

    public List<RecordLine> getOriginalLines() { return originalLines; }
    public void setOriginalLines(List<RecordLine> originalLines) { this.originalLines = originalLines; }

    public List<RecordLine> getChangedLines() { return changedLines; }
    public void setChangedLines(List<RecordLine> changedLines) { this.changedLines = changedLines; }

    public RecordCalendar getCalendar() { return calendar; }
    public void setCalendar(RecordCalendar calendar) { this.calendar = calendar; }
}
