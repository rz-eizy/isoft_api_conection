package com.isoft.api.controllers;

import com.isoft.api.models.PokemonRegion;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.isoft.api.models.PokemonResponse;
import com.isoft.api.service.ApiService;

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
        Modificar los endpoint mas tarde a los que corespondan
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
    public String getEvolutionChain(@PathVariable String param) {
        return new String();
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
