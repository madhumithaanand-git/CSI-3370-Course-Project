package com.campus.equipment.service;

import com.campus.equipment.exception.ResourceNotFoundException;
import com.campus.equipment.exception.UnauthorizedActionException;
import com.campus.equipment.model.Equipment;
import com.campus.equipment.model.EquipmentStatus;
import com.campus.equipment.model.Role;
import com.campus.equipment.model.User;
import com.campus.equipment.repository.IEquipmentRepository;
import com.campus.equipment.repository.IUserRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class EquipmentService {

    private final IEquipmentRepository equipmentRepository;
    private final IUserRepository userRepository;

    public EquipmentService(IEquipmentRepository equipmentRepository, IUserRepository userRepository) {
        this.equipmentRepository = equipmentRepository;
        this.userRepository = userRepository;
    }

    public Equipment addEquipment(Long staffId, Equipment equipment) {
        verifyStaff(staffId);

        if (equipment == null || equipment.getName() == null || equipment.getName().isBlank()) {
            throw new IllegalArgumentException("Equipment name is required.");
        }
        if (equipment.getType() == null || equipment.getType().isBlank()) {
            throw new IllegalArgumentException("Equipment type is required.");
        }

        equipment.setStatus(EquipmentStatus.AVAILABLE);
        return equipmentRepository.save(equipment);
    }

    public Equipment updateEquipment(Long staffId, Long id, Equipment updated) {
        verifyStaff(staffId);

        if (updated == null) {
            throw new IllegalArgumentException("Updated equipment details are required.");
        }

        Equipment existing = equipmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Equipment not found with ID: " + id));

        existing.updateDetails(updated.getName(), updated.getType());
        if (updated.getStatus() != null) {
            existing.setStatus(updated.getStatus());
        }

        return equipmentRepository.save(existing);
    }

    public Equipment getEquipmentById(Long id) {
        return equipmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Equipment not found with ID: " + id));
    }

    public List<Equipment> searchEquipment(String type) {
        List<Equipment> allEquipment = equipmentRepository.findAll();
        if (type == null || type.isBlank()) {
            return allEquipment;
        }
        String filter = type.trim();
        return allEquipment.stream()
                .filter(e -> e.getType() != null && e.getType().equalsIgnoreCase(filter))
                .toList();
    }

    public boolean isAvailable(Long id) {
        return getEquipmentById(id).isAvailable();
    }

    private void verifyStaff(Long staffId) {
        User staff = userRepository.findById(staffId).orElse(null);
        if (staff == null || staff.getRole() != Role.STAFF) {
            throw new UnauthorizedActionException("Only authorized staff members can manage equipment.");
        }
    }
}
