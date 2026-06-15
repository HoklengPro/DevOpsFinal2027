package com.devops.terrain;

import com.devops.terrain.model.Booking;
import com.devops.terrain.model.BookingStatus;
import com.devops.terrain.model.Terrain;
import com.devops.terrain.model.User;
import com.devops.terrain.repository.BookingRepository;
import com.devops.terrain.repository.TerrainRepository;
import com.devops.terrain.repository.UserRepository;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase.Replace;

@DataJpaTest
@AutoConfigureTestDatabase(replace = Replace.NONE)
@ActiveProfiles("test")
class RepositoryIntegrationTest {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private TerrainRepository terrainRepository;

    @Autowired
    private BookingRepository bookingRepository;

    @Test
    void savesTerrainAndBooking() {
        User owner = userRepository.save(User.builder()
                .name("Owner")
                .email("owner@test.com")
                .build());

        User renter = userRepository.save(User.builder()
                .name("Renter")
                .email("renter@test.com")
                .build());

        Terrain terrain = terrainRepository.save(Terrain.builder()
                .owner(owner)
                .title("Test Field")
                .location("Siem Reap")
                .areaSize(new BigDecimal("5000.00"))
                .pricePerDay(new BigDecimal("100.00"))
                .available(true)
                .build());

        Booking booking = bookingRepository.save(Booking.builder()
                .terrain(terrain)
                .renter(renter)
                .startDate(LocalDateTime.now().plusDays(1))
                .endDate(LocalDateTime.now().plusDays(2))
                .totalPrice(new BigDecimal("100.00"))
                .status(BookingStatus.PENDING)
                .build());

        assertThat(booking.getId()).isNotNull();
        assertThat(bookingRepository.findByTerrainId(terrain.getId())).hasSize(1);
        assertThat(terrainRepository.findByAvailableTrue()).contains(terrain);
    }
}
