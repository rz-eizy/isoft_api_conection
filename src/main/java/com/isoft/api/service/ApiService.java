package com.isoft.api.service;

import com.isoft.api.models.PokemonSpecies;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.util.ArrayList;
import java.util.List;

@Service 
public class ApiService {
    private final RestTemplate restTemplate;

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
}