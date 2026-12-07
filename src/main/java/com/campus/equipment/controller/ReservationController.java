package com.campus.equipment.controller;

import com.campus.equipment.model.Reservation;
import com.campus.equipment.service.ReservationService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/reservations")
public class ReservationController {

    private final ReservationService reservationService;

    public record ReservationRequest(Long userId, Long equipmentId) {
    }

    public ReservationController(ReservationService reservationService) {
        this.reservationService = reservationService;
    }

    @PostMapping
    public ResponseEntity<Reservation> reserveEquipment(@RequestBody ReservationRequest request) {
        Reservation created = reservationService.reserveEquipment(request.userId(), request.equipmentId());
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Reservation> getReservationById(@PathVariable Long id) {
        return ResponseEntity.ok(reservationService.getReservationById(id));
    }

    @GetMapping
    public ResponseEntity<List<Reservation>> getUserReservations(@RequestParam Long userId) {
        return ResponseEntity.ok(reservationService.getUserReservations(userId));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> cancelReservation(@RequestParam Long userId, @PathVariable Long id) {
        reservationService.cancelReservation(userId, id);
        return ResponseEntity.noContent().build();
    }
}
