package com.example.lapangan_service.repositories;

import org.springframework.stereotype.Repository;

import com.example.lapangan_service.models.Lapangan;
import org.springframework.data.jpa.repository.JpaRepository;

@Repository
public interface LapanganRepository extends JpaRepository<Lapangan, Long> {
    
}
