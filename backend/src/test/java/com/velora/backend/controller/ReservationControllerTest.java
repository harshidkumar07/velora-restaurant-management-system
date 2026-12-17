package com.velora.backend.controller;

import com.velora.backend.entity.Reservation;
import com.velora.backend.entity.RestaurantTable;
import com.velora.backend.enums.ReservationStatus;
import com.velora.backend.repository.ReservationRepository;
import com.velora.backend.repository.RestaurantTableRepository;
import com.velora.backend.service.RateLimitService;
import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class ReservationControllerTest {

    @Test
    void acceptsReservationStartBoundaries() {
        assertDoesNotThrow(() ->
                ReservationController.validateReservationTime(LocalTime.of(11, 0)));
        assertDoesNotThrow(() ->
                ReservationController.validateReservationTime(LocalTime.of(13, 0)));
        assertDoesNotThrow(() ->
                ReservationController.validateReservationTime(LocalTime.of(19, 0)));
        assertDoesNotThrow(() ->
                ReservationController.validateReservationTime(LocalTime.of(21, 0)));
    }

    @Test
    void rejectsReservationStartsOutsideDiningWindows() {
        assertThrows(ResponseStatusException.class, () ->
                ReservationController.validateReservationTime(LocalTime.of(10, 59)));
        assertThrows(ResponseStatusException.class, () ->
                ReservationController.validateReservationTime(LocalTime.of(13, 1)));
        assertThrows(ResponseStatusException.class, () ->
                ReservationController.validateReservationTime(LocalTime.of(18, 59)));
        assertThrows(ResponseStatusException.class, () ->
                ReservationController.validateReservationTime(LocalTime.of(21, 1)));
    }

    @Test
    void allowsOnlyValidStatusTransitions() {
        assertTrue(ReservationController.isValidStatusTransition(
                "PENDING", ReservationStatus.CONFIRMED));
        assertTrue(ReservationController.isValidStatusTransition(
                "CONFIRMED", ReservationStatus.CANCELLED));
        assertFalse(ReservationController.isValidStatusTransition(
                "CANCELLED", ReservationStatus.CONFIRMED));
    }

    @Test
    void rejectsPastDatesAndPastTimes() {
        assertThrows(ResponseStatusException.class, () ->
                ReservationController.validateReservationDateTime(
                        LocalDate.now().minusDays(1), LocalTime.of(12, 0)));

        LocalTime pastTime = LocalTime.now().minusMinutes(1);
        assertThrows(ResponseStatusException.class, () ->
                ReservationController.validateReservationDateTime(
                        LocalDate.now(), pastTime));
    }

    @Test
    void rejectsTableAssignmentWithInsufficientCapacity() {
        Reservation reservation = reservation(
                1L, LocalDate.now().plusDays(1), LocalTime.of(12, 0), 6);

        ReservationRepository reservationRepository = mock(ReservationRepository.class);
        RestaurantTableRepository tableRepository = mock(RestaurantTableRepository.class);
        RestaurantTable table = table(2L, 4, true);

        when(reservationRepository.findById(1L)).thenReturn(Optional.of(reservation));
        when(tableRepository.findByIdForUpdate(2L)).thenReturn(Optional.of(table));

        ReservationController testController = new ReservationController(
                reservationRepository, tableRepository, mock(RateLimitService.class));

        assertThrows(ResponseStatusException.class, () ->
                testController.assignTable(1L, 2L));
    }

    @Test
    void rejectsOverlappingTableAssignment() {
        ReservationRepository reservationRepository = mock(ReservationRepository.class);
        RestaurantTableRepository tableRepository = mock(RestaurantTableRepository.class);
        RestaurantTable table = table(2L, 8, true);
        Reservation reservation = reservation(
                1L, LocalDate.now().plusDays(1), LocalTime.of(12, 0), 4);
        Reservation existing = reservation(
                3L, LocalDate.now().plusDays(1), LocalTime.of(13, 0), 2);
        existing.setRestaurantTable(table);

        when(reservationRepository.findById(1L)).thenReturn(Optional.of(reservation));
        when(tableRepository.findByIdForUpdate(2L)).thenReturn(Optional.of(table));
        when(reservationRepository
                .findByRestaurantTable_IdAndReservationDateAndStatusNotAndIdNot(
                        2L, reservation.getReservationDate(), "CANCELLED", 1L))
                .thenReturn(List.of(existing));

        ReservationController controller = new ReservationController(
                reservationRepository, tableRepository, mock(RateLimitService.class));

        assertThrows(ResponseStatusException.class, () ->
                controller.assignTable(1L, 2L));
    }

    private Reservation reservation(
            Long id,
            LocalDate date,
            LocalTime time,
            int guests) {
        Reservation reservation = new Reservation();
        reservation.setBookingReference("VEL-" + id);
        reservation.setReservationDate(date);
        reservation.setReservationTime(time);
        reservation.setGuests(guests);
        reservation.setStatus("PENDING");
        try {
            java.lang.reflect.Field idField = Reservation.class.getDeclaredField("id");
            idField.setAccessible(true);
            idField.set(reservation, id);
        } catch (ReflectiveOperationException exception) {
            throw new AssertionError(exception);
        }
        return reservation;
    }

    private RestaurantTable table(Long id, int capacity, boolean active) {
        RestaurantTable table = new RestaurantTable();
        table.setTableNumber("T-" + id);
        table.setCapacity(capacity);
        table.setSeatingArea("Main");
        table.setActive(active);
        try {
            java.lang.reflect.Field idField = RestaurantTable.class.getDeclaredField("id");
            idField.setAccessible(true);
            idField.set(table, id);
        } catch (ReflectiveOperationException exception) {
            throw new AssertionError(exception);
        }
        return table;
    }
}
