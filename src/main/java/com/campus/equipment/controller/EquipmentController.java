package com.campus.equipment.controller;

import com.campus.equipment.model.Equipment;
import com.campus.equipment.service.EquipmentService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/equipment")
public class EquipmentController {

    private final EquipmentService equipmentService;

    public EquipmentController(EquipmentService equipmentService) {
        this.equipmentService = equipmentService;
    }

    @GetMapping
    public ResponseEntity<List<Equipment>> searchEquipment(@RequestParam(required = false) String type) {
        return ResponseEntity.ok(equipmentService.searchEquipment(type));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Equipment> getEquipmentById(@PathVariable Long id) {
        return ResponseEntity.ok(equipmentService.getEquipmentById(id));
    }

    @GetMapping("/{id}/availability")
    public ResponseEntity<Boolean> isAvailable(@PathVariable Long id) {
        return ResponseEntity.ok(equipmentService.isAvailable(id));
    }

    @PostMapping
    public ResponseEntity<Equipment> addEquipment(@RequestParam Long staffId, @RequestBody Equipment equip) {
        Equipment created = equipmentService.addEquipment(staffId, equip);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Equipment> updateEquipment(
            @RequestParam Long staffId,
            @PathVariable Long id,
            @RequestBody Equipment equip) {
        return ResponseEntity.ok(equipmentService.updateEquipment(staffId, id, equip));
    }
}
