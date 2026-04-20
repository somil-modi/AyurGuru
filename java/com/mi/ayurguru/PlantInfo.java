package com.mi.ayurguru;


public class PlantInfo {
    private String name, scientificName, uses;

    public PlantInfo(String name, String scientificName, String uses) {
        this.name = name;
        this.scientificName = scientificName;
        this.uses = uses;
    }

    public String getName() {
        return name;
    }

    public String getScientificName() {
        return scientificName;
    }

    public String getUses() {
        return uses;
    }
}

