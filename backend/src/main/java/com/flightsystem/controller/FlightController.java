package com.flightsystem.controller;

import com.flightsystem.common.ApiResponse;
import com.flightsystem.exception.ResourceNotFoundException;
import com.flightsystem.model.Flight;
import com.flightsystem.service.FlightService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/flights")
public class FlightController {

    private final FlightService flightService;

    public FlightController(FlightService flightService) {
        this.flightService = flightService;
    }

    @GetMapping
    public ApiResponse<List<Flight>> getAllFlights() {
        return ApiResponse.ok(flightService.getAllFlights());
    }

    @GetMapping("/{id}")
    public ApiResponse<Flight> getFlightById(@PathVariable Integer id) {
        return flightService.getFlightById(id)
                .map(ApiResponse::ok)
                .orElseThrow(() -> new ResourceNotFoundException("航班", id));
    }

    @GetMapping("/search")
    public ApiResponse<List<Flight>> searchFlights(
            @RequestParam(defaultValue = "") String keyword) {
        return ApiResponse.ok(flightService.searchFlights(keyword));
    }

    @PostMapping
    public ApiResponse<Flight> addFlight(@Valid @RequestBody Flight flight) {
        return ApiResponse.created(flightService.addFlight(flight));
    }

    @PutMapping("/{id}")
    public ApiResponse<Flight> updateFlight(@PathVariable Integer id,
                                             @Valid @RequestBody Flight flight) {
        return ApiResponse.ok(flightService.updateFlight(id, flight));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> deleteFlight(@PathVariable Integer id) {
        flightService.deleteFlight(id);
        return ApiResponse.ok("航班删除成功", null);
    }
}
