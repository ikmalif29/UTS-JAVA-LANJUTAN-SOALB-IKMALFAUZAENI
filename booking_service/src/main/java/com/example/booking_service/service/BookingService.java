package com.example.booking_service.service;


import com.example.booking_service.dto.RequestBookingDto;

public interface BookingService {
    void addBooking(RequestBookingDto requestBookingDto) throws Exception;
    void deleteBooking(Long id) throws Exception;
}
