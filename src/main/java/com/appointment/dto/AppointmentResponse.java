package com.appointment.dto;

import com.appointment.entity.Appointment;

import java.time.LocalDateTime;

public class AppointmentResponse {
    private Long appointmentId;
    private Long userId;
    private String userName;
    private Long slotId;
    private LocalDateTime slotStartTime;
    private LocalDateTime slotEndTime;
    private String status;

    public AppointmentResponse(Appointment appointment) {
        this.appointmentId = appointment.getId();
        this.userId = appointment.getUser().getId();
        this.userName = appointment.getUser().getName();
        this.slotId = appointment.getSlot().getId();
        this.slotStartTime = appointment.getSlot().getStartTime();
        this.slotEndTime = appointment.getSlot().getEndTime();
        this.status = appointment.getStatus().name();
    }

    public Long getAppointmentId() { return appointmentId; }
    public Long getUserId() { return userId; }
    public String getUserName() { return userName; }
    public Long getSlotId() { return slotId; }
    public LocalDateTime getSlotStartTime() { return slotStartTime; }
    public LocalDateTime getSlotEndTime() { return slotEndTime; }
    public String getStatus() { return status; }
}
