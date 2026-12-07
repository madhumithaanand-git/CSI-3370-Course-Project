package com.campus.equipment.repository;

import com.campus.equipment.model.Reservation;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Repository
public class DatabaseReservationRepository implements IReservationRepository {

    private final Map<Long, Reservation> reservations = new ConcurrentHashMap<>();
    private final AtomicLong idGenerator = new AtomicLong(1L);

    @Override
    public Optional<Reservation> findById(Long reservationId) {
        if (reservationId == null) {
            return Optional.empty();
        }
        return Optional.ofNullable(reservations.get(reservationId));
    }

    @Override
    public List<Reservation> findActiveByUser(Long userId) {
        if (userId == null) {
            return List.of();
        }
        return reservations.values().stream()
                .filter(r -> r.isActive() && r.getUser() != null && userId.equals(r.getUser().getId()))
                .toList();
    }

    @Override
    public Optional<Reservation> findActiveByEquipment(Long equipmentId) {
        if (equipmentId == null) {
            return Optional.empty();
        }
        return reservations.values().stream()
                .filter(r -> r.isActive() && r.getEquipment() != null && equipmentId.equals(r.getEquipment().getId()))
                .findFirst();
    }

    @Override
    public int countActiveByUser(Long userId) {
        return findActiveByUser(userId).size();
    }

    @Override
    public Reservation save(Reservation reservation) {
        if (reservation.getId() == null) {
            reservation.setId(idGenerator.getAndIncrement());
        }
        reservations.put(reservation.getId(), reservation);
        return reservation;
    }
}
