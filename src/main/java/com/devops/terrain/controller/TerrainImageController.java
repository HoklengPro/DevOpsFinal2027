package com.devops.terrain.controller;

import com.devops.terrain.model.TerrainImage;
import com.devops.terrain.repository.TerrainImageRepository;
import com.devops.terrain.repository.TerrainRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/terrain-images")
@RequiredArgsConstructor
public class TerrainImageController {

    private final TerrainImageRepository terrainImageRepository;
    private final TerrainRepository terrainRepository;

    @GetMapping
    public List<TerrainImage> getAll() {
        return terrainImageRepository.findAll();
    }

    @GetMapping("/terrain/{terrainId}")
    public List<TerrainImage> getByTerrain(@PathVariable Long terrainId) {
        return terrainImageRepository.findByTerrainId(terrainId);
    }

    @GetMapping("/{id}")
    public TerrainImage getById(@PathVariable Long id) {
        return terrainImageRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Terrain image not found"));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TerrainImage create(@RequestBody TerrainImage terrainImage) {
        if (terrainImage.getTerrain() == null || terrainImage.getTerrain().getId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Terrain id is required");
        }
        terrainImage.setTerrain(terrainRepository.findById(terrainImage.getTerrain().getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Terrain not found")));
        return terrainImageRepository.save(terrainImage);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        terrainImageRepository.delete(getById(id));
    }
}
