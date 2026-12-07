package com.campus.equipment.model;

import com.campus.equipment.config.RoleLimitConfig;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DomainModelTest {

    @Test
    void userSubclassesAssignExpectedRolesAndFields() {
        // Arrange & Act
        User student = new Student(1L, "Alex", "alex@oakland.edu");
        User faculty = new Faculty(2L, "Dr. Patel", "patel@oakland.edu");
        User staff = new Staff(3L, "Jordan", "jordan@oakland.edu");

        // Assert
        assertEquals(1L, student.getId());
        assertEquals("Alex", student.getName());
        assertEquals("alex@oakland.edu", student.getEmail());
        assertEquals(Role.STUDENT, student.getRole());
        assertEquals(Role.FACULTY, faculty.getRole());
        assertEquals(Role.STAFF, staff.getRole());
    }

    @Test
    void roleLimitConfigReturnsConfiguredLimitPerRole() {
        // Arrange
        RoleLimitConfig config = new RoleLimitConfig(3, 5);

        // Act & Assert
        assertEquals(3, config.getStudentLimit());
        assertEquals(5, config.getFacultyLimit());
        assertEquals(3, config.getMaxActiveLimit(Role.STUDENT));
        assertEquals(5, config.getMaxActiveLimit(Role.FACULTY));
        assertEquals(Integer.MAX_VALUE, config.getMaxActiveLimit(Role.STAFF));
    }

    @Test
    void equipmentAvailabilityAndDetailUpdatesWorkAsExpected() {
        // Arrange
        Equipment camera = new Equipment(101L, "Canon R50", "CAMERA", null);
        Equipment defaultItem = new Equipment();

        // Act
        defaultItem.setId(102L);
        defaultItem.setName("Dell XPS");
        defaultItem.setType("LAPTOP");
        camera.updateDetails("Canon R50 Kit", "   ");
        camera.updateDetails(null, "VIDEO");
        camera.setStatus(EquipmentStatus.MAINTENANCE);

        // Assert
        assertTrue(defaultItem.isAvailable());
        assertEquals(102L, defaultItem.getId());
        assertEquals("Dell XPS", defaultItem.getName());
        assertEquals("LAPTOP", defaultItem.getType());
        assertEquals("Canon R50 Kit", camera.getName());
        assertEquals("VIDEO", camera.getType());
        assertFalse(camera.isAvailable());
        assertEquals(EquipmentStatus.MAINTENANCE, camera.getStatus());
    }

    @Test
    void reservationLifecycleTransitionsFromActiveToCancelledOrCompleted() {
        // Arrange
        User student = new Student(1L, "Alex", "alex@oakland.edu");
        Equipment laptop = new Equipment(102L, "ThinkPad", "LAPTOP", EquipmentStatus.RESERVED);
        LocalDate today = LocalDate.of(2026, 12, 7);
        Reservation res = new Reservation(null, student, laptop, today);

        // Act
        res.setId(10L);
        boolean activeInitially = res.isActive();
        res.cancel();
        ReservationStatus afterCancel = res.getStatus();
        res.complete();

        // Assert
        assertEquals(10L, res.getId());
        assertEquals(student, res.getUser());
        assertEquals(laptop, res.getEquipment());
        assertEquals(today, res.getReservationDate());
        assertTrue(activeInitially);
        assertEquals(ReservationStatus.CANCELLED, afterCancel);
        assertEquals(ReservationStatus.COMPLETED, res.getStatus());
        assertFalse(res.isActive());
    }

    @Test
    void checkoutLifecycleTracksDatesAndReturnStatus() {
        // Arrange
        User faculty = new Faculty(2L, "Dr. Patel", "patel@oakland.edu");
        Equipment projector = new Equipment(103L, "Epson 4K", "PROJECTOR", EquipmentStatus.CHECKED_OUT);
        LocalDate checkoutDate = LocalDate.of(2026, 12, 7);
        LocalDate dueDate = checkoutDate.plusDays(3);
        Checkout checkout = new Checkout(null, faculty, projector, checkoutDate, dueDate);

        // Act
        checkout.setId(20L);
        boolean activeBeforeReturn = checkout.isActive();
        checkout.markReturned();

        // Assert
        assertEquals(20L, checkout.getId());
        assertEquals(faculty, checkout.getUser());
        assertEquals(projector, checkout.getEquipment());
        assertEquals(checkoutDate, checkout.getCheckoutDate());
        assertEquals(dueDate, checkout.getDueDate());
        assertTrue(activeBeforeReturn);
        assertFalse(checkout.isActive());
        assertEquals(CheckoutStatus.RETURNED, checkout.getStatus());
    }
}
