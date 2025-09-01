// src/main/java/com/arthur/pokedex/model/OfficialArtwork.java
package com.arthur.pokedex.model;

import com.google.gson.annotations.SerializedName;

public class OfficialArtwork {
    @SerializedName("front_default")
    private String frontDefault;

    public String getFrontDefault() {
        return frontDefault;
    }

    public void setFrontDefault(String frontDefault) {
        this.frontDefault = frontDefault;
    }
}