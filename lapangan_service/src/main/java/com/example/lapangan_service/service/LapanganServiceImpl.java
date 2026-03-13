package com.example.lapangan_service.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.lapangan_service.dto.RequestLapanganDto;
import com.example.lapangan_service.dto.ResponseLapanganDto;
import com.example.lapangan_service.models.Lapangan;
import com.example.lapangan_service.repositories.LapanganRepository;

@Service
public class LapanganServiceImpl implements LapanganService {

    @Autowired
    private LapanganRepository lapanganRepository;

    @Override
    public ResponseLapanganDto createLapangan(RequestLapanganDto requestLapanganDto) throws Exception {

        Lapangan save = lapanganRepository.save(
                requestLapanganDtoToLapangan(requestLapanganDto));

        return lapanganToResponseLapanganDto(save);
    }

    @Override
    public List<ResponseLapanganDto> getAllLapangan() throws Exception {

        List<Lapangan> lapangans = lapanganRepository.findAll();

        if (lapangans.isEmpty()) {
            throw new Exception("Lapangan not found");
        }

        return lapangans.stream()
                .map(this::lapanganToResponseLapanganDto)
                .toList();
    }

    @Override
    public void deleteLapangan(Long idLapangan) throws Exception {

        Lapangan lapangan = lapanganRepository.findById(idLapangan)
                .orElseThrow(() -> new Exception("Lapangan not found"));

        lapanganRepository.delete(lapangan);
    }

    @Override
    public void editLapangan(Long idLapangan, RequestLapanganDto requestLapanganDto) throws Exception {

        Lapangan lapangan = lapanganRepository.findById(idLapangan)
                .orElseThrow(() -> new Exception("Lapangan not found"));

        lapangan.setNamaLapangan(requestLapanganDto.getNamaLapangan());
        lapangan.setJenisOlahraga(requestLapanganDto.getJenisOlahraga());
        lapangan.setHargaPerJam(requestLapanganDto.getHargaPerJam());
        lapangan.setDeskripsi(requestLapanganDto.getDeskripsi());
        lapangan.setStatusAktif(requestLapanganDto.getStatusAktif());

        lapanganRepository.save(lapangan);
    }

    @Override
    public ResponseLapanganDto getLapnganById(Long idLapangan) throws Exception {

        Lapangan lapangan = lapanganRepository.findById(idLapangan)
                .orElseThrow(() -> new Exception("Lapangan not found"));

        return lapanganToResponseLapanganDto(lapangan);
    }

    private ResponseLapanganDto lapanganToResponseLapanganDto(Lapangan lapangan) {

        return ResponseLapanganDto.builder()
                .namaLapangan(lapangan.getNamaLapangan())
                .jenisOlahraga(lapangan.getJenisOlahraga())
                .hargaPerJam(lapangan.getHargaPerJam())
                .deskripsi(lapangan.getDeskripsi())
                .statusAktif(lapangan.getStatusAktif())
                .build();
    }

    private Lapangan requestLapanganDtoToLapangan(RequestLapanganDto requestLapanganDto) {
        return Lapangan.builder()
                .namaLapangan(requestLapanganDto.getNamaLapangan())
                .jenisOlahraga(requestLapanganDto.getJenisOlahraga())
                .hargaPerJam(requestLapanganDto.getHargaPerJam())
                .deskripsi(requestLapanganDto.getDeskripsi())
                .statusAktif(true)
                .build();
    }
}