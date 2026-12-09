package com.isoft.api.service;

import com.isoft.api.models.PokemonRegion;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Service 
public class ApiService {
    private final RestTemplate restTemplate;
    private static final Map<String, Integer> REGION_GENERACION = Map.of(
            "kanto", 1,
            "johto", 2,
            "hoenn", 3,
            "sinnoh", 4,
            "unova", 5,
            "kalos", 6,
            "alola", 7,
            "galar", 8
    );

    public ApiService(RestTemplate restTemplate){
        this.restTemplate = restTemplate;
    }

    /* 
        Metodo generalizado para que este reciba los parametros:
        - request: Ruta de la solicitud
        - responseType: Flexible a el tipo de respuesta que se espere
        Se dejo de esta manera para que pueda ser utilizado de la forma que se crea conveniente

        Metodo de uso:
            solicitudApi("pokemon/1", PokemonResponse.class)
        Como PokemonResponse usa un record con los parametros id y name
        la respuesta va a ser:
        { "id": 1, "name": "bulbasaur" }

        Para generar un record optimo es conveniente revisar la api para encontrar una solicitud 
        documentada que entregue los datos que se necesitan:
            - https://pokeapi.co/docs/v2
    */
    public <T> T solicitudApi(String request, Class<T> responseType){
        String url = "https://pokeapi.co/api/v2/" + request;
        try {
            return restTemplate.getForEntity(url, responseType).getBody();
        } catch (RestClientException e) {
            return null; 
        }
    }

    /* 
        DESAFIO 1
    */

    /* 
        DESAFIO 2
    */

    /* 
        DESAFIO 3
    */

    /* 
        DESAFIO 4
    */
    private final Map<String, List<PokemonRegion.PokemonRegionItem>> regionCache = new ConcurrentHashMap<>();
    private final ExecutorService executor = Executors.newFixedThreadPool(15);

    public boolean esRegionValida(String regionName) {
        return regionName != null && REGION_GENERACION.containsKey(regionName.trim().toLowerCase());
    }
    public List<PokemonRegion.PokemonRegionItem> obtenerPokemonPorRegion(String regionName) {
        String key = regionName.trim().toLowerCase();
        Integer generacion = REGION_GENERACION.get(key);

        if (generacion == null) { return null; }
        if (regionCache.containsKey(key)) { return regionCache.get(key); }
        PokemonRegion.GenerationResponse genResponse = solicitudApi("generation/" + generacion, PokemonRegion.GenerationResponse.class);
        if (genResponse == null || genResponse.pokemonSpecies() == null) { return List.of(); }

        List<CompletableFuture<PokemonRegion.PokemonRegionItem>> futures = genResponse.pokemonSpecies().stream()
                .map(species -> {
                    int pokemonId = extraerIdDeUrl(species.url());
                    return CompletableFuture.supplyAsync(
                            () -> obtenerDetallePokemon(pokemonId, generacion),
                            executor
                    );
                })
                .toList();

        List<PokemonRegion.PokemonRegionItem> resultado = futures.stream()
                .map(CompletableFuture::join)
                .filter(Objects::nonNull)
                .sorted(Comparator.comparingInt(PokemonRegion.PokemonRegionItem::id))
                .toList();

        regionCache.put(key, resultado);
        return resultado;
    }

    private PokemonRegion.PokemonRegionItem obtenerDetallePokemon(int id, int generacion) {
        PokemonRegion.PokemonDetailResponse detalle = solicitudApi("pokemon/" + id, PokemonRegion.PokemonDetailResponse.class);
        if (detalle == null) { return null; }

        List<String> tipos = detalle.types().stream()
                .sorted(Comparator.comparingInt(PokemonRegion.TypeSlot::slot))
                .map(t -> t.type().name())
                .toList();

        return new PokemonRegion.PokemonRegionItem(
                detalle.id(),
                capitalizar(detalle.name()),
                tipos,
                generacion
        );
    }

    private int extraerIdDeUrl(String url) {
        String limpia = url.endsWith("/") ? url.substring(0, url.length() - 1) : url;
        return Integer.parseInt(limpia.substring(limpia.lastIndexOf('/') + 1));
    }

    private String capitalizar(String texto) {
        if (texto == null || texto.isEmpty()) { return texto; }
        return texto.substring(0, 1).toUpperCase() + texto.substring(1);
    }
}