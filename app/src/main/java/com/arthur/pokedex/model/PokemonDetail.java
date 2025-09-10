package com.arthur.pokedex.model;

import com.google.gson.annotations.SerializedName;

public class PokemonDetail {
    @SerializedName("sprites")
    private SpritesWrapper spritesWrapper;

    public String getImageUrl() {
        if (spritesWrapper != null &&
                spritesWrapper.other != null &&
                spritesWrapper.other.officialArtwork != null) {
            return spritesWrapper.other.officialArtwork.frontDefault;
        }
        return null;
    }

    // Classes internas para mapear a estrutura JSON
    public static class SpritesWrapper {
        public OtherWrapper other;
    }

    public static class OtherWrapper {
        @SerializedName("official-artwork")
        public OfficialArtwork officialArtwork;
    }

    public static class OfficialArtwork {
        @SerializedName("front_default")
        public String frontDefault;
    }
}
