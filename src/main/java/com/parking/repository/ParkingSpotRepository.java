package com.parking.repository;

import com.parking.model.ParkingSpot;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ParkingSpotRepository extends JpaRepository<ParkingSpot, String> {

    // Basic method to find spots by occupancy status
    List<ParkingSpot> findByIsOccupied(boolean isOccupied);

    // Count spots by occupancy
    long countByIsOccupied(boolean isOccupied);
}
