package com.campus.equipment.repository;

import com.campus.equipment.model.Equipment;
import java.util.List;
import java.util.Optional;

public interface IEquipmentRepository {
    Optional<Equipment> findById(Long equipmentId);

    List<Equipment> findAll();

    Equipment save(Equipment equipment);
}
