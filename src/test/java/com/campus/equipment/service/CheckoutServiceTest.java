package com.campus.equipment.service;

import com.campus.equipment.config.RoleLimitConfig;
import com.campus.equipment.exception.InvalidOperationException;
import com.campus.equipment.exception.ResourceNotFoundException;
import com.campus.equipment.exception.UnauthorizedActionException;
import com.campus.equipment.model.Checkout;
import com.campus.equipment.model.CheckoutStatus;
import com.campus.equipment.model.Equipment;
import com.campus.equipment.model.EquipmentStatus;
import com.campus.equipment.model.Faculty;
import com.campus.equipment.model.Reservation;
import com.campus.equipment.model.ReservationStatus;
import com.campus.equipment.model.Staff;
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
class CheckoutServiceTest {

    @Mock
    private ICheckoutRepository checkoutRepository;

    @Mock
    private IEquipmentRepository equipmentRepository;

    @Mock
    private IUserRepository userRepository;

    @Mock
    private IReservationRepository reservationRepository;

    @Mock
    private INotificationService notificationService;

    private CheckoutService checkoutService;
    private Student student;
    private Faculty faculty;
    private Staff staff;

    @BeforeEach
    void setUp() {
        RoleLimitConfig limitConfig = new RoleLimitConfig(3, 5);
        checkoutService = new CheckoutService(
                checkoutRepository,
                equipmentRepository,
                userRepository,
                reservationRepository,
                notificationService,
                limitConfig);
        student = new Student(1L, "Alex Student", "alex@oakland.edu");
        faculty = new Faculty(2L, "Dr. Patel", "patel@oakland.edu");
        staff = new Staff(3L, "Jordan Staff", "jordan@oakland.edu");
    }

    @Test
    void checkoutEquipment_walkInAvailableCamera_sets3DayDueDateAndNotifies() {
        // Arrange
        Equipment camera = new Equipment(101L, "Canon EOS R50", "CAMERA", EquipmentStatus.AVAILABLE);
        when(userRepository.findById(3L)).thenReturn(Optional.of(staff));
        when(userRepository.findById(1L)).thenReturn(Optional.of(student));
        when(equipmentRepository.findById(101L)).thenReturn(Optional.of(camera));
        when(reservationRepository.findActiveByEquipment(101L)).thenReturn(Optional.empty());
        when(checkoutRepository.countActiveByUser(1L)).thenReturn(1);
        when(reservationRepository.countActiveByUser(1L)).thenReturn(0);
        when(checkoutRepository.save(any(Checkout.class))).thenAnswer(inv -> {
            Checkout c = inv.getArgument(0);
            c.setId(30L);
            return c;
        });

        // Act
        Checkout result = checkoutService.checkoutEquipment(3L, 1L, 101L);

        // Assert
        assertEquals(30L, result.getId());
        assertEquals(CheckoutStatus.ACTIVE, result.getStatus());
        assertEquals(LocalDate.now().plusDays(3), result.getDueDate());
        assertEquals(EquipmentStatus.CHECKED_OUT, camera.getStatus());
        verify(equipmentRepository).save(camera);
        verify(checkoutRepository).save(any(Checkout.class));
        verify(notificationService).sendNotification(eq(student), contains("Checkout confirmed"));
    }

    @Test
    void checkoutEquipment_reservedBySameUser_completesReservationAndUsesLaptopDueDate() {
        // Arrange
        Equipment laptop = new Equipment(102L, "ThinkPad X1", "LAPTOP", EquipmentStatus.RESERVED);
        Reservation activeRes = new Reservation(10L, student, laptop, LocalDate.now());
        when(userRepository.findById(3L)).thenReturn(Optional.of(staff));
        when(userRepository.findById(1L)).thenReturn(Optional.of(student));
        when(equipmentRepository.findById(102L)).thenReturn(Optional.of(laptop));
        when(reservationRepository.findActiveByEquipment(102L)).thenReturn(Optional.of(activeRes));
        when(checkoutRepository.save(any(Checkout.class))).thenAnswer(inv -> inv.getArgument(0));

        // Act
        Checkout result = checkoutService.checkoutEquipment(3L, 1L, 102L);

        // Assert
        assertEquals(ReservationStatus.COMPLETED, activeRes.getStatus());
        assertEquals(LocalDate.now().plusDays(14), result.getDueDate());
        assertEquals(EquipmentStatus.CHECKED_OUT, laptop.getStatus());
        verify(reservationRepository).save(activeRes);
        verify(checkoutRepository, never()).countActiveByUser(any());
        verify(notificationService).sendNotification(eq(student), contains("ThinkPad X1"));
    }

    @Test
    void checkoutEquipment_otherType_usesDefault7DayDueDate() {
        // Arrange
        Equipment tripod = new Equipment(105L, "Studio Tripod", "ACCESSORY", EquipmentStatus.AVAILABLE);
        when(userRepository.findById(3L)).thenReturn(Optional.of(staff));
        when(userRepository.findById(2L)).thenReturn(Optional.of(faculty));
        when(equipmentRepository.findById(105L)).thenReturn(Optional.of(tripod));
        when(reservationRepository.findActiveByEquipment(105L)).thenReturn(Optional.empty());
        when(checkoutRepository.countActiveByUser(2L)).thenReturn(0);
        when(reservationRepository.countActiveByUser(2L)).thenReturn(0);
        when(checkoutRepository.save(any(Checkout.class))).thenAnswer(inv -> inv.getArgument(0));

        // Act
        Checkout result = checkoutService.checkoutEquipment(3L, 2L, 105L);

        // Assert
        assertEquals(LocalDate.now().plusDays(7), result.getDueDate());
        verify(checkoutRepository).save(any(Checkout.class));
    }

    @Test
    void checkoutEquipment_nonStaffOrFacultyInitiator_throwsUnauthorized() {
        // Arrange
        when(userRepository.findById(2L)).thenReturn(Optional.of(faculty));
        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(UnauthorizedActionException.class,
                () -> checkoutService.checkoutEquipment(2L, 1L, 101L));
        assertThrows(UnauthorizedActionException.class,
                () -> checkoutService.checkoutEquipment(99L, 1L, 101L));
        verify(checkoutRepository, never()).save(any());
    }

    @Test
    void checkoutEquipment_walkInAtRoleLimit_throwsInvalidOperation() {
        // Arrange
        Equipment projector = new Equipment(103L, "Epson 4K", "PROJECTOR", EquipmentStatus.AVAILABLE);
        when(userRepository.findById(3L)).thenReturn(Optional.of(staff));
        when(userRepository.findById(1L)).thenReturn(Optional.of(student));
        when(equipmentRepository.findById(103L)).thenReturn(Optional.of(projector));
        when(reservationRepository.findActiveByEquipment(103L)).thenReturn(Optional.empty());
        when(checkoutRepository.countActiveByUser(1L)).thenReturn(2);
        when(reservationRepository.countActiveByUser(1L)).thenReturn(1);

        // Act & Assert
        assertThrows(InvalidOperationException.class,
                () -> checkoutService.checkoutEquipment(3L, 1L, 103L));
        assertEquals(EquipmentStatus.AVAILABLE, projector.getStatus());
        verify(checkoutRepository, never()).save(any());
    }

    @Test
    void checkoutEquipment_inMaintenanceOrReservedByAnotherUser_throwsInvalidOperation() {
        // Arrange
        Equipment broken = new Equipment(104L, "Broken Mic", "AUDIO", EquipmentStatus.MAINTENANCE);
        Equipment reservedOther = new Equipment(106L, "Canon R50", "CAMERA", EquipmentStatus.RESERVED);
        Reservation otherRes = new Reservation(15L, faculty, reservedOther, LocalDate.now());
        when(userRepository.findById(3L)).thenReturn(Optional.of(staff));
        when(userRepository.findById(1L)).thenReturn(Optional.of(student));
        when(equipmentRepository.findById(104L)).thenReturn(Optional.of(broken));
        when(equipmentRepository.findById(106L)).thenReturn(Optional.of(reservedOther));
        when(reservationRepository.findActiveByEquipment(104L)).thenReturn(Optional.empty());
        when(reservationRepository.findActiveByEquipment(106L)).thenReturn(Optional.of(otherRes));

        // Act & Assert
        assertThrows(InvalidOperationException.class,
                () -> checkoutService.checkoutEquipment(3L, 1L, 104L));
        assertThrows(InvalidOperationException.class,
                () -> checkoutService.checkoutEquipment(3L, 1L, 106L));
        verify(checkoutRepository, never()).save(any());
    }

    @Test
    void checkoutEquipment_missingUserOrEquipment_throwsNotFound() {
        // Arrange
        when(userRepository.findById(3L)).thenReturn(Optional.of(staff));
        when(userRepository.findById(88L)).thenReturn(Optional.empty());
        when(userRepository.findById(1L)).thenReturn(Optional.of(student));
        when(equipmentRepository.findById(888L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(ResourceNotFoundException.class,
                () -> checkoutService.checkoutEquipment(3L, 88L, 101L));
        assertThrows(ResourceNotFoundException.class,
                () -> checkoutService.checkoutEquipment(3L, 1L, 888L));
    }

    @Test
    void returnEquipment_activeCheckout_marksReturnedAndRestoresAvailable() {
        // Arrange
        Equipment camera = new Equipment(101L, "Canon EOS R50", "CAMERA", EquipmentStatus.CHECKED_OUT);
        Checkout active = new Checkout(20L, student, camera, LocalDate.now().minusDays(2), LocalDate.now().plusDays(1));
        when(userRepository.findById(3L)).thenReturn(Optional.of(staff));
        when(checkoutRepository.findById(20L)).thenReturn(Optional.of(active));
        when(checkoutRepository.save(active)).thenReturn(active);

        // Act
        Checkout result = checkoutService.returnEquipment(3L, 20L);

        // Assert
        assertEquals(CheckoutStatus.RETURNED, result.getStatus());
        assertEquals(EquipmentStatus.AVAILABLE, camera.getStatus());
        verify(checkoutRepository).save(active);
        verify(equipmentRepository).save(camera);
    }

    @Test
    void returnEquipment_alreadyReturnedOrMissing_throwsExpectedException() {
        // Arrange
        Equipment camera = new Equipment(101L, "Canon EOS R50", "CAMERA", EquipmentStatus.AVAILABLE);
        Checkout returned = new Checkout(21L, student, camera, LocalDate.now().minusDays(3), LocalDate.now());
        returned.markReturned();
        when(userRepository.findById(3L)).thenReturn(Optional.of(staff));
        when(checkoutRepository.findById(21L)).thenReturn(Optional.of(returned));
        when(checkoutRepository.findById(404L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(InvalidOperationException.class,
                () -> checkoutService.returnEquipment(3L, 21L));
        assertThrows(ResourceNotFoundException.class,
                () -> checkoutService.returnEquipment(3L, 404L));
        verify(equipmentRepository, never()).save(any());
    }

    @Test
    void getUserCheckouts_existingAndMissingUser_returnsListOrThrowsNotFound() {
        // Arrange
        Equipment camera = new Equipment(101L, "Canon EOS R50", "CAMERA", EquipmentStatus.CHECKED_OUT);
        Checkout active = new Checkout(22L, student, camera, LocalDate.now(), LocalDate.now().plusDays(3));
        when(userRepository.findById(1L)).thenReturn(Optional.of(student));
        when(userRepository.findById(99L)).thenReturn(Optional.empty());
        when(checkoutRepository.findActiveByUser(1L)).thenReturn(List.of(active));

        // Act & Assert
        assertEquals(1, checkoutService.getUserCheckouts(1L).size());
        assertThrows(ResourceNotFoundException.class, () -> checkoutService.getUserCheckouts(99L));
    }
}
