package com.velora.backend.controller;

import com.velora.backend.dto.ReservationRequest;
import com.velora.backend.entity.Reservation;
import com.velora.backend.entity.RestaurantTable;
import com.velora.backend.enums.ReservationStatus;
import com.velora.backend.repository.ReservationRepository;
import com.velora.backend.repository.RestaurantTableRepository;
import com.velora.backend.service.RateLimitService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/reservations")
public class ReservationController {

    private static final LocalTime LUNCH_START = LocalTime.of(11, 0);
    private static final LocalTime LUNCH_LAST_START = LocalTime.of(13, 0);
    private static final LocalTime DINNER_START = LocalTime.of(19, 0);
    private static final LocalTime DINNER_LAST_START = LocalTime.of(21, 0);

    private final ReservationRepository reservationRepository;
    private final RestaurantTableRepository tableRepository;
    private final RateLimitService rateLimitService;

    public ReservationController(
            ReservationRepository reservationRepository,
            RestaurantTableRepository tableRepository,
            RateLimitService rateLimitService) {
        this.reservationRepository = reservationRepository;
        this.tableRepository = tableRepository;
        this.rateLimitService = rateLimitService;
    }

    @GetMapping
    public List<Reservation> getReservations() {
        return reservationRepository.findAll();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Reservation createReservation(
            @Valid @RequestBody ReservationRequest request,
            HttpServletRequest httpRequest) {

        if (request.getWebsite() != null &&
                !request.getWebsite().isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Unable to process reservation request");
        }

        rateLimitService.checkLimit("reservation", httpRequest);

        validateReservationDateTime(
                request.getReservationDate(),
                request.getReservationTime()
        );

        validateGuestCapacity(request.getGuests());

        Reservation reservation = new Reservation();

        reservation.setCustomerName(request.getCustomerName());
        reservation.setEmail(request.getEmail());
        reservation.setPhone(request.getPhone());
        reservation.setReservationDate(request.getReservationDate());
        reservation.setReservationTime(request.getReservationTime());
        reservation.setGuests(request.getGuests());
        reservation.setSpecialRequest(request.getSpecialRequest());

        reservation.setBookingReference(generateBookingReference());

        reservation.setStatus(ReservationStatus.PENDING.name());
        reservation.setRestaurantTable(null);

        return reservationRepository.save(reservation);
    }

    private String generateBookingReference() {
        return "VEL-" + UUID.randomUUID()
                .toString()
                .replace("-", "")
                .substring(0, 12)
                .toUpperCase();
    }

    static void validateReservationDateTime(
            LocalDate date,
            LocalTime time) {

        if (date.isBefore(LocalDate.now())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Reservations cannot be made for past dates");
        }

        if (date.isEqual(LocalDate.now()) &&
                !time.isAfter(LocalTime.now())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Reservations cannot be made for past times");
        }

        validateReservationTime(time);
    }

    static void validateReservationTime(LocalTime time) {
        boolean validLunch =
                !time.isBefore(LUNCH_START) &&
                !time.isAfter(LUNCH_LAST_START);

        boolean validDinner =
                !time.isBefore(DINNER_START) &&
                !time.isAfter(DINNER_LAST_START);

        if (!validLunch && !validDinner) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Reservations can start from 11 AM to 1 PM or 7 PM to 9 PM. Each reservation lasts 2 hours.");
        }
    }

    private void validateGuestCapacity(int guests) {
        boolean suitableTableExists = tableRepository.findAll()
                .stream()
                .anyMatch(table ->
                        table.isActive() &&
                        table.getCapacity() >= guests
                );

        if (!suitableTableExists) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "No active table can accommodate the requested number of guests");
        }
    }

    @PutMapping("/{id}/status")
    @Transactional
    public Reservation updateStatus(
            @PathVariable Long id,
            @RequestBody ReservationStatus status) {

        Reservation reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Reservation not found"));

        String currentStatus = reservation.getStatus();
        if (!isValidStatusTransition(currentStatus, status)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Invalid reservation status transition");
        }

        RestaurantTable assignedTable = reservation.getRestaurantTable();

        boolean isActivating =
                !ReservationStatus.CANCELLED.name().equals(status.name());

        if (assignedTable != null && isActivating) {
            tableRepository.findByIdForUpdate(assignedTable.getId())
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.NOT_FOUND, "Table not found"));

            LocalTime newStart = reservation.getReservationTime();
            LocalTime newEnd = newStart.plusHours(2);

            List<Reservation> existingReservations =
                    reservationRepository
                            .findByRestaurantTable_IdAndReservationDateAndStatusNotAndIdNot(
                                    assignedTable.getId(),
                                    reservation.getReservationDate(),
                                    ReservationStatus.CANCELLED.name(),
                                    id
                            );

            boolean alreadyBooked = existingReservations.stream()
                    .anyMatch(other -> {
                        LocalTime existingStart = other.getReservationTime();
                        LocalTime existingEnd = existingStart.plusHours(2);

                        return newStart.isBefore(existingEnd)
                                && existingStart.isBefore(newEnd);
                    });

            if (alreadyBooked) {
                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Cannot update status. This table is already booked during this time.");
            }
        }

        reservation.setStatus(status.name());

        return reservationRepository.save(reservation);
    }

    static boolean isValidStatusTransition(
            String currentStatus,
            ReservationStatus newStatus) {
        if (ReservationStatus.CANCELLED.name().equals(currentStatus)) {
            return ReservationStatus.CANCELLED.equals(newStatus);
        }
        if (ReservationStatus.CONFIRMED.name().equals(currentStatus)) {
            return ReservationStatus.CONFIRMED.equals(newStatus)
                    || ReservationStatus.CANCELLED.equals(newStatus);
        }
        return ReservationStatus.PENDING.name().equals(currentStatus)
                && (ReservationStatus.PENDING.equals(newStatus)
                || ReservationStatus.CONFIRMED.equals(newStatus)
                || ReservationStatus.CANCELLED.equals(newStatus));
    }

    @PutMapping("/{id}/table/{tableId}")
    @Transactional
    public Reservation assignTable(
            @PathVariable Long id,
            @PathVariable Long tableId) {

        Reservation reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Reservation not found"));

        RestaurantTable table = tableRepository.findByIdForUpdate(tableId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Table not found"));

        if (!table.isActive()) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Table is inactive");
        }

        if (table.getCapacity() < reservation.getGuests()) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Table capacity is insufficient");
        }

        if (ReservationStatus.CANCELLED.name().equals(reservation.getStatus())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Cannot assign a table to a cancelled reservation");
        }

        LocalTime newStart = reservation.getReservationTime();
        LocalTime newEnd = newStart.plusHours(2);

        List<Reservation> existingReservations =
                reservationRepository
                        .findByRestaurantTable_IdAndReservationDateAndStatusNotAndIdNot(
                                tableId,
                                reservation.getReservationDate(),
                                ReservationStatus.CANCELLED.name(),
                                id
                        );

        boolean alreadyBooked = existingReservations.stream()
                .anyMatch(other -> {
                    LocalTime existingStart = other.getReservationTime();
                    LocalTime existingEnd = existingStart.plusHours(2);

                    return newStart.isBefore(existingEnd)
                            && existingStart.isBefore(newEnd);
                });

        if (alreadyBooked) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Table is already assigned during this reservation time");
        }

        reservation.setRestaurantTable(table);
        return reservationRepository.save(reservation);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteReservation(@PathVariable Long id) {

        Reservation reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Reservation not found"));

        reservationRepository.delete(reservation);
    }
}