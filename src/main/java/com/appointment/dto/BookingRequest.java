package com.appointment.dto;

import jakarta.validation.constraints.NotNull;

public class BookingRequest {

    private Long userId;

    @NotNull(message = "Slot ID is required")
    private Long slotId;

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public Long getSlotId() { return slotId; }
    public void setSlotId(Long slotId) { this.slotId = slotId; }
}
