package com.example.lapangan_service.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.lapangan_service.dto.RequestLapanganDto;
import com.example.lapangan_service.service.LapanganService;
import com.example.lapangan_service.utility.Message;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

@RestController
@RequestMapping("/lapangan")
public class LapanganController {
    @Autowired
    private LapanganService lapanganService;

    @GetMapping("/get-all-lapangan")
    public ResponseEntity<?> getAllLapangan() {
        try{
            return Message.getData("Success", lapanganService.getAllLapangan(), 200);
        }catch(Exception e){
            return Message.error(e.getMessage(), 500);
        }
    }

    @GetMapping("/get-lapangan-by-id")
    public ResponseEntity<?> getLapanganById(@RequestParam Long idLapangan) {
        try{
            return Message.getData("Success", lapanganService.getLapnganById(idLapangan), 200);
        }catch(Exception e){
            return Message.error(e.getMessage(), 500);
        }
    }
    
    @PostMapping("/create-lapangan")
    public ResponseEntity<?> createLapangan(RequestLapanganDto requestLapanganDto) {
        try{
            return Message.getData("Success", lapanganService.createLapangan(requestLapanganDto), 200);
        }catch(Exception e){
            return Message.error(e.getMessage(), 500);
        }
    }

    @DeleteMapping("/delete-lapangan")
    public ResponseEntity<?> deleteLapangan(Long idLapangan) {
        try{
            lapanganService.deleteLapangan(idLapangan);
            return Message.success("Success", 200);
        }catch(Exception e){
            return Message.error(e.getMessage(), 500);
        }
    }

    @PutMapping("/edit-lapangan/{id}")
    public ResponseEntity<?> editLapangan(@PathVariable Long id, RequestLapanganDto requestLapanganDto) {
        try{
            lapanganService.editLapangan(id, requestLapanganDto);
            return Message.getData("Succes edit lapangan", null, 200);
        }catch(Exception e){
            return Message.error(e.getMessage(), 500);
        }
    }
}
