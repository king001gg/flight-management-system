package com.flightsystem.service;

import com.flightsystem.exception.BusinessException;
import com.flightsystem.exception.ResourceNotFoundException;
import com.flightsystem.model.Flight;
import com.flightsystem.repository.FlightRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class FlightService {

    private final FlightRepository flightRepository;

    public FlightService(FlightRepository flightRepository) {
        this.flightRepository = flightRepository;
    }

    @Transactional(readOnly = true)
    public List<Flight> getAllFlights() {
        return flightRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Optional<Flight> getFlightById(Integer id) {
        return flightRepository.findById(id);
    }

    @Transactional(readOnly = true)
    public List<Flight> searchFlights(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return flightRepository.findAll();
        }
        return flightRepository.searchByKeyword(keyword.trim());
    }

    public Flight addFlight(Flight flight) {
        validateFlight(flight);
        return flightRepository.save(flight);
    }

    public Flight updateFlight(Integer id, Flight flight) {
        Flight existing = flightRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("航班", id));
        validateFlight(flight);

        existing.setFlightNumber(flight.getFlightNumber());
        existing.setDepartureTime(flight.getDepartureTime());
        existing.setDuration(flight.getDuration());
        existing.setDepartureCity(flight.getDepartureCity());
        existing.setArrivalCity(flight.getArrivalCity());
        existing.setAircraftModel(flight.getAircraftModel());
        existing.setPrice(flight.getPrice());
        existing.setPunctualityRate(flight.getPunctualityRate());
        existing.setAirline(flight.getAirline());

        return flightRepository.save(existing);
    }

    public void deleteFlight(Integer id) {
        if (!flightRepository.existsById(id)) {
            throw new ResourceNotFoundException("航班", id);
        }
        flightRepository.deleteById(id);
    }

    private void validateFlight(Flight flight) {
        StringBuilder errors = new StringBuilder();

        if (isBlank(flight.getFlightNumber())) errors.append("航班编号不能为空; ");
        if (isBlank(flight.getDepartureTime())) errors.append("起飞时间不能为空; ");
        if (flight.getDuration() == null || flight.getDuration() <= 0) errors.append("飞行时长必须大于0; ");
        if (isBlank(flight.getDepartureCity())) errors.append("出发城市不能为空; ");
        if (isBlank(flight.getArrivalCity())) errors.append("到达城市不能为空; ");
        if (isBlank(flight.getAircraftModel())) errors.append("飞机型号不能为空; ");
        if (flight.getPrice() == null || flight.getPrice() <= 0) errors.append("票价必须大于0; ");
        if (flight.getPunctualityRate() == null ||
            flight.getPunctualityRate() < 0 || flight.getPunctualityRate() > 100)
            errors.append("准点率必须在 0-100 之间; ");
        if (isBlank(flight.getAirline())) errors.append("航空公司不能为空; ");

        if (errors.length() > 0) {
            throw new BusinessException(errors.toString());
        }
    }

    private boolean isBlank(String str) {
        return str == null || str.trim().isEmpty();
    }
}
