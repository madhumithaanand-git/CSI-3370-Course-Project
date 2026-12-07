package com.campus.equipment.model;

import java.time.LocalDate;

public class Reservation {

    private Long id;
    private User user;
    private Equipment equipment;
    private LocalDate reservationDate;
    private ReservationStatus status;

    public Reservation(Long id, User user, Equipment equipment, LocalDate reservationDate) {
        this.id = id;
        this.user = user;
        this.equipment = equipment;
        this.reservationDate = reservationDate;
        this.status = ReservationStatus.ACTIVE;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public User getUser() {
        return user;
    }

    public Equipment getEquipment() {
        return equipment;
    }

    public LocalDate getReservationDate() {
        return reservationDate;
    }

    public ReservationStatus getStatus() {
        return status;
    }

    public boolean isActive() {
        return this.status == ReservationStatus.ACTIVE;
    }

    public void cancel() {
        this.status = ReservationStatus.CANCELLED;
    }

    public void complete() {
        this.status = ReservationStatus.COMPLETED;
    }
}
