package com.isoft.api.controllers;

import com.isoft.api.models.PokemonRegion;
import com.isoft.api.models.PokemonSpecies;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.isoft.api.models.DominanceModels;
import com.isoft.api.models.PokemonResponse;
import com.isoft.api.models.WeakPokemonDTO;
import com.isoft.api.service.ApiService;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;

@RestController 
@RequestMapping("/pokemon")
public class PokeController {
    private final ApiService service;

    public PokeController(ApiService service){
        this.service = service;
    }

    @GetMapping("{id}")
    public ResponseEntity<PokemonResponse> getMethodName(@PathVariable String id) {
        PokemonResponse response = service.solicitudApi("pokemon/"+id, PokemonResponse.class);
        if (response == null) { return new ResponseEntity<>(HttpStatus.BAD_REQUEST); }
        return ResponseEntity.ok(response);
    }
    
    /* 
        Modificar los endpoint más tarde a los que corespondan
    */
    @GetMapping("/weak-defense")
    public ResponseEntity<List<WeakPokemonDTO>> getWeekDefense() {
        List<WeakPokemonDTO> response = service.listaDebiles();
        if (response == null) { return new ResponseEntity<>(HttpStatus.NO_CONTENT); }
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/type-dominance/{type}")
    public ResponseEntity<DominanceModels.TypeDominanceDTO> getTypeDominance(@PathVariable String type) {
        DominanceModels.TypeDominanceDTO response = service.dominanciaPorTipo(type.toLowerCase());
        if (response == null) { return ResponseEntity.notFound().build(); }
        return ResponseEntity.ok(response);
    }

    @GetMapping("/evolution-chain/{id}")
    public ResponseEntity<PokemonSpecies.CadenaEvolucionResponse> getEvolutionChain(@PathVariable String id) {
        PokemonSpecies.CadenaEvolucionResponse respuesta = service.evolutionChain(id);
        if (respuesta == null) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
        return ResponseEntity.ok(respuesta);
    }

    @GetMapping("/region/{region_name}")
    public ResponseEntity<?> getPokemonByRegion(@PathVariable("region_name") String regionName) {
        if (!service.esRegionValida(regionName)) {
            String mensaje = "Region '" + regionName + "' no encontradá. " +
                    "Regiónes válidas: kanto, johto, hoenn, sinnoh, unova, kalos, alola, galar";
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new PokemonRegion.ErrorResponse(mensaje));
        }
        List<PokemonRegion.PokemonRegionItem> lista = service.obtenerPokemonPorRegion(regionName);
        return ResponseEntity.ok(lista);
    }
}
