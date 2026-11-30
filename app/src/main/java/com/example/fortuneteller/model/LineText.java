package com.example.fortuneteller.model;

public class LineText {
    private int id;
    private int hexagramId;
    private int linePosition; // 1 ~ 6
    private String textType; // yao_ci, xiao_xiang, yong_jiu, yong_liu
    private String originalText;
    private String translation;
    private String source;
    private String edition;

    public LineText() {}

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getHexagramId() { return hexagramId; }
    public void setHexagramId(int hexagramId) { this.hexagramId = hexagramId; }

    public int getLinePosition() { return linePosition; }
    public void setLinePosition(int linePosition) { this.linePosition = linePosition; }

    public String getTextType() { return textType; }
    public void setTextType(String textType) { this.textType = textType; }

    public String getOriginalText() { return originalText; }
    public void setOriginalText(String originalText) { this.originalText = originalText; }

    public String getTranslation() { return translation; }
    public void setTranslation(String translation) { this.translation = translation; }

    public String getSource() { return source; }
    public void setSource(String source) { this.source = source; }

    public String getEdition() { return edition; }
    public void setEdition(String edition) { this.edition = edition; }
}
