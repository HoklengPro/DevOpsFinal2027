package com.devops.terrain.repository;

import com.devops.terrain.model.TerrainImage;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TerrainImageRepository extends JpaRepository<TerrainImage, Long> {

    List<TerrainImage> findByTerrainId(Long terrainId);
}
