package com.campus.equipment.service;

import com.campus.equipment.config.RoleLimitConfig;
import com.campus.equipment.exception.InvalidOperationException;
import com.campus.equipment.exception.ResourceNotFoundException;
import com.campus.equipment.exception.UnauthorizedActionException;
import com.campus.equipment.model.Equipment;
import com.campus.equipment.model.EquipmentStatus;
import com.campus.equipment.model.Reservation;
import com.campus.equipment.model.User;
import com.campus.equipment.repository.ICheckoutRepository;
import com.campus.equipment.repository.IEquipmentRepository;
import com.campus.equipment.repository.IReservationRepository;
import com.campus.equipment.repository.IUserRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class ReservationService {

    private final IReservationRepository reservationRepository;
    private final IEquipmentRepository equipmentRepository;
    private final IUserRepository userRepository;
    private final ICheckoutRepository checkoutRepository;
    private final INotificationService notificationService;
    private final RoleLimitConfig roleLimitConfig;

    public ReservationService(
            IReservationRepository reservationRepository,
            IEquipmentRepository equipmentRepository,
            IUserRepository userRepository,
            ICheckoutRepository checkoutRepository,
            INotificationService notificationService,
            RoleLimitConfig roleLimitConfig) {
        this.reservationRepository = reservationRepository;
        this.equipmentRepository = equipmentRepository;
        this.userRepository = userRepository;
        this.checkoutRepository = checkoutRepository;
        this.notificationService = notificationService;
        this.roleLimitConfig = roleLimitConfig;
    }

    public Reservation reserveEquipment(Long userId, Long equipmentId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with ID: " + userId));
        Equipment equipment = equipmentRepository.findById(equipmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Equipment not found with ID: " + equipmentId));

        if (!equipment.isAvailable()) {
            throw new InvalidOperationException(
                    "Equipment " + equipmentId + " is currently unavailable for reservation (status: " + equipment.getStatus() + ").");
        }

        int activeCount = checkoutRepository.countActiveByUser(userId)
                + reservationRepository.countActiveByUser(userId);
        int maxLimit = roleLimitConfig.getMaxActiveLimit(user.getRole());

        if (activeCount >= maxLimit) {
            throw new InvalidOperationException(
                    "User " + userId + " has reached the maximum active limit of " + maxLimit + " for role " + user.getRole() + ".");
        }

        equipment.setStatus(EquipmentStatus.RESERVED);
        equipmentRepository.save(equipment);

        Reservation reservation = new Reservation(null, user, equipment, LocalDate.now());
        Reservation saved = reservationRepository.save(reservation);

        notificationService.sendNotification(
                user,
                "Reservation confirmed for " + equipment.getName() + " (ID: " + equipment.getId() + ").");

        return saved;
    }

    public void cancelReservation(Long userId, Long reservationId) {
        Reservation reservation = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation not found with ID: " + reservationId));

        if (reservation.getUser() == null || !reservation.getUser().getId().equals(userId)) {
            throw new UnauthorizedActionException("You can only cancel your own reservations.");
        }

        if (!reservation.isActive()) {
            throw new InvalidOperationException("Reservation " + reservationId + " is no longer active.");
        }

        reservation.cancel();
        reservationRepository.save(reservation);

        Equipment equipment = reservation.getEquipment();
        equipment.setStatus(EquipmentStatus.AVAILABLE);
        equipmentRepository.save(equipment);
    }

    public Reservation getReservationById(Long reservationId) {
        return reservationRepository.findById(reservationId)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation not found with ID: " + reservationId));
    }

    public List<Reservation> getUserReservations(Long userId) {
        userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with ID: " + userId));
        return reservationRepository.findActiveByUser(userId);
    }
}
