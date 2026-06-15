package com.devops.terrain;

import com.devops.terrain.model.User;
import com.devops.terrain.repository.BookingRepository;
import com.devops.terrain.repository.FavoriteRepository;
import com.devops.terrain.repository.PaymentRepository;
import com.devops.terrain.repository.ReviewRepository;
import com.devops.terrain.repository.TerrainImageRepository;
import com.devops.terrain.repository.TerrainRepository;
import com.devops.terrain.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class TerrainControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private TerrainRepository terrainRepository;

    @Autowired
    private BookingRepository bookingRepository;

    @Autowired
    private PaymentRepository paymentRepository;

    @Autowired
    private ReviewRepository reviewRepository;

    @Autowired
    private FavoriteRepository favoriteRepository;

    @Autowired
    private TerrainImageRepository terrainImageRepository;

    @BeforeEach
    void setUp() {
        paymentRepository.deleteAll();
        bookingRepository.deleteAll();
        reviewRepository.deleteAll();
        favoriteRepository.deleteAll();
        terrainImageRepository.deleteAll();
        terrainRepository.deleteAll();
        userRepository.deleteAll();
    }

    @Test
    void createsAndListsTerrains() throws Exception {
        User owner = userRepository.save(User.builder()
                .name("Owner")
                .email("owner@terrain.test")
                .build());

        String payload = """
                {
                  "owner": { "id": %d },
                  "title": "City Football Pitch",
                  "description": "Indoor pitch",
                  "location": "Phnom Penh",
                  "areaSize": 4500.00,
                  "pricePerDay": 120.00,
                  "available": true
                }
                """.formatted(owner.getId());

        mockMvc.perform(post("/api/terrains")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.title").value("City Football Pitch"));

        mockMvc.perform(get("/api/terrains"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));
    }
}
