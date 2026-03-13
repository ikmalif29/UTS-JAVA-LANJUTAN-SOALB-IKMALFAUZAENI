package com.example.booking_service.models;

import java.time.LocalDate;
import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "booking")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Booking {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_booking")
    private Long idBooking;

    @Column(name = "email_booking", nullable = false)
    private String emailBooking;

    @Column(name = "id_lapangan", nullable = false)
    private Long idLapangan;

    @Column(name = "tanggal_booking", nullable = false)
    private LocalDate tanggalBooking;

    @Column(name = "jam_mulai", nullable = false)
    private Integer jamMulai;

    @Column(name = "jam_selesai", nullable = false)
    private Integer jamSelesai;

    @Column(name = "status_booking")
    private String statusBooking;

    @Column(name = "reminder_sent")
    private Boolean reminderSent;
    
    @Column(name = "created_at")
    private LocalDateTime createdAt;
}