package com.appointment.repository;

import com.appointment.entity.Appointment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface AppointmentRepository extends JpaRepository<Appointment, Long> {

    // Fetch all active bookings for a user
    List<Appointment> findByUserIdAndStatus(Long userId, Appointment.AppointmentStatus status);

    Page<Appointment> findByUserId(Long userId, Pageable pageable);

    @Query("SELECT a FROM Appointment a WHERE a.slot.startTime >= :start AND a.slot.startTime < :end")
    Page<Appointment> findByDate(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end, Pageable pageable);
}
