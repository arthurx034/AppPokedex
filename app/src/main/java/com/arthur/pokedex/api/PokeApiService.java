package com.arthur.pokedex.api;

import com.arthur.pokedex.model.PokemonDetail;
import com.arthur.pokedex.pojo.PokemonResponse;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Path;

public interface PokeApiService {

    @GET("pokemon")
    Call<PokemonResponse> getPokemonList(
            @retrofit2.http.Query("limit") int limit,
            @retrofit2.http.Query("offset") int offset
    );

    @GET("pokemon/{id}")
    Call<PokemonDetail> getPokemonDetail(@Path("id") String id);
}