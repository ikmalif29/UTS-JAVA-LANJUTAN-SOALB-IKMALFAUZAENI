package com.example.lapangan_service.models;

import java.math.BigDecimal;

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
@Table(name = "lapangan")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Lapangan {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_lapangan")
    private Long idLapangan;

    @Column(name = "nama_lapangan", nullable = false)
    private String namaLapangan;

    @Column(name = "jenis_olahraga", nullable = false)
    private String jenisOlahraga;

    @Column(name = "harga_per_jam", nullable = false)
    private BigDecimal hargaPerJam;

    @Column(name = "deskripsi")
    private String deskripsi;

    @Column(name = "status_aktif")
    private Boolean statusAktif;
}