package com.example.lapangan_service.service;

import java.util.List;

import com.example.lapangan_service.dto.RequestLapanganDto;
import com.example.lapangan_service.dto.ResponseLapanganDto;

public interface LapanganService {
    ResponseLapanganDto createLapangan(RequestLapanganDto requestLapanganDto) throws Exception;
    List<ResponseLapanganDto> getAllLapangan() throws Exception;
    ResponseLapanganDto getLapnganById(Long idLapangan) throws Exception;
    void editLapangan(Long idLapangan, RequestLapanganDto requestLapanganDto) throws Exception;
    void deleteLapangan(Long idLapangan) throws Exception;    
}
