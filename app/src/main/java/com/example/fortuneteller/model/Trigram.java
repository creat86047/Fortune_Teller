package com.example.fortuneteller.model;

public class Trigram {
    private int id;
    private String name;
    private String binaryCode;
    private String element;
    private String direction;
    private String naturalSymbol;
    private String description;

    public Trigram() {}

    public Trigram(int id, String name, String binaryCode, String element, String direction, String naturalSymbol, String description) {
        this.id = id;
        this.name = name;
        this.binaryCode = binaryCode;
        this.element = element;
        this.direction = direction;
        this.naturalSymbol = naturalSymbol;
        this.description = description;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getBinaryCode() { return binaryCode; }
    public void setBinaryCode(String binaryCode) { this.binaryCode = binaryCode; }

    public String getElement() { return element; }
    public void setElement(String element) { this.element = element; }

    public String getDirection() { return direction; }
    public void setDirection(String direction) { this.direction = direction; }

    public String getNaturalSymbol() { return naturalSymbol; }
    public void setNaturalSymbol(String naturalSymbol) { this.naturalSymbol = naturalSymbol; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
}
