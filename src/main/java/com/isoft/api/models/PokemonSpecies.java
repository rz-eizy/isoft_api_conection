package com.isoft.api.models;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

public class PokemonSpecies {

    public record Solicitud(
            String name,
            @JsonProperty("evolution_chain") EvolutionUrl evolutionChain
    ) {}

    public record EvolutionUrl(String url) {}

    public record PokeApiChainResponse(ChainNode chain) {}

    public record ChainNode(
            Species species,
            @JsonProperty("evolution_details") List<EvolutionDetail> evolutionDetails,
            @JsonProperty("evolves_to") List<ChainNode> evolvesTo
    ) {}

    public record Species(String name) {}

    public record EvolutionDetail(
            @JsonProperty("min_level") Integer minLevel
    ) {}

    public record CadenaEvolucionResponse(
            @JsonProperty("pokemon_base") String pokemonBase,
            List<EvolucionItem> cadena
    ) {}

    public record EvolucionItem(
            String nombre,
            int orden,
            @JsonProperty("min_level") Integer minLevel
    ) {}
}