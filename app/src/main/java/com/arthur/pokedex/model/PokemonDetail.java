package com.arthur.pokedex.model;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class PokemonDetail {

    private String name;
    private int id;
    private int height;
    private int weight;

    private List<TypeSlot> types;
    private List<AbilitySlot> abilities;

    @SerializedName("sprites")
    private SpritesWrapper spritesWrapper;

    // Getters
    public String getName() { return name; }
    public int getId() { return id; }
    public int getHeight() { return height; }
    public int getWeight() { return weight; }
    public List<TypeSlot> getTypes() { return types; }
    public List<AbilitySlot> getAbilities() { return abilities; }

    // URL da imagem oficial
    public String getImageUrl() {
        if (spritesWrapper != null &&
                spritesWrapper.other != null &&
                spritesWrapper.other.officialArtwork != null) {
            return spritesWrapper.other.officialArtwork.frontDefault;
        }
        return null;
    }

    // Classes internas para mapear JSON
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

    public static class TypeSlot {
        private Type type;
        public Type getType() { return type; }
    }

    public static class Type {
        private String name;
        public String getName() { return name; }
    }

    public static class AbilitySlot {
        private Ability ability;
        public Ability getAbility() { return ability; }
    }

    public static class Ability {
        private String name;
        public String getName() { return name; }
    }
}
