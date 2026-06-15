package com.devops.terrain.repository;

import com.devops.terrain.model.Review;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ReviewRepository extends JpaRepository<Review, Long> {

    List<Review> findByTerrainId(Long terrainId);

    List<Review> findByUserId(Long userId);
}
