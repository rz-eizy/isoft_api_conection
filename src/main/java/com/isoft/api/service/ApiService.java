package com.isoft.api.service;

import com.isoft.api.models.PokemonRegion;
import com.isoft.api.models.PokemonSpecies;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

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
import java.util.ArrayList;
import java.util.List;
import com.isoft.api.models.DominanceModels;
import com.isoft.api.models.WeakPokemonDTO;
import com.isoft.api.models.WeakResponse;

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

    private boolean esDebil(WeakResponse response){
        if (response.stats() != null && response.stats().size() >= 5) {
            int defense = response.stats().get(2).baseStat();
            int specialDefense = response.stats().get(4).baseStat();
            return defense < 40 && specialDefense < 40;
        }
        return false;
    }

    private List<WeakResponse> listaCrudaDebiles() {
        List<CompletableFuture<WeakResponse>> futures = new ArrayList<>();
        for(int i = 1; i <= 150; i++){
            final int pokeId = i;
            CompletableFuture<WeakResponse> future = CompletableFuture.supplyAsync(() ->
                solicitudApi("pokemon/" + pokeId, WeakResponse.class)
            );
            futures.add(future);
        }
        return futures.stream()
            .map(future -> future.join())
            .filter(Objects::nonNull)
            .filter(response -> esDebil(response)) // esto puede ser remplazado por un metodo lamda mientras deveuelva un boolean
            .collect(Collectors.toList());
    }

    public List<WeakPokemonDTO> listaDebiles(){
        List<WeakResponse> debiles = listaCrudaDebiles();
        List<WeakPokemonDTO> response = new ArrayList<>();
        
        for(WeakResponse d : debiles){
            List<String> tipos = new ArrayList<>();
            if (d.types() != null) {
                for(WeakResponse.Types t : d.types()){
                    tipos.add(t.type().name());
                }
            }
            response.add(new WeakPokemonDTO(
                d.id(),
                d.name(),
                d.stats().get(2).baseStat(),
                d.stats().get(4).baseStat(),
                tipos
            ));
        }
        return response;
    }

    /* 
        DESAFIO 2
    */

    private List<Integer> obtenerIdPorTipo(DominanceModels.TypeResponse typeResponse){
        List<Integer> gen1Ids = new ArrayList<>();
        for (DominanceModels.TypePokemon tp : typeResponse.pokemon()) {
            String url = tp.pokemon().url();
            String[] parts = url.split("/");
            int id = Integer.parseInt(parts[parts.length - 1]); // obtenemos ultimo dato la id
            
            if (id >= 1 && id <= 151) {
                gen1Ids.add(id);
            }
        }
        return gen1Ids;
    }
    
    public DominanceModels.TypeDominanceDTO dominanciaPorTipo(String tipo) {
        DominanceModels.TypeResponse typeResponse = solicitudApi("type/" + tipo, DominanceModels.TypeResponse.class);
        if (typeResponse == null || typeResponse.pokemon() == null) { return null; }

        List<Integer> gen1Ids = obtenerIdPorTipo(typeResponse);
        int totalPokemonGen1 = gen1Ids.size();
        if (totalPokemonGen1 == 0) return new DominanceModels.TypeDominanceDTO(tipo, 0, null);

        List<CompletableFuture<DominanceModels.PokemonExperienceResponse>> futuros = new ArrayList<>();        
        for (Integer id : gen1Ids) {
            CompletableFuture<DominanceModels.PokemonExperienceResponse> futuro = CompletableFuture.supplyAsync(() -> 
                solicitudApi("pokemon/" + id, DominanceModels.PokemonExperienceResponse.class)
            );
            futuros.add(futuro);
        }

        DominanceModels.PokemonExperienceResponse masExperimentado = futuros.stream()
            .map(futuro -> futuro.join())
            .filter(Objects::nonNull)
            .max(Comparator.comparingInt(pokemon -> pokemon.baseExperience()))
            .orElse(null);

        DominanceModels.ExperiencedPokemonDTO expDTO = null;
        if (masExperimentado != null) {
            expDTO = new DominanceModels.ExperiencedPokemonDTO(
                masExperimentado.id(),
                masExperimentado.name(),
                masExperimentado.baseExperience()
            );
        }

        return new DominanceModels.TypeDominanceDTO(tipo, totalPokemonGen1, expDTO);
    }

    /* 
        DESAFIO 3
    */
    public PokemonSpecies.Solicitud cadenaEvolutiva(String id) {
        try {
            return solicitudApi("pokemon-species/" + id, PokemonSpecies.Solicitud.class);
        } catch (RestClientException e) {
            return null;
        }
    }

    public PokemonSpecies.CadenaEvolucionResponse evolutionChain(String id) {
        PokemonSpecies.Solicitud solicitud = cadenaEvolutiva(id);
        if (solicitud == null || solicitud.evolutionChain() == null) {
            return null;
        }

        String url = solicitud.evolutionChain().url();
        try {
            PokemonSpecies.PokeApiChainResponse apiResponse =
                    restTemplate.getForObject(url, PokemonSpecies.PokeApiChainResponse.class);

            if (apiResponse == null || apiResponse.chain() == null) {
                return null;
            }

            List<PokemonSpecies.EvolucionItem> cadena = new ArrayList<>();
            recorrerCadena(apiResponse.chain(), 1, cadena);

            return new PokemonSpecies.CadenaEvolucionResponse(
                    /*
                        el nombre se puede cambiar por solicitud.name
                        en caso de que se quiera el nombre del pokemon del ID
                    */
                    apiResponse.chain().species().name(),
                    cadena
            );
        } catch (RestClientException e) {
            return null;
        }
    }

    private void recorrerCadena(
            PokemonSpecies.ChainNode nodo,
            int orden,
            List<PokemonSpecies.EvolucionItem> acumulado
    ) {
        Integer minLevel = null;
        if (nodo.evolutionDetails() != null && !nodo.evolutionDetails().isEmpty()) {
            minLevel = nodo.evolutionDetails().get(0).minLevel();
        }

        acumulado.add(new PokemonSpecies.EvolucionItem(
                nodo.species().name(),
                orden,
                minLevel
        ));

        if (nodo.evolvesTo() != null) {
            for (PokemonSpecies.ChainNode siguiente : nodo.evolvesTo()) {
                recorrerCadena(siguiente, orden + 1, acumulado);
            }
        }
    }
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