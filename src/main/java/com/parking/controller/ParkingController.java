package com.parking.controller;

import com.parking.model.Customer;
import com.parking.model.ParkingSpot;
import com.parking.service.ParkingAllocationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController  // This tells Spring that this class handles web requests and returns data directly (not web pages)
@RequestMapping("/parking")  // All endpoints in this controller start with "/parking"
public class ParkingController {

    @Autowired  // Spring will automatically give us an instance of the service
    private ParkingAllocationService service;

    // POST /parking/allocate - This endpoint allocates a parking spot for a customer
    // The customer information comes in the request body as JSON
    @PostMapping("/allocate")
    public ResponseEntity<ParkingSpot> allocateSpot(@RequestBody Customer customer) {
        ParkingSpot spot = service.allocateSpot(customer);  // Ask the service to allocate a spot
        if (spot != null) {
            return ResponseEntity.ok(spot);  // Return the allocated spot with HTTP 200 OK
        } else {
            return ResponseEntity.notFound().build();  // No spot available, return HTTP 404 Not Found
        }
    }

    // PUT /parking/{id}/release - This endpoint releases (frees up) a parking spot
    // The {id} in the URL is the spot's ID (like "L1-001")
    @PutMapping("/{id}/release")
    public ResponseEntity<String> releaseSpot(@PathVariable String id) {
        boolean success = service.releaseSpot(id);  // Ask the service to release the spot
        if (success) {
            return ResponseEntity.ok("Spot released");  // Success, return HTTP 200 with message
        } else {
            return ResponseEntity.badRequest().body("Spot not found or not occupied");  // Error, return HTTP 400
        }
    }

    // GET /parking/status - This endpoint gives information about the parking system
    // Like how many spots are available, occupied, etc.
    @GetMapping("/status")
    public ResponseEntity<Map<String, Object>> getStatus() {
        Map<String, Object> status = service.getStatus();  // Get status from service
        return ResponseEntity.ok(status);  // Return the status information
    }

    // POST /parking/suggestions - This endpoint suggests the best available spots for a customer
    // The customer info comes in the request body, and you can specify how many suggestions you want
    @PostMapping("/suggestions")
    public ResponseEntity<List<ParkingSpot>> getSuggestions(@RequestBody Customer customer, @RequestParam(defaultValue = "5") int limit) {
        List<ParkingSpot> suggestions = service.getSuggestions(customer, limit);  // Get suggestions from service
        return ResponseEntity.ok(suggestions);  // Return the list of suggested spots
    }
}
