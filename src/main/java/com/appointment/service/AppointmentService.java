package com.appointment.service;

import com.appointment.dto.AppointmentResponse;
import com.appointment.dto.BookingRequest;
import com.appointment.entity.Appointment;
import com.appointment.entity.Slot;
import com.appointment.entity.User;
import com.appointment.exception.ResourceNotFoundException;
import com.appointment.exception.SlotAlreadyBookedException;
import com.appointment.repository.AppointmentRepository;
import com.appointment.repository.SlotRepository;
import com.appointment.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AppointmentService {

    private static final Logger log = LoggerFactory.getLogger(AppointmentService.class);

    private final AppointmentRepository appointmentRepository;
    private final UserRepository userRepository;
    private final SlotRepository slotRepository;

    public AppointmentService(AppointmentRepository appointmentRepository,
                               UserRepository userRepository,
                               SlotRepository slotRepository) {
        this.appointmentRepository = appointmentRepository;
        this.userRepository = userRepository;
        this.slotRepository = slotRepository;
    }

    // ============================================================
    // ⭐ CORE METHOD — Concurrency-safe appointment booking
    // ============================================================
    @Transactional
    public AppointmentResponse bookAppointment(BookingRequest request) {
        log.debug("Booking attempt: userId={}, slotId={}", request.getUserId(), request.getSlotId());

        // Step 1: Validate user exists
        User user = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "User not found with id: " + request.getUserId()));

        // Step 2: Validate slot exists
        Slot slot = slotRepository.findById(request.getSlotId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Slot not found with id: " + request.getSlotId()));

        // Step 2.5: Enforce Business Rule -> 1 Active Appointment Per User!
        if (!appointmentRepository.findByUserIdAndStatus(user.getId(), Appointment.AppointmentStatus.BOOKED).isEmpty()) {
            throw new IllegalStateException("You already have an active booked appointment! Please cancel it before booking another.");
        }

        // Step 3: ⭐ THE ATOMIC UPDATE — prevents double booking
        //
        // This runs:  UPDATE slots SET available = false
        //             WHERE id = ? AND available = true
        //
        // updateCount = 1  → we won the race, slot is ours
        // updateCount = 0  → someone else already booked it → throw exception
        //
        // Why is this safe? The database processes this as ONE atomic operation.
        // No two threads can both see "available = true" and both update it to false.
        // The DB's row-level locking guarantees only one UPDATE succeeds.
        int updateCount = slotRepository.markSlotAsBooked(request.getSlotId());

        if (updateCount == 0) {
            log.warn("Double booking detected for slotId={}", request.getSlotId());
            throw new SlotAlreadyBookedException(
                    "Slot " + request.getSlotId() + " is already booked. Please choose another slot.");
        }

        // Step 4: Create and save the appointment record
        Appointment appointment = new Appointment(user, slot);
        Appointment saved = appointmentRepository.save(appointment);

        log.info("Appointment booked: id={}, userId={}, slotId={}", 
                  saved.getId(), user.getId(), slot.getId());

        return new AppointmentResponse(saved);
    }

    // ============================================================
    // Cancel appointment — free up the slot again
    // ============================================================
    @Transactional
    public void cancelAppointment(Long appointmentId) {
        log.debug("Cancellation request for appointmentId={}", appointmentId);

        Appointment appointment = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Appointment not found with id: " + appointmentId));

        // Prevent double-cancel
        if (appointment.getStatus() == Appointment.AppointmentStatus.CANCELLED) {
            throw new IllegalStateException("Appointment is already cancelled");
        }

        // Mark appointment as cancelled
        appointment.setStatus(Appointment.AppointmentStatus.CANCELLED);
        appointmentRepository.save(appointment);

        // Free up the slot so others can book it
        slotRepository.markSlotAsAvailable(appointment.getSlot().getId());

        log.info("Appointment cancelled: id={}, slotId={} is now available again",
                  appointmentId, appointment.getSlot().getId());
    }
    // ============================================================
    // Pagination and Filtering methods
    // ============================================================
    @Transactional(readOnly = true)
    public org.springframework.data.domain.Page<AppointmentResponse> getUserAppointments(Long userId, int page, int size) {
        org.springframework.data.domain.Pageable pageable = org.springframework.data.domain.PageRequest.of(page, size, org.springframework.data.domain.Sort.by("id").descending());
        return appointmentRepository.findByUserId(userId, pageable)
                .map(AppointmentResponse::new);
    }

    @Transactional(readOnly = true)
    public org.springframework.data.domain.Page<AppointmentResponse> getAllAppointments(java.time.LocalDate date, int page, int size) {
        org.springframework.data.domain.Pageable pageable = org.springframework.data.domain.PageRequest.of(page, size, org.springframework.data.domain.Sort.by("id").descending());
        if (date != null) {
            java.time.LocalDateTime start = date.atStartOfDay();
            java.time.LocalDateTime end = start.plusDays(1);
            return appointmentRepository.findByDate(start, end, pageable).map(AppointmentResponse::new);
        }
        return appointmentRepository.findAll(pageable).map(AppointmentResponse::new);
    }
}
