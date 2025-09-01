// src/main/java/com/arthur/pokedex/model/Other.java
package com.arthur.pokedex.model;

import com.google.gson.annotations.SerializedName;

public class Other {
    @SerializedName("official-artwork")
    private OfficialArtwork officialArtwork;

    public OfficialArtwork getOfficialArtwork() {
        return officialArtwork;
    }

    public void setOfficialArtwork(OfficialArtwork officialArtwork) {
        this.officialArtwork = officialArtwork;
    }
}