package com.campus.equipment.model;

import java.time.LocalDate;

public class Checkout {

    private Long id;
    private User user;
    private Equipment equipment;
    private LocalDate checkoutDate;
    private LocalDate dueDate;
    private CheckoutStatus status;

    public Checkout(Long id, User user, Equipment equipment, LocalDate checkoutDate, LocalDate dueDate) {
        this.id = id;
        this.user = user;
        this.equipment = equipment;
        this.checkoutDate = checkoutDate;
        this.dueDate = dueDate;
        this.status = CheckoutStatus.ACTIVE;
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

    public LocalDate getCheckoutDate() {
        return checkoutDate;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public CheckoutStatus getStatus() {
        return status;
    }

    public boolean isActive() {
        return this.status == CheckoutStatus.ACTIVE;
    }

    public void markReturned() {
        this.status = CheckoutStatus.RETURNED;
    }
}
