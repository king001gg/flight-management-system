package com.flightsystem.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;

/**
 * 航班实体类 — JPA 映射到 MySQL flights 表
 */
@Entity
@Table(name = "flights")
public class Flight {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @NotBlank(message = "航班编号不能为空")
    @Column(name = "flight_number", nullable = false)
    private String flightNumber;

    @NotBlank(message = "起飞时间不能为空")
    @Column(name = "departure_time", nullable = false)
    private String departureTime;

    @Min(value = 1, message = "飞行时长必须大于0")
    @Column(nullable = false)
    private Integer duration;

    @NotBlank(message = "出发城市不能为空")
    @Column(name = "departure_city", nullable = false)
    private String departureCity;

    @NotBlank(message = "到达城市不能为空")
    @Column(name = "arrival_city", nullable = false)
    private String arrivalCity;

    @NotBlank(message = "飞机型号不能为空")
    @Column(name = "aircraft_model", nullable = false)
    private String aircraftModel;

    @DecimalMin(value = "0.01", message = "票价必须大于0")
    @Column(nullable = false)
    private Double price;

    @DecimalMin(value = "0.0", message = "准点率不能小于0")
    @DecimalMax(value = "100.0", message = "准点率不能大于100")
    @Column(name = "punctuality_rate", nullable = false)
    private Double punctualityRate;

    @NotBlank(message = "航空公司不能为空")
    @Column(nullable = false)
    private String airline;

    // ==================== 构造方法 ====================

    public Flight() {}

    public Flight(String flightNumber, String departureTime, Integer duration,
                  String departureCity, String arrivalCity, String aircraftModel,
                  Double price, Double punctualityRate, String airline) {
        this.flightNumber = flightNumber;
        this.departureTime = departureTime;
        this.duration = duration;
        this.departureCity = departureCity;
        this.arrivalCity = arrivalCity;
        this.aircraftModel = aircraftModel;
        this.price = price;
        this.punctualityRate = punctualityRate;
        this.airline = airline;
    }

    // ==================== Getter / Setter ====================

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getFlightNumber() { return flightNumber; }
    public void setFlightNumber(String flightNumber) { this.flightNumber = flightNumber; }

    public String getDepartureTime() { return departureTime; }
    public void setDepartureTime(String departureTime) { this.departureTime = departureTime; }

    public Integer getDuration() { return duration; }
    public void setDuration(Integer duration) { this.duration = duration; }

    public String getDepartureCity() { return departureCity; }
    public void setDepartureCity(String departureCity) { this.departureCity = departureCity; }

    public String getArrivalCity() { return arrivalCity; }
    public void setArrivalCity(String arrivalCity) { this.arrivalCity = arrivalCity; }

    public String getAircraftModel() { return aircraftModel; }
    public void setAircraftModel(String aircraftModel) { this.aircraftModel = aircraftModel; }

    public Double getPrice() { return price; }
    public void setPrice(Double price) { this.price = price; }

    public Double getPunctualityRate() { return punctualityRate; }
    public void setPunctualityRate(Double punctualityRate) { this.punctualityRate = punctualityRate; }

    public String getAirline() { return airline; }
    public void setAirline(String airline) { this.airline = airline; }
}
