package com.arthur.pokedex.view;

import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.core.content.ContextCompat;

import com.arthur.pokedex.R;
import com.arthur.pokedex.api.PokeApiService;
import com.arthur.pokedex.api.RetrofitClient;
import com.arthur.pokedex.model.PokemonDetail;
import com.bumptech.glide.Glide;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class PokemonDetailActivity extends AppCompatActivity {

    private ImageView pokemonImage;
    private TextView pokemonName, pokemonNumber, pokemonHeight, pokemonWeight, pokemonAbilities;
    private ChipGroup chipGroupTypes;
    private CardView cardAbilities, cardInfo;

    private PokeApiService pokeApiService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.details_activity);

        pokemonImage = findViewById(R.id.pokemon_image_view);
        pokemonName = findViewById(R.id.pokemon_name_textview);
        pokemonNumber = findViewById(R.id.pokemon_number_textview);
        pokemonHeight = findViewById(R.id.pokemon_detail_height);
        pokemonWeight = findViewById(R.id.pokemon_detail_weight);
        pokemonAbilities = findViewById(R.id.pokemon_detail_abilities);
        chipGroupTypes = findViewById(R.id.pokemon_detail_chipgroup);
        cardAbilities = findViewById(R.id.pokemon_detail_card_abilities);
        cardInfo = findViewById(R.id.pokemon_detail_card_info);

        pokeApiService = RetrofitClient.getInstance().create(PokeApiService.class);

        String pokemonId = getIntent().getStringExtra("pokemon_id");
        if (pokemonId != null && !pokemonId.isEmpty()) {
            loadPokemonDetails(pokemonId);
        }

        View backBtn = findViewById(R.id.back_button);
        if (backBtn != null) backBtn.setOnClickListener(v -> onBackPressed());
    }

    private void loadPokemonDetails(String id) {
        pokeApiService.getPokemonDetail(id).enqueue(new Callback<PokemonDetail>() {
            @Override
            public void onResponse(Call<PokemonDetail> call, Response<PokemonDetail> response) {
                if (response.isSuccessful() && response.body() != null) {
                    updateUI(response.body());
                }
            }

            @Override
            public void onFailure(Call<PokemonDetail> call, Throwable t) { }
        });
    }

    private void updateUI(PokemonDetail detail) {
        if (detail == null) return;

        pokemonName.setText(capitalize(detail.getName()));
        pokemonNumber.setText("#" + detail.getId());
        pokemonHeight.setText("Altura: " + (detail.getHeight() / 10.0) + " m");
        pokemonWeight.setText("Peso: " + (detail.getWeight() / 10.0) + " kg");

        // Imagem
        if (detail.getImageUrl() != null) {
            Glide.with(this).load(detail.getImageUrl()).into(pokemonImage);
        }

        // Tipos
        chipGroupTypes.removeAllViews();
        if (detail.getTypes() != null) {
            for (PokemonDetail.TypeSlot typeSlot : detail.getTypes()) {
                String typeName = typeSlot.getType().getName();
                if (typeName != null) {
                    Chip chip = new Chip(this);
                    chip.setText(capitalize(typeName));
                    chip.setChipBackgroundColorResource(getTypeColor(typeName));
                    chip.setTextColor(ContextCompat.getColor(this, android.R.color.white));
                    chip.setClickable(false);
                    chip.setCheckable(false);
                    chipGroupTypes.addView(chip);
                }
            }
        }

        // Habilidades
        StringBuilder abilities = new StringBuilder();
        if (detail.getAbilities() != null) {
            for (PokemonDetail.AbilitySlot slot : detail.getAbilities()) {
                if (slot.getAbility() != null) {
                    if (abilities.length() > 0) abilities.append(", ");
                    abilities.append(capitalize(slot.getAbility().getName()));
                }
            }
        }
        pokemonAbilities.setText(abilities.toString());
    }

    private int getTypeColor(String type) {
        switch (type.toLowerCase()) {
            case "fire": return R.color.type_fire;
            case "water": return R.color.type_water;
            case "grass": return R.color.type_grass;
            case "electric": return R.color.type_electric;
            case "flying": return R.color.type_flying;
            case "normal": return R.color.type_normal;
            // adicione os outros tipos conforme necessário
            default: return R.color.gray;
        }
    }

    private String capitalize(String text) {
        if (text == null || text.isEmpty()) return "";
        return text.substring(0,1).toUpperCase() + text.substring(1);
    }
}
