package com.example.fortuneteller.model;

public class HexagramText {
    private int id;
    private int hexagramId;
    private String textType; // gua_ci, tuan_zhuan, xiang_zhuan
    private String originalText;
    private String translation;
    private String source;
    private String edition;
    private String version;

    public HexagramText() {}

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getHexagramId() { return hexagramId; }
    public void setHexagramId(int hexagramId) { this.hexagramId = hexagramId; }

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

    public String getVersion() { return version; }
    public void setVersion(String version) { this.version = version; }
}
