
package com.example.cab.controller;
import com.example.cab.model.*; import com.example.cab.service.AvailabilityService;
import org.springframework.http.ResponseEntity; import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/cab")
public class AvailabilityController{
 private final AvailabilityService service;
 public AvailabilityController(AvailabilityService s){this.service=s;}
 @PostMapping("/driver/update")
 public ResponseEntity<String> update(@RequestParam String driverId,@RequestBody LocationUpdateRequest req){
   service.upsertLocation(driverId,req.getLatitude(),req.getLongitude()); return ResponseEntity.accepted().body("Location updated"); }
 @PostMapping("/driver/status")
 public ResponseEntity<String> status(@RequestParam String driverId,@RequestParam DriverStatus status){
   service.setStatus(driverId,status); return ResponseEntity.ok("Status updated"); }
 @GetMapping("/availability/nearby")
 public java.util.List<NearbyDriver> near(@RequestParam double lat,@RequestParam double lng,@RequestParam(defaultValue="1500") int radius){ return service.findNearby(lat,lng,radius);} }
