package com.parking.service;

import com.parking.model.Customer;
import com.parking.model.ParkingSpot;
import com.parking.repository.ParkingSpotRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
public class ParkingAllocationService {

    private final ParkingSpotRepository repository;
    // Simple lock object for synchronization (instead of Redis)
    private final Object allocationLock = new Object();

    public ParkingAllocationService(ParkingSpotRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public ParkingSpot allocateSpot(Customer customer) {
        // Step 1: Get a lock to prevent multiple people from allocating at the same time
        // This is like a "do not disturb" sign - only one person can allocate at a time
        synchronized (allocationLock) {
            // Step 2: Figure out what types of spots this customer can use
            List<ParkingSpot.SpotType> compatibleTypes = getCompatibleSpotTypes(customer);

            // Step 3: Get all available (not occupied) spots from the database
            List<ParkingSpot> allAvailable = repository.findByIsOccupied(false);

            // Step 4: Filter the spots to only include the types this customer can use
            List<ParkingSpot> availableSpots = new ArrayList<>();
            for (ParkingSpot spot : allAvailable) {
                if (compatibleTypes.contains(spot.getType())) {
                    availableSpots.add(spot);
                }
            }

            // Step 5: If customer has a preferred level, try to find spots on that level first
            List<ParkingSpot> finalCandidates = new ArrayList<>();
            if (customer.getPreferredLevel() != null) {
                // First, look for spots on the preferred level
                for (ParkingSpot spot : availableSpots) {
                    if (spot.getLevel() == customer.getPreferredLevel()) {
                        finalCandidates.add(spot);
                    }
                }
                // If no spots on preferred level, use all available spots
                if (finalCandidates.isEmpty()) {
                    finalCandidates = availableSpots;
                }
            } else {
                // No preferred level, so use all available spots
                finalCandidates = availableSpots;
            }

            // Step 6: If no spots available, return null (allocation failed)
            if (finalCandidates.isEmpty()) {
                return null;
            }

            // Step 7: Find the spot with the smallest distance (closest to entrance)
            ParkingSpot bestSpot = finalCandidates.get(0);  // Start with the first one
            for (ParkingSpot spot : finalCandidates) {
                if (spot.getDistanceFromEntrance() < bestSpot.getDistanceFromEntrance()) {
                    bestSpot = spot;  // This spot is closer, so choose it
                }
            }

            // Step 8: Mark the spot as occupied and save it to the database
            bestSpot.setOccupied(true);
            repository.save(bestSpot);

            // Step 9: Return the allocated spot
            return bestSpot;
        }
    }

    @Transactional
    public boolean releaseSpot(String id) {
        // Find the spot by its ID
        Optional<ParkingSpot> spotOpt = repository.findById(id);

        // Check if the spot exists and is currently occupied
        if (spotOpt.isPresent() && spotOpt.get().isOccupied()) {
            ParkingSpot spot = spotOpt.get();
            // Mark it as not occupied (free)
            spot.setOccupied(false);
            // Save the change to the database
            repository.save(spot);
            return true;  // Success
        }
        return false;  // Spot not found or not occupied
    }

    public Map<String, Object> getStatus() {
        // Create a map to hold all the status information
        Map<String, Object> status = new HashMap<>();

        // Get total number of spots
        long total = repository.count();

        // Get number of available spots (not occupied)
        long available = repository.countByIsOccupied(false);

        // Calculate occupied spots
        long occupied = total - available;

        // Group spots by level (count how many spots are on each level)
        List<ParkingSpot> allSpots = repository.findAll();
        Map<Integer, Long> byLevel = new HashMap<>();
        for (ParkingSpot spot : allSpots) {
            int level = spot.getLevel();
            byLevel.put(level, byLevel.getOrDefault(level, 0L) + 1);
        }

        // Group spots by type (count how many spots of each type)
        Map<ParkingSpot.SpotType, Long> byType = new HashMap<>();
        for (ParkingSpot spot : allSpots) {
            ParkingSpot.SpotType type = spot.getType();
            byType.put(type, byType.getOrDefault(type, 0L) + 1);
        }

        // Put all the information into the status map
        status.put("totalSpots", total);
        status.put("availableSpots", available);
        status.put("occupiedSpots", occupied);
        status.put("spotsByLevel", byLevel);
        status.put("spotsByType", byType);

        return status;
    }

    public List<ParkingSpot> getSuggestions(Customer customer, int limit) {
        // Get compatible spot types for this customer
        List<ParkingSpot.SpotType> compatibleTypes = getCompatibleSpotTypes(customer);

        // Get all available spots
        List<ParkingSpot> allAvailable = repository.findByIsOccupied(false);

        // Filter to compatible types
        List<ParkingSpot> availableSpots = new ArrayList<>();
        for (ParkingSpot spot : allAvailable) {
            if (compatibleTypes.contains(spot.getType())) {
                availableSpots.add(spot);
            }
        }

        // If preferred level, prioritize it
        List<ParkingSpot> candidates = new ArrayList<>();
        if (customer.getPreferredLevel() != null) {
            // Add preferred level spots first
            for (ParkingSpot spot : availableSpots) {
                if (spot.getLevel() == customer.getPreferredLevel()) {
                    candidates.add(spot);
                }
            }
            // Then add other levels if we don't have enough
            if (candidates.size() < limit) {
                for (ParkingSpot spot : availableSpots) {
                    if (spot.getLevel() != customer.getPreferredLevel()) {
                        candidates.add(spot);
                    }
                }
            }
        } else {
            candidates = availableSpots;
        }

        // Sort by distance (closest first) - simple bubble sort for beginners
        for (int i = 0; i < candidates.size() - 1; i++) {
            for (int j = 0; j < candidates.size() - i - 1; j++) {
                if (candidates.get(j).getDistanceFromEntrance() > candidates.get(j + 1).getDistanceFromEntrance()) {
                    // Swap
                    ParkingSpot temp = candidates.get(j);
                    candidates.set(j, candidates.get(j + 1));
                    candidates.set(j + 1, temp);
                }
            }
        }

        // Return only the first 'limit' spots
        List<ParkingSpot> result = new ArrayList<>();
        for (int i = 0; i < Math.min(limit, candidates.size()); i++) {
            result.add(candidates.get(i));
        }

        return result;
    }

    // Helper method to determine what spot types a customer can use
    private List<ParkingSpot.SpotType> getCompatibleSpotTypes(Customer customer) {
        List<ParkingSpot.SpotType> types = new ArrayList<>();

        // Different rules based on customer type
        switch (customer.getCustomerType()) {
            case HANDICAPPED:
                // Handicapped customers can only use handicapped spots
                types.add(ParkingSpot.SpotType.HANDICAPPED);
                break;
            case VIP:
                // VIP customers can use VIP spots
                types.add(ParkingSpot.SpotType.VIP);
                break;
            case REGULAR:
                // Regular customers depend on their vehicle type
                switch (customer.getVehicleType()) {
                    case COMPACT:
                        // Compact cars can use compact or standard spots
                        types.add(ParkingSpot.SpotType.COMPACT);
                        types.add(ParkingSpot.SpotType.STANDARD);
                        break;
                    case STANDARD:
                        // Standard cars can only use standard spots
                        types.add(ParkingSpot.SpotType.STANDARD);
                        break;
                    case SUV:
                        // SUVs can use standard, handicapped, or VIP spots (they're bigger)
                        types.add(ParkingSpot.SpotType.STANDARD);
                        types.add(ParkingSpot.SpotType.HANDICAPPED);
                        types.add(ParkingSpot.SpotType.VIP);
                        break;
                }
                break;
        }
        return types;
    }
}
