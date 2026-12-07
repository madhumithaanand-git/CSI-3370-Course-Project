package com.campus.equipment.service;

import com.campus.equipment.config.RoleLimitConfig;
import com.campus.equipment.exception.InvalidOperationException;
import com.campus.equipment.exception.ResourceNotFoundException;
import com.campus.equipment.exception.UnauthorizedActionException;
import com.campus.equipment.model.Equipment;
import com.campus.equipment.model.EquipmentStatus;
import com.campus.equipment.model.Faculty;
import com.campus.equipment.model.Reservation;
import com.campus.equipment.model.ReservationStatus;
import com.campus.equipment.model.Student;
import com.campus.equipment.repository.ICheckoutRepository;
import com.campus.equipment.repository.IEquipmentRepository;
import com.campus.equipment.repository.IReservationRepository;
import com.campus.equipment.repository.IUserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ReservationServiceTest {

    @Mock
    private IReservationRepository reservationRepository;

    @Mock
    private IEquipmentRepository equipmentRepository;

    @Mock
    private IUserRepository userRepository;

    @Mock
    private ICheckoutRepository checkoutRepository;

    @Mock
    private INotificationService notificationService;

    private ReservationService reservationService;
    private Student student;
    private Faculty faculty;
    private Equipment camera;

    @BeforeEach
    void setUp() {
        RoleLimitConfig limitConfig = new RoleLimitConfig(3, 5);
        reservationService = new ReservationService(
                reservationRepository,
                equipmentRepository,
                userRepository,
                checkoutRepository,
                notificationService,
                limitConfig);
        student = new Student(1L, "Alex Student", "alex@oakland.edu");
        faculty = new Faculty(2L, "Dr. Patel", "patel@oakland.edu");
        camera = new Equipment(101L, "Canon EOS R50", "CAMERA", EquipmentStatus.AVAILABLE);
    }

    @Test
    void reserveEquipment_availableAndUnderLimit_createsReservationAndNotifies() {
        // Arrange
        when(userRepository.findById(1L)).thenReturn(Optional.of(student));
        when(equipmentRepository.findById(101L)).thenReturn(Optional.of(camera));
        when(checkoutRepository.countActiveByUser(1L)).thenReturn(1);
        when(reservationRepository.countActiveByUser(1L)).thenReturn(1);
        when(reservationRepository.save(any(Reservation.class))).thenAnswer(inv -> {
            Reservation r = inv.getArgument(0);
            r.setId(50L);
            return r;
        });

        // Act
        Reservation result = reservationService.reserveEquipment(1L, 101L);

        // Assert
        assertEquals(50L, result.getId());
        assertEquals(ReservationStatus.ACTIVE, result.getStatus());
        assertEquals(EquipmentStatus.RESERVED, camera.getStatus());
        verify(equipmentRepository).save(camera);
        verify(reservationRepository).save(any(Reservation.class));
        verify(notificationService).sendNotification(eq(student), contains("Canon EOS R50"));
    }

    @Test
    void reserveEquipment_facultyAllowedHigherLimitThanStudent() {
        // Arrange
        when(userRepository.findById(2L)).thenReturn(Optional.of(faculty));
        when(equipmentRepository.findById(101L)).thenReturn(Optional.of(camera));
        when(checkoutRepository.countActiveByUser(2L)).thenReturn(2);
        when(reservationRepository.countActiveByUser(2L)).thenReturn(2);
        when(reservationRepository.save(any(Reservation.class))).thenAnswer(inv -> inv.getArgument(0));

        // Act
        Reservation result = reservationService.reserveEquipment(2L, 101L);

        // Assert
        assertEquals(faculty, result.getUser());
        assertEquals(EquipmentStatus.RESERVED, camera.getStatus());
        verify(notificationService).sendNotification(eq(faculty), contains("Reservation confirmed"));
    }

    @Test
    void reserveEquipment_equipmentInMaintenance_throwsInvalidOperation() {
        // Arrange
        Equipment broken = new Equipment(104L, "Broken Mic", "AUDIO", EquipmentStatus.MAINTENANCE);
        when(userRepository.findById(1L)).thenReturn(Optional.of(student));
        when(equipmentRepository.findById(104L)).thenReturn(Optional.of(broken));

        // Act & Assert
        assertThrows(InvalidOperationException.class,
                () -> reservationService.reserveEquipment(1L, 104L));
        verify(reservationRepository, never()).save(any());
        verify(notificationService, never()).sendNotification(any(), any());
    }

    @Test
    void reserveEquipment_studentAtCombinedLimit_throwsInvalidOperation() {
        // Arrange
        when(userRepository.findById(1L)).thenReturn(Optional.of(student));
        when(equipmentRepository.findById(101L)).thenReturn(Optional.of(camera));
        when(checkoutRepository.countActiveByUser(1L)).thenReturn(2);
        when(reservationRepository.countActiveByUser(1L)).thenReturn(1);

        // Act & Assert
        assertThrows(InvalidOperationException.class,
                () -> reservationService.reserveEquipment(1L, 101L));
        assertEquals(EquipmentStatus.AVAILABLE, camera.getStatus());
        verify(reservationRepository, never()).save(any());
    }

    @Test
    void reserveEquipment_missingUserOrEquipment_throwsNotFound() {
        // Arrange
        when(userRepository.findById(99L)).thenReturn(Optional.empty());
        when(userRepository.findById(1L)).thenReturn(Optional.of(student));
        when(equipmentRepository.findById(999L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(ResourceNotFoundException.class,
                () -> reservationService.reserveEquipment(99L, 101L));
        assertThrows(ResourceNotFoundException.class,
                () -> reservationService.reserveEquipment(1L, 999L));
    }

    @Test
    void cancelReservation_activeOwnedReservation_cancelsAndRestoresAvailability() {
        // Arrange
        camera.setStatus(EquipmentStatus.RESERVED);
        Reservation existing = new Reservation(10L, student, camera, LocalDate.now());
        when(reservationRepository.findById(10L)).thenReturn(Optional.of(existing));

        // Act
        reservationService.cancelReservation(1L, 10L);

        // Assert
        assertEquals(ReservationStatus.CANCELLED, existing.getStatus());
        assertEquals(EquipmentStatus.AVAILABLE, camera.getStatus());
        verify(reservationRepository).save(existing);
        verify(equipmentRepository).save(camera);
    }

    @Test
    void cancelReservation_differentUser_throwsUnauthorized() {
        // Arrange
        camera.setStatus(EquipmentStatus.RESERVED);
        Reservation existing = new Reservation(10L, student, camera, LocalDate.now());
        when(reservationRepository.findById(10L)).thenReturn(Optional.of(existing));

        // Act & Assert
        assertThrows(UnauthorizedActionException.class,
                () -> reservationService.cancelReservation(2L, 10L));
        assertEquals(ReservationStatus.ACTIVE, existing.getStatus());
        verify(reservationRepository, never()).save(any());
    }

    @Test
    void cancelReservation_alreadyCompletedOrMissing_throwsExpectedException() {
        // Arrange
        Reservation completed = new Reservation(11L, student, camera, LocalDate.now());
        completed.complete();
        when(reservationRepository.findById(11L)).thenReturn(Optional.of(completed));
        when(reservationRepository.findById(404L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(InvalidOperationException.class,
                () -> reservationService.cancelReservation(1L, 11L));
        assertThrows(ResourceNotFoundException.class,
                () -> reservationService.cancelReservation(1L, 404L));
        verify(equipmentRepository, never()).save(any());
    }

    @Test
    void getReservationById_andGetUserReservations_returnRecordsOrThrowNotFound() {
        // Arrange
        Reservation active = new Reservation(12L, student, camera, LocalDate.now());
        when(reservationRepository.findById(12L)).thenReturn(Optional.of(active));
        when(reservationRepository.findById(999L)).thenReturn(Optional.empty());
        when(userRepository.findById(1L)).thenReturn(Optional.of(student));
        when(userRepository.findById(99L)).thenReturn(Optional.empty());
        when(reservationRepository.findActiveByUser(1L)).thenReturn(List.of(active));

        // Act & Assert
        assertEquals(12L, reservationService.getReservationById(12L).getId());
        assertThrows(ResourceNotFoundException.class, () -> reservationService.getReservationById(999L));
        assertEquals(1, reservationService.getUserReservations(1L).size());
        assertThrows(ResourceNotFoundException.class, () -> reservationService.getUserReservations(99L));
    }
}
