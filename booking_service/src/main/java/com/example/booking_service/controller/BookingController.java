package com.example.booking_service.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.booking_service.dto.RequestBookingDto;
import com.example.booking_service.service.BookingService;
import com.example.booking_service.utility.Message;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;


@RestController
@RequestMapping("/booking")
public class BookingController {
    @Autowired
    private BookingService bookingService;
    
    @PostMapping("/add-booking")
    public ResponseEntity<?> addBooking(RequestBookingDto requestBookingDto) {
        try {
            bookingService.addBooking(requestBookingDto);
            return Message.success("Booking berhasil ditambahkan!",200);
        } catch (Exception e) {
            return Message.error(e.getMessage(),500);
        }
    }
    
}
