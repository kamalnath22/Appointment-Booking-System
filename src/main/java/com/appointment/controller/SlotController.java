package com.appointment.controller;

import com.appointment.dto.SlotRequest;
import com.appointment.dto.SlotResponse;
import com.appointment.service.SlotService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/slots")
public class SlotController {

    private final SlotService slotService;

    public SlotController(SlotService slotService) {
        this.slotService = slotService;
    }

    // POST /slots — Admin creates a new slot
    @PostMapping
    public ResponseEntity<SlotResponse> createSlot(@Valid @RequestBody SlotRequest request) {
        SlotResponse response = slotService.createSlot(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // GET /slots?page=0&size=10 — View available slots with pagination
    @GetMapping
    public ResponseEntity<Page<SlotResponse>> getAvailableSlots(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(slotService.getAvailableSlots(page, size));
    }
}
