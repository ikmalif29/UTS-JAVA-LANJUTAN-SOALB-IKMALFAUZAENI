package com.example.booking_service.repositories;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.booking_service.models.Booking;

@Repository
public interface BookingRepository extends JpaRepository<Booking, Long> {
    boolean existsByIdLapanganAndTanggalBookingAndJamMulaiLessThanAndJamSelesaiGreaterThan(
            Long idLapangan,
            LocalDate tanggalBooking,
            Integer jamSelesai,
            Integer jamMulai);
    List<Booking> findByTanggalBookingAndJamMulai(
            LocalDate tanggalBooking,
            Integer jamMulai);

    List<Booking> findByTanggalBookingAndJamMulaiAndReminderSent(
            LocalDate tanggalBooking,
            Integer jamMulai,
            Boolean reminderSent);
}