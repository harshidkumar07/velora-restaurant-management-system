package com.velora.backend.controller;

import com.velora.backend.entity.RestaurantTable;
import com.velora.backend.enums.ReservationStatus;
import com.velora.backend.repository.RestaurantTableRepository;
import com.velora.backend.repository.ReservationRepository;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/tables")
public class RestaurantTableController {

    private final RestaurantTableRepository repository;
    private final ReservationRepository reservationRepository;

    public RestaurantTableController(RestaurantTableRepository repository, ReservationRepository reservationRepository) {
        this.repository = repository;
        this.reservationRepository = reservationRepository;
    }

    @GetMapping
    public List<RestaurantTable> getTables() {
        return repository.findAll();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public RestaurantTable createTable(
            @Valid @RequestBody RestaurantTable table) {

        if (repository.existsByTableNumber(table.getTableNumber())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Table number already exists");
        }

        return repository.save(table);
    }

    @PutMapping("/{id}")
    public RestaurantTable updateTable(
            @PathVariable Long id,
            @Valid @RequestBody RestaurantTable updated) {

        RestaurantTable table = repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Table not found"));

        if (!table.getTableNumber().equals(updated.getTableNumber())
                && repository.existsByTableNumber(updated.getTableNumber())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Table number already exists");
        }

        if (updated.getCapacity() < table.getCapacity()) {
            boolean exceedsCapacity = reservationRepository
                    .findByRestaurantTable_Id(id)
                    .stream()
                    .anyMatch(reservation ->
                            !ReservationStatus.CANCELLED.name()
                                    .equals(reservation.getStatus())
                                    && reservation.getGuests() > updated.getCapacity());

            if (exceedsCapacity) {
                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Table capacity cannot be reduced below an existing reservation");
            }
        }

        table.setTableNumber(updated.getTableNumber());
        table.setCapacity(updated.getCapacity());
        table.setSeatingArea(updated.getSeatingArea());
        table.setActive(updated.isActive());

        return repository.save(table);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteTable(@PathVariable Long id) {
        RestaurantTable table = repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Table not found"));

        if (reservationRepository.existsByRestaurantTable_Id(id)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Cannot delete a table with reservations");
        }

        repository.delete(table);
    }
}
