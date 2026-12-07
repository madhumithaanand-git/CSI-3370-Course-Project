package com.campus.equipment.repository;

import com.campus.equipment.model.Reservation;
import java.util.List;
import java.util.Optional;

public interface IReservationRepository {
    Optional<Reservation> findById(Long reservationId);

    List<Reservation> findActiveByUser(Long userId);

    Optional<Reservation> findActiveByEquipment(Long equipmentId);

    int countActiveByUser(Long userId);

    Reservation save(Reservation reservation);
}
