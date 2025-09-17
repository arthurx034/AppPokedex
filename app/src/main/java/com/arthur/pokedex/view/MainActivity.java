package com.arthur.pokedex.view;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.arthur.pokedex.R;
import com.arthur.pokedex.adapter.PokemonAdapter;
import com.arthur.pokedex.api.PokeApiService;
import com.arthur.pokedex.api.RetrofitClient;
import com.arthur.pokedex.model.Pokemon;
import com.arthur.pokedex.pojo.PokemonResponse;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MainActivity extends AppCompatActivity implements PokemonAdapter.OnItemClickListener {

    private RecyclerView pokemonRecyclerView;
    private PokemonAdapter pokemonAdapter;
    private PokeApiService pokeApiService;

    private int offset = 0;
    private static final int LIMIT = 20;
    private boolean isLoading = false;

    private final List<Pokemon> allPokemons = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        pokeApiService = RetrofitClient.getInstance().create(PokeApiService.class);

        pokemonRecyclerView = findViewById(R.id.pokemon_recyclerview);
        pokemonRecyclerView.setLayoutManager(new LinearLayoutManager(this));

        pokemonAdapter = new PokemonAdapter(this);
        pokemonRecyclerView.setAdapter(pokemonAdapter);

        pokemonRecyclerView.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrolled(RecyclerView recyclerView, int dx, int dy) {
                LinearLayoutManager layoutManager = (LinearLayoutManager) recyclerView.getLayoutManager();
                if (layoutManager != null && !isLoading) {
                    int visibleItemCount = layoutManager.getChildCount();
                    int totalItemCount = layoutManager.getItemCount();
                    int firstVisibleItem = layoutManager.findFirstVisibleItemPosition();

                    if ((visibleItemCount + firstVisibleItem) >= totalItemCount - 5) {
                        fetchPokemonData();
                    }
                }
            }
        });

        fetchPokemonData();
    }

    private void fetchPokemonData() {
        isLoading = true;

        pokeApiService.getPokemonList(LIMIT, offset).enqueue(new Callback<PokemonResponse>() {
            @Override
            public void onResponse(Call<PokemonResponse> call, Response<PokemonResponse> response) {
                isLoading = false;

                if (response.isSuccessful() && response.body() != null) {
                    allPokemons.addAll(response.body().getResults());
                    pokemonAdapter.setPokemonList(allPokemons);
                    offset += LIMIT;
                } else {
                    Toast.makeText(MainActivity.this, "Erro ao carregar Pokémon.", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<PokemonResponse> call, Throwable t) {
                isLoading = false;
                Toast.makeText(MainActivity.this, "Verifique sua conexão com a internet.", Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public void onItemClick(Pokemon pokemon) {
        Intent intent = new Intent(this, PokemonDetailActivity.class);
        intent.putExtra("pokemon_id", pokemon.id);
        startActivity(intent);
    }
}