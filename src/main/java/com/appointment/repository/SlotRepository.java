package com.appointment.repository;

import com.appointment.entity.Slot;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface SlotRepository extends JpaRepository<Slot, Long> {

    // Paginated list of available slots only
    Page<Slot> findByAvailableTrue(Pageable pageable);

    // ⭐⭐ THE STAR OF THE SHOW — Atomic update to prevent double booking ⭐⭐
    //
    // This single SQL statement does TWO things atomically:
    //   1. Checks if the slot is still available (available = true)
    //   2. Marks it as unavailable (SET available = false)
    //
    // The database executes this as ONE indivisible operation.
    // If two threads race here simultaneously, only ONE will get updateCount = 1.
    // The other gets updateCount = 0 → we throw "Slot already booked".
    //
    // This is safer than: fetch slot → check available → save slot
    // (that approach has a race condition window between fetch and save)
    @Modifying
    @Query("UPDATE Slot s SET s.available = false WHERE s.id = :slotId AND s.available = true")
    int markSlotAsBooked(@Param("slotId") Long slotId);

    // Revert slot to available when appointment is cancelled
    @Modifying
    @Query("UPDATE Slot s SET s.available = true WHERE s.id = :slotId")
    void markSlotAsAvailable(@Param("slotId") Long slotId);
}
