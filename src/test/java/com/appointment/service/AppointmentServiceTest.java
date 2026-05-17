package com.appointment.service;

import com.appointment.dto.AppointmentResponse;
import com.appointment.dto.BookingRequest;
import com.appointment.entity.Appointment;
import com.appointment.entity.Role;
import com.appointment.entity.Slot;
import com.appointment.entity.User;
import com.appointment.exception.SlotAlreadyBookedException;
import com.appointment.repository.AppointmentRepository;
import com.appointment.repository.SlotRepository;
import com.appointment.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AppointmentServiceTest {

    @Mock
    private AppointmentRepository appointmentRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private SlotRepository slotRepository;

    @InjectMocks
    private AppointmentService appointmentService;

    private User user;
    private Slot slot;
    private BookingRequest request;

    @BeforeEach
    void setUp() {
        user = new User("Test User", "test@example.com", "pass", Role.USER);
        user.setId(1L);

        slot = new Slot(LocalDateTime.now().plusDays(1), LocalDateTime.now().plusDays(1).plusHours(1));
        slot.setId(1L);

        request = new BookingRequest();
        request.setUserId(1L);
        request.setSlotId(1L);
    }

    @Test
    void testBookAppointment_Success() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(slotRepository.findById(1L)).thenReturn(Optional.of(slot));
        when(slotRepository.markSlotAsBooked(1L)).thenReturn(1); // Won the race

        Appointment savedAppointment = new Appointment(user, slot);
        savedAppointment.setId(1L);
        when(appointmentRepository.save(any(Appointment.class))).thenReturn(savedAppointment);

        AppointmentResponse response = appointmentService.bookAppointment(request);

        assertNotNull(response);
        assertEquals(1L, response.getAppointmentId());
        verify(slotRepository).markSlotAsBooked(1L);
        verify(appointmentRepository).save(any(Appointment.class));
    }

    @Test
    void testBookAppointment_DoubleBookingPrevention() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(slotRepository.findById(1L)).thenReturn(Optional.of(slot));
        when(slotRepository.markSlotAsBooked(1L)).thenReturn(0); // Lost the race

        assertThrows(SlotAlreadyBookedException.class, () -> appointmentService.bookAppointment(request));

        verify(slotRepository).markSlotAsBooked(1L);
        verify(appointmentRepository, never()).save(any(Appointment.class));
    }
}
