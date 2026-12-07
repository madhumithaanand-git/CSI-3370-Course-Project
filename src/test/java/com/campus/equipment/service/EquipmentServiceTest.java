package com.campus.equipment.service;

import com.campus.equipment.exception.ResourceNotFoundException;
import com.campus.equipment.exception.UnauthorizedActionException;
import com.campus.equipment.model.Equipment;
import com.campus.equipment.model.EquipmentStatus;
import com.campus.equipment.model.Staff;
import com.campus.equipment.model.Student;
import com.campus.equipment.repository.IEquipmentRepository;
import com.campus.equipment.repository.IUserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EquipmentServiceTest {

    @Mock
    private IEquipmentRepository equipmentRepository;

    @Mock
    private IUserRepository userRepository;

    private EquipmentService equipmentService;
    private Staff staffUser;
    private Student studentUser;

    @BeforeEach
    void setUp() {
        equipmentService = new EquipmentService(equipmentRepository, userRepository);
        staffUser = new Staff(3L, "Jordan Staff", "jordan@oakland.edu");
        studentUser = new Student(1L, "Alex Student", "alex@oakland.edu");
    }

    @Test
    void addEquipment_validStaffAndPayload_setsAvailableAndSaves() {
        // Arrange
        Equipment incoming = new Equipment(null, "Sony A7", "CAMERA", EquipmentStatus.MAINTENANCE);
        Equipment saved = new Equipment(105L, "Sony A7", "CAMERA", EquipmentStatus.AVAILABLE);
        when(userRepository.findById(3L)).thenReturn(Optional.of(staffUser));
        when(equipmentRepository.save(incoming)).thenReturn(saved);

        // Act
        Equipment result = equipmentService.addEquipment(3L, incoming);

        // Assert
        assertEquals(105L, result.getId());
        assertEquals(EquipmentStatus.AVAILABLE, incoming.getStatus());
        verify(equipmentRepository).save(incoming);
    }

    @Test
    void addEquipment_unauthorizedUser_throwsUnauthorized() {
        // Arrange
        Equipment incoming = new Equipment(null, "Sony A7", "CAMERA", EquipmentStatus.AVAILABLE);
        when(userRepository.findById(1L)).thenReturn(Optional.of(studentUser));

        // Act & Assert
        assertThrows(UnauthorizedActionException.class,
                () -> equipmentService.addEquipment(1L, incoming));
        verify(equipmentRepository, never()).save(any());
    }

    @Test
    void addEquipment_missingStaffId_throwsUnauthorized() {
        // Arrange
        Equipment incoming = new Equipment(null, "Sony A7", "CAMERA", EquipmentStatus.AVAILABLE);
        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(UnauthorizedActionException.class,
                () -> equipmentService.addEquipment(99L, incoming));
        verify(equipmentRepository, never()).save(any());
    }

    @Test
    void addEquipment_missingNameOrType_throwsIllegalArgument() {
        // Arrange
        when(userRepository.findById(3L)).thenReturn(Optional.of(staffUser));
        Equipment blankName = new Equipment(null, "   ", "CAMERA", EquipmentStatus.AVAILABLE);
        Equipment blankType = new Equipment(null, "Sony A7", "", EquipmentStatus.AVAILABLE);

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> equipmentService.addEquipment(3L, null));
        assertThrows(IllegalArgumentException.class, () -> equipmentService.addEquipment(3L, blankName));
        assertThrows(IllegalArgumentException.class, () -> equipmentService.addEquipment(3L, blankType));
        verify(equipmentRepository, never()).save(any());
    }

    @Test
    void updateEquipment_validStaff_updatesDetailsAndMaintenanceStatus() {
        // Arrange
        Equipment existing = new Equipment(101L, "Canon R50", "CAMERA", EquipmentStatus.AVAILABLE);
        Equipment patch = new Equipment(null, "Canon R50 Pro", "VIDEO", EquipmentStatus.MAINTENANCE);
        when(userRepository.findById(3L)).thenReturn(Optional.of(staffUser));
        when(equipmentRepository.findById(101L)).thenReturn(Optional.of(existing));
        when(equipmentRepository.save(existing)).thenReturn(existing);

        // Act
        Equipment result = equipmentService.updateEquipment(3L, 101L, patch);

        // Assert
        assertEquals("Canon R50 Pro", result.getName());
        assertEquals("VIDEO", result.getType());
        assertEquals(EquipmentStatus.MAINTENANCE, result.getStatus());
        verify(equipmentRepository).save(existing);
    }

    @Test
    void updateEquipment_nonExistentEquipment_throwsNotFound() {
        // Arrange
        Equipment patch = new Equipment(null, "Updated", "CAMERA", EquipmentStatus.AVAILABLE);
        when(userRepository.findById(3L)).thenReturn(Optional.of(staffUser));
        when(equipmentRepository.findById(404L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(ResourceNotFoundException.class,
                () -> equipmentService.updateEquipment(3L, 404L, patch));
        verify(equipmentRepository, never()).save(any());
    }

    @Test
    void updateEquipment_nullPayload_throwsIllegalArgument() {
        // Arrange
        when(userRepository.findById(3L)).thenReturn(Optional.of(staffUser));

        // Act & Assert
        assertThrows(IllegalArgumentException.class,
                () -> equipmentService.updateEquipment(3L, 101L, null));
        verify(equipmentRepository, never()).save(any());
    }

    @Test
    void searchEquipment_withTypeFilterAndBlankFilter_filtersCaseInsensitively() {
        // Arrange
        Equipment cam = new Equipment(101L, "Canon R50", "CAMERA", EquipmentStatus.AVAILABLE);
        Equipment laptop = new Equipment(102L, "MacBook Pro", "LAPTOP", EquipmentStatus.AVAILABLE);
        when(equipmentRepository.findAll()).thenReturn(List.of(cam, laptop));

        // Act
        List<Equipment> cameras = equipmentService.searchEquipment(" camera ");
        List<Equipment> all = equipmentService.searchEquipment(null);
        List<Equipment> none = equipmentService.searchEquipment("PROJECTOR");

        // Assert
        assertEquals(1, cameras.size());
        assertEquals(101L, cameras.get(0).getId());
        assertEquals(2, all.size());
        assertTrue(none.isEmpty());
    }

    @Test
    void isAvailable_andGetEquipmentById_handleFoundAndMissingItems() {
        // Arrange
        Equipment available = new Equipment(101L, "Canon R50", "CAMERA", EquipmentStatus.AVAILABLE);
        Equipment checkedOut = new Equipment(102L, "MacBook Pro", "LAPTOP", EquipmentStatus.CHECKED_OUT);
        when(equipmentRepository.findById(101L)).thenReturn(Optional.of(available));
        when(equipmentRepository.findById(102L)).thenReturn(Optional.of(checkedOut));
        when(equipmentRepository.findById(999L)).thenReturn(Optional.empty());

        // Act & Assert
        assertTrue(equipmentService.isAvailable(101L));
        assertFalse(equipmentService.isAvailable(102L));
        assertEquals("Canon R50", equipmentService.getEquipmentById(101L).getName());
        assertThrows(ResourceNotFoundException.class, () -> equipmentService.getEquipmentById(999L));
    }
}
