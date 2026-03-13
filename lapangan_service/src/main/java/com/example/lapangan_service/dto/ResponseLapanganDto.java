package com.example.lapangan_service.dto;

import java.math.BigDecimal;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ResponseLapanganDto {
    private String namaLapangan;
    private String jenisOlahraga;
    private BigDecimal hargaPerJam;
    private String deskripsi;
    private Boolean statusAktif;
}