package com.flightsystem.repository;

import com.flightsystem.model.Flight;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 航班数据访问层 — Spring Data JPA，继承后自动获得 CRUD 方法
 */
@Repository
public interface FlightRepository extends JpaRepository<Flight, Integer> {

    /**
     * 多字段模糊搜索：按航班编号、出发城市、到达城市、飞机型号、航空公司进行匹配
     */
    @Query("SELECT f FROM Flight f WHERE " +
           "f.flightNumber LIKE %:keyword% OR " +
           "f.departureCity LIKE %:keyword% OR " +
           "f.arrivalCity LIKE %:keyword% OR " +
           "f.aircraftModel LIKE %:keyword% OR " +
           "f.airline LIKE %:keyword% OR " +
           "f.departureTime LIKE %:keyword% OR " +
           "CAST(f.duration AS string) LIKE %:keyword% OR " +
           "CAST(f.price AS string) LIKE %:keyword% OR " +
           "CAST(f.punctualityRate AS string) LIKE %:keyword% " +
           "ORDER BY f.id")
    List<Flight> searchByKeyword(@Param("keyword") String keyword);
}
