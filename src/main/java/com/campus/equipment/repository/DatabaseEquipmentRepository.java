package com.campus.equipment.repository;

import com.campus.equipment.model.Equipment;
import com.campus.equipment.model.EquipmentStatus;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Repository
public class DatabaseEquipmentRepository implements IEquipmentRepository {

    private final Map<Long, Equipment> equipmentStore = new ConcurrentHashMap<>();
    private final AtomicLong idGenerator = new AtomicLong(105L);

    public DatabaseEquipmentRepository() {
        equipmentStore.put(101L, new Equipment(101L, "Canon EOS R50", "CAMERA", EquipmentStatus.AVAILABLE));
        equipmentStore.put(102L, new Equipment(102L, "Dell XPS 15", "LAPTOP", EquipmentStatus.MAINTENANCE));
        equipmentStore.put(103L, new Equipment(103L, "Epson PowerLite Projector", "PROJECTOR", EquipmentStatus.AVAILABLE));
        equipmentStore.put(104L, new Equipment(104L, "MacBook Pro 14", "LAPTOP", EquipmentStatus.AVAILABLE));
    }

    @Override
    public Optional<Equipment> findById(Long equipmentId) {
        if (equipmentId == null) {
            return Optional.empty();
        }
        return Optional.ofNullable(equipmentStore.get(equipmentId));
    }

    @Override
    public List<Equipment> findAll() {
        return new ArrayList<>(equipmentStore.values());
    }

    @Override
    public Equipment save(Equipment equipment) {
        if (equipment.getId() == null) {
            equipment.setId(idGenerator.getAndIncrement());
        }
        equipmentStore.put(equipment.getId(), equipment);
        return equipment;
    }
}
