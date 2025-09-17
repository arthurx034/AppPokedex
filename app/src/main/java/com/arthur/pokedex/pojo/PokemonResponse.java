package com.arthur.pokedex.pojo;

import com.arthur.pokedex.model.Pokemon;
import java.util.List;

public class PokemonResponse {
    private List<Pokemon> results;

    public List<Pokemon> getResults() { return results; }
    public void setResults(List<Pokemon> results) { this.results = results; }
}
