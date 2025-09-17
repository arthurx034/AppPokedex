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
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonElement;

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
        private final TextView nameTextView;
        private final TextView numberTextView;
        private final ImageView imageView;
        private final OnItemClickListener listener;
        private final Map<String, String> imageCache;
        private final PokeApiService pokeApiService;
        private final Gson gson = new Gson();

        public PokemonViewHolder(@NonNull View itemView, OnItemClickListener listener, Map<String, String> imageCache) {
            super(itemView);
            this.listener = listener;
            this.imageCache = imageCache;
            nameTextView = itemView.findViewById(R.id.pokemon_name_textview);
            numberTextView = itemView.findViewById(R.id.pokemon_number_textview);
            imageView = itemView.findViewById(R.id.pokemon_image_view);
            pokeApiService = RetrofitClient.getInstance().create(PokeApiService.class);
        }

        public void bind(Pokemon pokemon) {
            nameTextView.setText(pokemon.name != null ? capitalize(pokemon.name) : "");

            String id = pokemon.getId();
            numberTextView.setText("#" + (id != null ? id : ""));

            itemView.setTag(id);

            itemView.setOnClickListener(v -> {
                int position = getAdapterPosition();
                if (listener != null && position != RecyclerView.NO_POSITION) {
                    listener.onItemClick(pokemon);
                }
            });

            // Carregar imagem do cache
            if (id != null && imageCache.containsKey(id)) {
                Glide.with(itemView.getContext())
                        .load(imageCache.get(id))
                        .into(imageView);
                return;
            }

            if (id != null) {
                pokeApiService.getPokemonDetail(id).enqueue(new Callback<PokemonDetail>() {
                    @Override
                    public void onResponse(Call<PokemonDetail> call, Response<PokemonDetail> response) {
                        if (response.isSuccessful() && response.body() != null) {
                            String imageUrl = response.body().getImageUrl();
                            if (imageUrl != null) {
                                synchronized (imageCache) { imageCache.put(id, imageUrl); }
                                if (itemView.getTag().equals(id)) {
                                    Glide.with(itemView.getContext())
                                            .load(imageUrl)
                                            .into(imageView);
                                }
                            }
                        }
                    }

                    @Override
                    public void onFailure(Call<PokemonDetail> call, Throwable t) {
                        imageView.setImageDrawable(null);
                    }
                });
            } else {
                imageView.setImageDrawable(null);
            }
        }

        private String capitalize(String text) {
            if (text == null || text.isEmpty()) return "";
            return text.substring(0, 1).toUpperCase() + text.substring(1);
        }
    }
}
