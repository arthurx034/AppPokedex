package com.arthur.pokedex.view;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Toast;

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

    private static final String TAG = "MainActivity";
    private RecyclerView pokemonRecyclerView;
    private PokemonAdapter pokemonAdapter;
    private PokeApiService pokeApiService;

    // Controle de paginação
    private int offset = 0;
    private static final int LIMIT = 20;
    private boolean isLoading = false;

    private final List<Pokemon> allPokemons = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Inicializa a interface da API
        pokeApiService = RetrofitClient.getRetrofitInstance().create(PokeApiService.class);

        pokemonRecyclerView = findViewById(R.id.pokemon_recyclerview);
        pokemonRecyclerView.setLayoutManager(new LinearLayoutManager(this));

        // Adapter
        pokemonAdapter = new PokemonAdapter(this);
        pokemonRecyclerView.setAdapter(pokemonAdapter);

        // Scroll infinito
        pokemonRecyclerView.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrolled(RecyclerView recyclerView, int dx, int dy) {
                super.onScrolled(recyclerView, dx, dy);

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

        // Carrega a primeira leva
        fetchPokemonData();
    }

    private void fetchPokemonData() {
        isLoading = true;

        Call<PokemonResponse> call = pokeApiService.getPokemonList(LIMIT, offset);

        call.enqueue(new Callback<PokemonResponse>() {
            @Override
            public void onResponse(Call<PokemonResponse> call, Response<PokemonResponse> response) {
                isLoading = false;

                if (response.isSuccessful() && response.body() != null) {
                    List<Pokemon> pokemonList = response.body().getResults();

                    // Acumula pokémons na lista geral
                    allPokemons.addAll(pokemonList);
                    pokemonAdapter.setPokemonList(allPokemons);

                    // Atualiza offset para próxima página
                    offset += LIMIT;

                } else {
                    Log.e(TAG, "Erro na resposta: " + response.code());
                    Toast.makeText(MainActivity.this, "Erro ao carregar Pokémon.", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<PokemonResponse> call, Throwable t) {
                isLoading = false;
                Log.e(TAG, "Erro: " + t.getMessage());
                Toast.makeText(MainActivity.this, "Verifique sua conexão com a internet.", Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public void onItemClick(Pokemon pokemon) {
        Toast.makeText(this, "Você clicou em " + pokemon.getName(), Toast.LENGTH_SHORT).show();

        // Se quiser abrir tela de detalhes:
        // Intent intent = new Intent(this, DetailActivity.class);
        // intent.putExtra("pokemon_name", pokemon.getName());
        // startActivity(intent);
    }
}
