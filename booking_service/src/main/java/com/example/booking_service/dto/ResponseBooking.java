package com.example.booking_service.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ResponseBooking {
    private String email;
    private Long idLapangan;
    private Integer jamBooking;
    private String tanggalBooking;
    private Integer lamaBooking;
}
