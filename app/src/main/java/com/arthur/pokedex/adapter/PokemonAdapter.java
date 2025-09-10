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

import java.util.List;
import java.util.Map;
import java.util.ArrayList;
import java.util.HashMap;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class PokemonAdapter extends RecyclerView.Adapter<PokemonAdapter.PokemonViewHolder> {

    private List<Pokemon> pokemonList = new ArrayList<>();
    private final OnItemClickListener listener;
    private final Map<String, String> imageCache = new HashMap<>();

    public interface OnItemClickListener {
        void onItemClick(Pokemon pokemon);
    }

    public PokemonAdapter(OnItemClickListener listener) {
        this.listener = listener;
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
        private final TextView pokemonNumberTextView;
        private final ImageView pokemonImageView;
        private final OnItemClickListener listener;
        private final Map<String, String> imageCache;
        private final PokeApiService pokeApiService;

        public PokemonViewHolder(@NonNull View itemView, OnItemClickListener listener, Map<String, String> imageCache) {
            super(itemView);
            this.listener = listener;
            this.imageCache = imageCache;
            pokemonNameTextView = itemView.findViewById(R.id.pokemon_name_textview);
            pokemonNumberTextView = itemView.findViewById(R.id.pokemon_number_textview);
            pokemonImageView = itemView.findViewById(R.id.pokemon_image_view);
            pokeApiService = RetrofitClient.getInstance().create(PokeApiService.class);
        }

        public void bind(Pokemon pokemon) {
            pokemonNameTextView.setText(pokemon.name);

            if (pokemon.id == null || pokemon.id.isEmpty()) {
                String[] parts = pokemon.url.split("/");
                pokemon.id = parts[parts.length - 1];
            }

            pokemonNumberTextView.setText("#" + pokemon.id);

            itemView.setOnClickListener(v -> {
                int position = getAdapterPosition();
                if (listener != null && position != RecyclerView.NO_POSITION) {
                    listener.onItemClick(pokemon);
                }
            });

            if (imageCache.containsKey(pokemon.id)) {
                Glide.with(itemView.getContext())
                        .load(imageCache.get(pokemon.id))
                        .into(pokemonImageView);
                return;
            }

            pokeApiService.getPokemonDetail(pokemon.id).enqueue(new Callback<PokemonDetail>() {
                @Override
                public void onResponse(Call<PokemonDetail> call, Response<PokemonDetail> response) {
                    if (response.isSuccessful() && response.body() != null) {
                        PokemonDetail detail = response.body();
                        if (detail.getSprites() != null &&
                                detail.getSprites().getOther() != null &&
                                detail.getSprites().getOther().getOfficialArtwork() != null) {

                            String imageUrl = detail.getSprites()
                                    .getOther()
                                    .getOfficialArtwork()
                                    .getFrontDefault();

                            if (imageUrl != null) {
                                imageCache.put(pokemon.id, imageUrl);
                                Glide.with(itemView.getContext())
                                        .load(imageUrl)
                                        .into(pokemonImageView);
                            }
                        }
                    }
                }

                @Override
                public void onFailure(Call<PokemonDetail> call, Throwable t) {
                    // Silenciar falha ou exibir imagem padrão, se necessário
                }
            });
        }
    }
}
