package com.campus.equipment.model;

public class Equipment {

    private Long id;
    private String name;
    private String type;
    private EquipmentStatus status;

    public Equipment() {
        this.status = EquipmentStatus.AVAILABLE;
    }

    public Equipment(Long id, String name, String type, EquipmentStatus status) {
        this.id = id;
        this.name = name;
        this.type = type;
        this.status = status != null ? status : EquipmentStatus.AVAILABLE;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public EquipmentStatus getStatus() {
        return status;
    }

    public void setStatus(EquipmentStatus status) {
        this.status = status;
    }

    public boolean isAvailable() {
        return this.status == EquipmentStatus.AVAILABLE;
    }

    public void updateDetails(String name, String type) {
        if (name != null && !name.isBlank()) {
            this.name = name;
        }
        if (type != null && !type.isBlank()) {
            this.type = type;
        }
    }
}
