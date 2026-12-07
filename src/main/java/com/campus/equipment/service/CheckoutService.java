package com.campus.equipment.service;

import com.campus.equipment.config.RoleLimitConfig;
import com.campus.equipment.exception.InvalidOperationException;
import com.campus.equipment.exception.ResourceNotFoundException;
import com.campus.equipment.exception.UnauthorizedActionException;
import com.campus.equipment.model.Checkout;
import com.campus.equipment.model.Equipment;
import com.campus.equipment.model.EquipmentStatus;
import com.campus.equipment.model.Reservation;
import com.campus.equipment.model.Role;
import com.campus.equipment.model.User;
import com.campus.equipment.repository.ICheckoutRepository;
import com.campus.equipment.repository.IEquipmentRepository;
import com.campus.equipment.repository.IReservationRepository;
import com.campus.equipment.repository.IUserRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
public class CheckoutService {

    private final ICheckoutRepository checkoutRepository;
    private final IEquipmentRepository equipmentRepository;
    private final IUserRepository userRepository;
    private final IReservationRepository reservationRepository;
    private final INotificationService notificationService;
    private final RoleLimitConfig roleLimitConfig;

    public CheckoutService(
            ICheckoutRepository checkoutRepository,
            IEquipmentRepository equipmentRepository,
            IUserRepository userRepository,
            IReservationRepository reservationRepository,
            INotificationService notificationService,
            RoleLimitConfig roleLimitConfig) {
        this.checkoutRepository = checkoutRepository;
        this.equipmentRepository = equipmentRepository;
        this.userRepository = userRepository;
        this.reservationRepository = reservationRepository;
        this.notificationService = notificationService;
        this.roleLimitConfig = roleLimitConfig;
    }

    public Checkout checkoutEquipment(Long staffId, Long userId, Long equipmentId) {
        verifyStaff(staffId);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with ID: " + userId));
        Equipment equipment = equipmentRepository.findById(equipmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Equipment not found with ID: " + equipmentId));

        Optional<Reservation> activeReservation = reservationRepository.findActiveByEquipment(equipmentId);

        if (equipment.getStatus() == EquipmentStatus.RESERVED
                && activeReservation.isPresent()
                && activeReservation.get().getUser() != null
                && activeReservation.get().getUser().getId().equals(userId)) {
            Reservation reservation = activeReservation.get();
            reservation.complete();
            reservationRepository.save(reservation);
        } else if (equipment.isAvailable()) {
            int activeCount = checkoutRepository.countActiveByUser(userId)
                    + reservationRepository.countActiveByUser(userId);
            int maxLimit = roleLimitConfig.getMaxActiveLimit(user.getRole());

            if (activeCount >= maxLimit) {
                throw new InvalidOperationException(
                        "User " + userId + " has reached the maximum active limit of " + maxLimit + " for role " + user.getRole() + ".");
            }
        } else {
            throw new InvalidOperationException(
                    "Equipment " + equipmentId + " is not eligible for checkout (status: " + equipment.getStatus() + ").");
        }

        LocalDate checkoutDate = LocalDate.now();
        LocalDate dueDate = calculateDueDate(equipment);

        equipment.setStatus(EquipmentStatus.CHECKED_OUT);
        equipmentRepository.save(equipment);

        Checkout checkout = new Checkout(null, user, equipment, checkoutDate, dueDate);
        Checkout saved = checkoutRepository.save(checkout);

        notificationService.sendNotification(
                user,
                "Checkout confirmed for " + equipment.getName() + " (ID: " + equipment.getId() + "). Due back by " + dueDate + ".");

        return saved;
    }

    public Checkout returnEquipment(Long staffId, Long checkoutId) {
        verifyStaff(staffId);

        Checkout checkout = checkoutRepository.findById(checkoutId)
                .orElseThrow(() -> new ResourceNotFoundException("Checkout not found with ID: " + checkoutId));

        if (!checkout.isActive()) {
            throw new InvalidOperationException("Checkout " + checkoutId + " has already been returned.");
        }

        checkout.markReturned();
        Checkout saved = checkoutRepository.save(checkout);

        Equipment equipment = checkout.getEquipment();
        equipment.setStatus(EquipmentStatus.AVAILABLE);
        equipmentRepository.save(equipment);

        return saved;
    }

    public List<Checkout> getUserCheckouts(Long userId) {
        userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with ID: " + userId));
        return checkoutRepository.findActiveByUser(userId);
    }

    private LocalDate calculateDueDate(Equipment equipment) {
        String type = equipment.getType() != null ? equipment.getType().trim().toUpperCase() : "";
        int days;
        if ("CAMERA".equals(type) || "PROJECTOR".equals(type)) {
            days = 3;
        } else if ("LAPTOP".equals(type)) {
            days = 14;
        } else {
            days = 7;
        }
        return LocalDate.now().plusDays(days);
    }

    private void verifyStaff(Long staffId) {
        User staff = userRepository.findById(staffId).orElse(null);
        if (staff == null || staff.getRole() != Role.STAFF) {
            throw new UnauthorizedActionException("Only authorized staff members can process checkouts and returns.");
        }
    }
}
