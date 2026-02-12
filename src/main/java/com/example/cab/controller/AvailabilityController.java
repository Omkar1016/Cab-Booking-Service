package com.example.cab.controller;

import com.example.cab.model.DriverStatus;
import com.example.cab.model.LocationUpdateRequest;
import com.example.cab.model.NearbyDriver;
import com.example.cab.model.DriverProfile;
import com.example.cab.service.AvailabilityService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/cab")
public class AvailabilityController {

    private final AvailabilityService service;

    public AvailabilityController(AvailabilityService service) {
        this.service = service;
    }

    /**
     * Update or insert driver's latest location by driverId (driverId == userId).
     * Example:
     *  POST /cab/driver/update?driverId=5
     *  Body: { "latitude": 18.5089, "longitude": 73.8077 }
     */
    @PostMapping("/driver/update")
    public ResponseEntity<String> update(
            @RequestParam String driverId,
            @RequestBody LocationUpdateRequest req
    ) {
        service.upsertLocation(driverId, req.getLatitude(), req.getLongitude());
        return ResponseEntity.accepted().body("Location updated");
    }

    /**
     * Set driver's status (AVAILABLE, BUSY, OFFLINE).
     * Example:
     *  POST /cab/driver/status?driverId=5&status=AVAILABLE
     * Uses String for robustness (case-insensitive parse).
     */
    @PostMapping("/driver/status")
    public ResponseEntity<String> status(@RequestParam String driverId,
                                         @RequestParam String status) {
        if (driverId == null || driverId.isBlank()) {
            return ResponseEntity.badRequest().body("driverId is required");
        }
        DriverStatus parsed;
        try {
            parsed = DriverStatus.valueOf(status.trim().toUpperCase());
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest()
                    .body("Invalid status. Allowed: AVAILABLE, BUSY, OFFLINE");
        }
        service.setStatus(driverId, parsed);
        return ResponseEntity.ok("Status updated");
    }

    /**
     * Get available drivers near a point within radius (meters).
     * Example:
     *  GET /cab/availability/nearby?lat=18.5074&lng=73.8077&radius=1500
     */
    @GetMapping("/availability/nearby")
    public List<NearbyDriver> near(
            @RequestParam double lat,
            @RequestParam double lng,
            @RequestParam(defaultValue = "1500") int radius
    ) {
        return service.findNearby(lat, lng, radius);
    }

    /**
     * Get a minimal driver profile (status + last known location).
     * Example:
     *  GET /cab/drivers/5
     */
    @GetMapping("/drivers/{id}")
    public ResponseEntity<DriverProfile> driver(@PathVariable String id) {
        return service.getProfile(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }
}