package com.example.fortuneteller.model;

public class Hexagram {
    private int id;
    private String name;
    private String binaryCode;
    private int upperTrigramId;
    private int lowerTrigramId;
    private int palaceId;
    private String palaceElement;
    private int sequenceNumber;

    // Extra display fields
    private String upperTrigramName;
    private String lowerTrigramName;
    private String palaceName;

    public Hexagram() {}

    public Hexagram(int id, String name, String binaryCode, int upperTrigramId, int lowerTrigramId, int palaceId, String palaceElement, int sequenceNumber) {
        this.id = id;
        this.name = name;
        this.binaryCode = binaryCode;
        this.upperTrigramId = upperTrigramId;
        this.lowerTrigramId = lowerTrigramId;
        this.palaceId = palaceId;
        this.palaceElement = palaceElement;
        this.sequenceNumber = sequenceNumber;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getBinaryCode() { return binaryCode; }
    public void setBinaryCode(String binaryCode) { this.binaryCode = binaryCode; }

    public int getUpperTrigramId() { return upperTrigramId; }
    public void setUpperTrigramId(int upperTrigramId) { this.upperTrigramId = upperTrigramId; }

    public int getLowerTrigramId() { return lowerTrigramId; }
    public void setLowerTrigramId(int lowerTrigramId) { this.lowerTrigramId = lowerTrigramId; }

    public int getPalaceId() { return palaceId; }
    public void setPalaceId(int palaceId) { this.palaceId = palaceId; }

    public String getPalaceElement() { return palaceElement; }
    public void setPalaceElement(String palaceElement) { this.palaceElement = palaceElement; }

    public int getSequenceNumber() { return sequenceNumber; }
    public void setSequenceNumber(int sequenceNumber) { this.sequenceNumber = sequenceNumber; }

    public String getUpperTrigramName() { return upperTrigramName; }
    public void setUpperTrigramName(String upperTrigramName) { this.upperTrigramName = upperTrigramName; }

    public String getLowerTrigramName() { return lowerTrigramName; }
    public void setLowerTrigramName(String lowerTrigramName) { this.lowerTrigramName = lowerTrigramName; }

    public String getPalaceName() { return palaceName; }
    public void setPalaceName(String palaceName) { this.palaceName = palaceName; }
}
