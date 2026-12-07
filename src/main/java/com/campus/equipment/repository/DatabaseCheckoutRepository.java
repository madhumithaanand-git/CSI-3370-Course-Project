package com.campus.equipment.repository;

import com.campus.equipment.model.Checkout;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Repository
public class DatabaseCheckoutRepository implements ICheckoutRepository {

    private final Map<Long, Checkout> checkouts = new ConcurrentHashMap<>();
    private final AtomicLong idGenerator = new AtomicLong(1L);

    @Override
    public Optional<Checkout> findById(Long checkoutId) {
        if (checkoutId == null) {
            return Optional.empty();
        }
        return Optional.ofNullable(checkouts.get(checkoutId));
    }

    @Override
    public List<Checkout> findActiveByUser(Long userId) {
        if (userId == null) {
            return List.of();
        }
        return checkouts.values().stream()
                .filter(c -> c.isActive() && c.getUser() != null && userId.equals(c.getUser().getId()))
                .toList();
    }

    @Override
    public int countActiveByUser(Long userId) {
        return findActiveByUser(userId).size();
    }

    @Override
    public Checkout save(Checkout checkout) {
        if (checkout.getId() == null) {
            checkout.setId(idGenerator.getAndIncrement());
        }
        checkouts.put(checkout.getId(), checkout);
        return checkout;
    }
}
