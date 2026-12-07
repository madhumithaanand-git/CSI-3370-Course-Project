package com.campus.equipment.controller;

import com.campus.equipment.model.Checkout;
import com.campus.equipment.service.CheckoutService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/checkouts")
public class CheckoutController {

    private final CheckoutService checkoutService;

    public record CheckoutRequest(Long staffId, Long userId, Long equipmentId) {
    }

    public CheckoutController(CheckoutService checkoutService) {
        this.checkoutService = checkoutService;
    }

    @PostMapping
    public ResponseEntity<Checkout> checkoutEquipment(@RequestBody CheckoutRequest request) {
        Checkout created = checkoutService.checkoutEquipment(
                request.staffId(), request.userId(), request.equipmentId());
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/{id}/return")
    public ResponseEntity<Checkout> returnEquipment(@RequestParam Long staffId, @PathVariable Long id) {
        return ResponseEntity.ok(checkoutService.returnEquipment(staffId, id));
    }

    @GetMapping
    public ResponseEntity<List<Checkout>> getUserCheckouts(@RequestParam Long userId) {
        return ResponseEntity.ok(checkoutService.getUserCheckouts(userId));
    }
}
