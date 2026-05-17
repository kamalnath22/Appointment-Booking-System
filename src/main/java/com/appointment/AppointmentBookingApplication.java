package com.appointment;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/*
 * =========================================================================================
 * SCALABILITY & MICROSERVICES ARCHITECTURE (Future Upgrade Path)
 * =========================================================================================
 * As the system grows, this monolithic application can be split into microservices:
 * 
 * 1. User Service: 
 *    - Manages User registration, profile, and roles.
 *    - Handles JWT authentication and issues tokens.
 *    - DB: Own database containing the `users` table.
 * 
 * 2. Slot Service:
 *    - Admin-facing service to manage available time slots.
 *    - Can scale independently during high traffic admin operations.
 *    - DB: Own database containing the `slots` table.
 * 
 * 3. Booking Service:
 *    - Handles high-volume appointment bookings.
 *    - Integrates with User and Slot services via REST or Kafka.
 *    - DB: Contains the `appointments` table with references to user_id and slot_id.
 *    - Event-Driven Architecture: Can use Kafka to handle concurrency gracefully.
 * =========================================================================================
 */
@SpringBootApplication
public class AppointmentBookingApplication {
    public static void main(String[] args) {
        SpringApplication.run(AppointmentBookingApplication.class, args);
    }
}
