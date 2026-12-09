package com.isoft.api.controllers;

import com.isoft.api.models.PokemonSpecies;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.isoft.api.models.PokemonResponse;
import com.isoft.api.service.ApiService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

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
    public String getWeekDefense(@PathVariable String param) {
        return new String();
    }
    
    @GetMapping("/type-dominance/{type}")
    public String getTypeDominance(@PathVariable String param) {
        return new String();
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
    public String getRegion(@PathVariable String param) {
        return new String();
    }
}
