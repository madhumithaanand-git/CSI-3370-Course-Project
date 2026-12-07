package com.campus.equipment.repository;

import com.campus.equipment.model.Checkout;
import java.util.List;
import java.util.Optional;

public interface ICheckoutRepository {
    Optional<Checkout> findById(Long checkoutId);

    List<Checkout> findActiveByUser(Long userId);

    int countActiveByUser(Long userId);

    Checkout save(Checkout checkout);
}
