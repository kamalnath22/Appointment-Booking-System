package com.appointment.service;

import com.appointment.dto.SlotRequest;
import com.appointment.dto.SlotResponse;
import com.appointment.entity.Slot;
import com.appointment.repository.SlotRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SlotService {

    private static final Logger log = LoggerFactory.getLogger(SlotService.class);

    private final SlotRepository slotRepository;

    public SlotService(SlotRepository slotRepository) {
        this.slotRepository = slotRepository;
    }

    // Admin: create a new slot
    @Transactional
    public SlotResponse createSlot(SlotRequest request) {
        if (request.getEndTime().isBefore(request.getStartTime())) {
            throw new IllegalStateException("End time cannot be before start time");
        }

        Slot slot = new Slot(request.getStartTime(), request.getEndTime());
        Slot saved = slotRepository.save(slot);

        log.info("Slot created: id={}, startTime={}", saved.getId(), saved.getStartTime());
        return new SlotResponse(saved);
    }

    // Public: view available slots with pagination
    @Transactional(readOnly = true)
    public Page<SlotResponse> getAvailableSlots(int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("startTime").ascending());
        return slotRepository.findByAvailableTrue(pageable)
                .map(SlotResponse::new);
    }
    // Admin: delete slot
    @Transactional
    public void deleteSlot(Long id) {
        Slot slot = slotRepository.findById(id).orElseThrow(() -> new IllegalStateException("Slot not found"));
        if (!slot.isAvailable()) {
            throw new IllegalStateException("Cannot delete a booked slot");
        }
        slotRepository.delete(slot);
        log.info("Slot deleted: id={}", id);
    }
}
