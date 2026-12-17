package com.velora.backend.repository;

import com.velora.backend.entity.Reservation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {

    boolean existsByRestaurantTable_Id(Long tableId);

    boolean existsByRestaurantTable_IdAndReservationDateAndReservationTimeAndStatusNotAndIdNot(
            Long tableId,
            LocalDate date,
            LocalTime time,
            String status,
            Long reservationId
    );

    List<Reservation> findByRestaurantTable_IdAndReservationDateAndStatusNotAndIdNot(
            Long tableId,
            LocalDate date,
            String status,
            Long reservationId
    );

    List<Reservation> findByRestaurantTable_Id(Long tableId);
}
