package com.devops.terrain.controller;

import com.devops.terrain.model.Favorite;
import com.devops.terrain.repository.FavoriteRepository;
import com.devops.terrain.repository.TerrainRepository;
import com.devops.terrain.repository.UserRepository;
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
@RequestMapping("/api/favorites")
@RequiredArgsConstructor
public class FavoriteController {

    private final FavoriteRepository favoriteRepository;
    private final TerrainRepository terrainRepository;
    private final UserRepository userRepository;

    @GetMapping
    public List<Favorite> getAll() {
        return favoriteRepository.findAll();
    }

    @GetMapping("/user/{userId}")
    public List<Favorite> getByUser(@PathVariable Long userId) {
        return favoriteRepository.findByUserId(userId);
    }

    @GetMapping("/{id}")
    public Favorite getById(@PathVariable Long id) {
        return favoriteRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Favorite not found"));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Favorite create(@RequestBody Favorite favorite) {
        if (favorite.getUser() == null || favorite.getUser().getId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "User id is required");
        }
        if (favorite.getTerrain() == null || favorite.getTerrain().getId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Terrain id is required");
        }
        favorite.setUser(userRepository.findById(favorite.getUser().getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found")));
        favorite.setTerrain(terrainRepository.findById(favorite.getTerrain().getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Terrain not found")));
        return favoriteRepository.save(favorite);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        favoriteRepository.delete(getById(id));
    }
}
