package com.example.booking_service.dto;

import java.math.BigDecimal;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ResponseLapanganDto {
    private String namaLapangan;
    private String jenisOlahraga;
    private BigDecimal hargaPerJam;
    private String deskripsi;
    private Boolean statusAktif;
}