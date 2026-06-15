package com.devops.terrain.config;
import com.devops.terrain.model.Booking;
import com.devops.terrain.model.BookingStatus;
import com.devops.terrain.model.Favorite;
import com.devops.terrain.model.Payment;
import com.devops.terrain.model.PaymentStatus;
import com.devops.terrain.model.Review;
import com.devops.terrain.model.Terrain;
import com.devops.terrain.model.TerrainImage;
import com.devops.terrain.model.User;
import com.devops.terrain.repository.BookingRepository;
import com.devops.terrain.repository.FavoriteRepository;
import com.devops.terrain.repository.PaymentRepository;
import com.devops.terrain.repository.ReviewRepository;
import com.devops.terrain.repository.TerrainImageRepository;
import com.devops.terrain.repository.TerrainRepository;
import com.devops.terrain.repository.UserRepository;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

@Configuration
@RequiredArgsConstructor
public class DataSeeder {

    private final UserRepository userRepository;
    private final TerrainRepository terrainRepository;
    private final TerrainImageRepository terrainImageRepository;
    private final BookingRepository bookingRepository;
    private final PaymentRepository paymentRepository;
    private final ReviewRepository reviewRepository;
    private final FavoriteRepository favoriteRepository;

    @Bean
    @Profile("!test")
    CommandLineRunner seedData() {
        return args -> {
            if (userRepository.count() > 0) {
                return;
            }

            User owner = userRepository.save(User.builder()
                    .name("Field Owner")
                    .email("owner@example.com")
                    .build());

            User renter = userRepository.save(User.builder()
                    .name("Football Renter")
                    .email("renter@example.com")
                    .build());

            Terrain terrain = terrainRepository.save(Terrain.builder()
                    .owner(owner)
                    .title("Premium Football Field")
                    .description("Full-size grass field with floodlights")
                    .location("Phnom Penh")
                    .areaSize(new BigDecimal("7000.00"))
                    .pricePerDay(new BigDecimal("150.00"))
                    .availableFrom(LocalDateTime.now())
                    .availableTo(LocalDateTime.now().plusMonths(6))
                    .available(true)
                    .build());

            TerrainImage mainImage = terrainImageRepository.save(TerrainImage.builder()
                    .terrain(terrain)
                    .imagePath("/images/terrains/main.jpg")
                    .build());

            terrain.setMainImage(mainImage);
            terrainRepository.save(terrain);

            terrainImageRepository.save(TerrainImage.builder()
                    .terrain(terrain)
                    .imagePath("/images/terrains/side-view.jpg")
                    .build());

            Booking booking = bookingRepository.save(Booking.builder()
                    .terrain(terrain)
                    .renter(renter)
                    .startDate(LocalDateTime.now().plusDays(1))
                    .endDate(LocalDateTime.now().plusDays(3))
                    .totalPrice(new BigDecimal("300.00"))
                    .status(BookingStatus.APPROVED)
                    .build());

            paymentRepository.save(Payment.builder()
                    .booking(booking)
                    .paymentMethod("ABA Pay")
                    .amountPaid(new BigDecimal("300.00"))
                    .paymentDate(LocalDateTime.now())
                    .status(PaymentStatus.PAID)
                    .transactionId("TXN-001")
                    .build());

            reviewRepository.save(Review.builder()
                    .terrain(terrain)
                    .user(renter)
                    .rating(5)
                    .comment("Excellent field and great facilities.")
                    .build());

            favoriteRepository.save(Favorite.builder()
                    .user(renter)
                    .terrain(terrain)
                    .build());
        };
    }
}
