package com.devops.terrain.repository;

import com.devops.terrain.model.Booking;
import com.devops.terrain.model.BookingStatus;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BookingRepository extends JpaRepository<Booking, Long> {

    List<Booking> findByTerrainId(Long terrainId);

    List<Booking> findByRenterId(Long renterId);

    List<Booking> findByStatus(BookingStatus status);
}
