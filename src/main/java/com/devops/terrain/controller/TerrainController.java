package com.devops.terrain.controller;

import com.devops.terrain.model.Terrain;
import com.devops.terrain.repository.TerrainRepository;
import com.devops.terrain.repository.UserRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/terrains")
@RequiredArgsConstructor
public class TerrainController {

    private final TerrainRepository terrainRepository;
    private final UserRepository userRepository;

    @GetMapping
    public List<Terrain> getAll() {
        return terrainRepository.findAll();
    }

    @GetMapping("/available")
    public List<Terrain> getAvailable() {
        return terrainRepository.findByAvailableTrue();
    }

    @GetMapping("/{id}")
    public Terrain getById(@PathVariable Long id) {
        return terrainRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Terrain not found"));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Terrain create(@RequestBody Terrain terrain) {
        if (terrain.getOwner() == null || terrain.getOwner().getId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Owner id is required");
        }
        terrain.setOwner(userRepository.findById(terrain.getOwner().getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Owner not found")));
        return terrainRepository.save(terrain);
    }

    @PutMapping("/{id}")
    public Terrain update(@PathVariable Long id, @RequestBody Terrain terrain) {
        Terrain existing = getById(id);
        existing.setTitle(terrain.getTitle());
        existing.setDescription(terrain.getDescription());
        existing.setLocation(terrain.getLocation());
        existing.setAreaSize(terrain.getAreaSize());
        existing.setPricePerDay(terrain.getPricePerDay());
        existing.setAvailableFrom(terrain.getAvailableFrom());
        existing.setAvailableTo(terrain.getAvailableTo());
        existing.setAvailable(terrain.isAvailable());
        return terrainRepository.save(existing);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        terrainRepository.delete(getById(id));
    }
}
