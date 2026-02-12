package com.example.cab.service;

import com.example.cab.model.DriverProfile;
import com.example.cab.model.DriverStatus;
import com.example.cab.model.NearbyDriver;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class AvailabilityService {

    // driverId -> [lat, lng]
    private final Map<String, double[]> locations = new ConcurrentHashMap<>();
    // driverId -> status
    private final Map<String, DriverStatus> statuses = new ConcurrentHashMap<>();

    /** Upsert or update a driver's latest location. */
    public void upsertLocation(String driverId, double lat, double lng) {
        locations.put(driverId, new double[]{lat, lng});
        // Ensure there is a status; default to OFFLINE if unknown
        statuses.putIfAbsent(driverId, DriverStatus.OFFLINE);
    }

    /** Set driver status (AVAILABLE, BUSY, OFFLINE). */
    public void setStatus(String driverId, DriverStatus status) {
        statuses.put(driverId, status);
        // Ensure driver key exists in locations map (even if no coordinates yet)
        locations.putIfAbsent(driverId, null);
    }

    /** Get available drivers near a point within radius (meters). */
    public List<NearbyDriver> findNearby(double lat, double lng, int radiusMeters) {
        List<NearbyDriver> list = new ArrayList<>();
        for (var e : locations.entrySet()) {
            String id = e.getKey();

            // Treat missing statuses as OFFLINE to avoid NPE
            DriverStatus status = statuses.getOrDefault(id, DriverStatus.OFFLINE);
            if (status != DriverStatus.AVAILABLE) continue;

            double[] coord = e.getValue();
            if (coord == null) continue; // no location yet

            if (distanceMeters(lat, lng, coord[0], coord[1]) <= radiusMeters) {
                list.add(new NearbyDriver(id, coord[0], coord[1]));
            }
        }
        return list;
    }

    /** Get a minimal driver profile or empty if no location yet. */
    public Optional<DriverProfile> getProfile(String driverId) {
        double[] coord = locations.get(driverId);
        if (coord == null) return Optional.empty();
        DriverStatus status = statuses.getOrDefault(driverId, DriverStatus.OFFLINE);
        return Optional.of(new DriverProfile(driverId, status, coord[0], coord[1]));
    }

    /** Haversine distance (meters). */
    private double distanceMeters(double lat1, double lng1, double lat2, double lng2) {
        final double R = 6371000.0;
        double dA = Math.toRadians(lat2 - lat1);
        double dO = Math.toRadians(lng2 - lng1);
        double a = Math.sin(dA/2) * Math.sin(dA/2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(dO/2) * Math.sin(dO/2);
        return R * 2.0 * Math.atan2(Math.sqrt(a), Math.sqrt(1.0 - a));
    }
}