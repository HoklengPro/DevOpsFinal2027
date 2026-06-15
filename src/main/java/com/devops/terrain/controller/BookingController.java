package com.devops.terrain.controller;
import com.devops.terrain.model.Booking;
import com.devops.terrain.repository.BookingRepository;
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
@RequestMapping("/api/bookings")
@RequiredArgsConstructor
public class BookingController {

    private final BookingRepository bookingRepository;
    private final TerrainRepository terrainRepository;
    private final UserRepository userRepository;

    @GetMapping
    public List<Booking> getAll() {
        return bookingRepository.findAll();
    }

    @GetMapping("/{id}")
    public Booking getById(@PathVariable Long id) {
        return bookingRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Booking not found"));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Booking create(@RequestBody Booking booking) {
        if (booking.getTerrain() == null || booking.getTerrain().getId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Terrain id is required");
        }
        if (booking.getRenter() == null || booking.getRenter().getId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Renter id is required");
        }
        booking.setTerrain(terrainRepository.findById(booking.getTerrain().getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Terrain not found")));
        booking.setRenter(userRepository.findById(booking.getRenter().getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Renter not found")));
        return bookingRepository.save(booking);
    }

    @PutMapping("/{id}")
    public Booking update(@PathVariable Long id, @RequestBody Booking booking) {
        Booking existing = getById(id);
        existing.setStartDate(booking.getStartDate());
        existing.setEndDate(booking.getEndDate());
        existing.setTotalPrice(booking.getTotalPrice());
        existing.setStatus(booking.getStatus());
        return bookingRepository.save(existing);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        bookingRepository.delete(getById(id));
    }
}
