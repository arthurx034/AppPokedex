package com.arthur.pokedex.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.arthur.pokedex.R;
import com.arthur.pokedex.api.PokeApiService;
import com.arthur.pokedex.api.RetrofitClient;
import com.arthur.pokedex.model.Pokemon;
import com.arthur.pokedex.model.PokemonDetail;
import com.bumptech.glide.Glide;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class PokemonAdapter extends RecyclerView.Adapter<PokemonAdapter.PokemonViewHolder> {

    private List<Pokemon> pokemonList = new ArrayList<>();
    private final OnItemClickListener listener;
    private final Map<String, String> imageCache = new HashMap<>();

    public PokemonAdapter(OnItemClickListener listener) {
        this.listener = listener;
    }

    public interface OnItemClickListener {
        void onItemClick(Pokemon pokemon);
    }

    public void setPokemonList(List<Pokemon> pokemonList) {
        this.pokemonList = pokemonList != null ? pokemonList : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public PokemonViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.list_item_pokemon, parent, false);
        return new PokemonViewHolder(view, listener, imageCache);
    }

    @Override
    public void onBindViewHolder(@NonNull PokemonViewHolder holder, int position) {
        holder.bind(pokemonList.get(position));
    }

    @Override
    public int getItemCount() {
        return pokemonList.size();
    }

    public static class PokemonViewHolder extends RecyclerView.ViewHolder {
        private final TextView pokemonNameTextView;
        private final ImageView pokemonImageView;
        private final PokeApiService pokeApiService;
        private final OnItemClickListener listener;
        private final Map<String, String> imageCache;

        public PokemonViewHolder(@NonNull View itemView, OnItemClickListener listener, Map<String, String> imageCache) {
            super(itemView);
            this.listener = listener;
            this.imageCache = imageCache;
            pokemonNameTextView = itemView.findViewById(R.id.pokemon_name_textview);
            pokemonImageView = itemView.findViewById(R.id.pokemon_image_view);
            pokeApiService = RetrofitClient.getRetrofitInstance().create(PokeApiService.class);
        }

        public void bind(Pokemon pokemon) {
            pokemonNameTextView.setText(pokemon.getName());

            // Extrai o número do Pokémon da URL
            String[] urlParts = pokemon.getUrl().split("/");
            String pokemonId = urlParts[urlParts.length - 1];

            // Clique no item
            itemView.setOnClickListener(v -> {
                int position = getAdapterPosition();
                if (listener != null && position != RecyclerView.NO_POSITION) {
                    listener.onItemClick(pokemon);
                }
            });

            // Verifica cache antes de chamar API
            if (imageCache.containsKey(pokemonId)) {
                Glide.with(itemView.getContext())
                        .load(imageCache.get(pokemonId))
                        .into(pokemonImageView);
                return;
            }

            // Faz a requisição só se não tiver no cache
            pokeApiService.getPokemonDetail(pokemonId).enqueue(new Callback<PokemonDetail>() {
                @Override
                public void onResponse(Call<PokemonDetail> call, Response<PokemonDetail> response) {
                    if (response.isSuccessful() && response.body() != null) {
                        PokemonDetail detail = response.body();
                        String imageUrl = detail.getSprites()
                                .getOther()
                                .getOfficialArtwork()
                                .getFrontDefault();

                        if (imageUrl != null) {
                            imageCache.put(pokemonId, imageUrl);

                            Glide.with(itemView.getContext())
                                    .load(imageUrl)
                                    .into(pokemonImageView);
                        }
                    }
                }

                @Override
                public void onFailure(Call<PokemonDetail> call, Throwable t) {
                    // Exibir imagem de erro caso queira
                }
            });
        }
    }
}
