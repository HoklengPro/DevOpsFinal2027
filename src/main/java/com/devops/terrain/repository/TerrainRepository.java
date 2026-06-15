package com.devops.terrain.repository;

import com.devops.terrain.model.Terrain;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface TerrainRepository extends JpaRepository<Terrain, Long> {

    List<Terrain> findByOwnerId(Long ownerId);

    List<Terrain> findByAvailableTrue();

    @Query(value = """
            SELECT *
            FROM terrains
            WHERE is_available = TRUE
              AND location LIKE CONCAT('%', :location, '%')
            ORDER BY price_per_day ASC
            """, nativeQuery = true)
    List<Terrain> findAvailableByLocation(@Param("location") String location);

    @Query(value = """
            SELECT t.*
            FROM terrains t
            JOIN users u ON u.id = t.owner_id
            WHERE u.email = :ownerEmail
            """, nativeQuery = true)
    List<Terrain> findByOwnerEmail(@Param("ownerEmail") String ownerEmail);
}
