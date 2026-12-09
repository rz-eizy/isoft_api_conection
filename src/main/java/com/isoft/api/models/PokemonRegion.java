package com.isoft.api.models;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

public class PokemonRegion {

    public record GenerationResponse(
            int id,
            @JsonProperty("pokemon_species") List<NamedResource> pokemonSpecies
    ) {}

    public record PokemonDetailResponse(
            int id,
            String name,
            List<TypeSlot> types
    ) {}

    public record TypeSlot(
            int slot,
            NamedResource type
    ) {}

    public record NamedResource(
            String name,
            String url
    ) {}

    public record PokemonRegionItem(
            int id,
            String nombre,
            List<String> tipos,
            int generacion
    ) {}

    public record ErrorResponse(String error) {}
}