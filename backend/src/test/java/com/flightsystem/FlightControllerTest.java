package com.flightsystem;

import com.flightsystem.model.Flight;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class FlightControllerTest {

    @Autowired
    private TestRestTemplate restTemplate;

    @Test
    @SuppressWarnings("unchecked")
    void testGetAllFlights() {
        ResponseEntity<Map> response = restTemplate.getForEntity("/api/flights", Map.class);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        Map<String, Object> body = response.getBody();
        assertNotNull(body);
        assertEquals(200, body.get("code"));
        assertNotNull(body.get("data"));
    }

    @Test
    @SuppressWarnings("unchecked")
    void testSearchFlights() {
        ResponseEntity<Map> response = restTemplate.getForEntity(
                "/api/flights/search?keyword=北京", Map.class);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        Map<String, Object> body = response.getBody();
        assertNotNull(body);
        List<Map<String, Object>> data = (List<Map<String, Object>>) body.get("data");
        assertFalse(data.isEmpty());
    }

    @Test
    void testFlightNotFound() {
        ResponseEntity<Map> response = restTemplate.getForEntity("/api/flights/99999", Map.class);
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    }

    @Test
    @SuppressWarnings("unchecked")
    void testAddAndDeleteFlight() {
        // 添加航班
        Flight newFlight = new Flight(
                "TEST01", "2026-08-10 10:00", 120,
                "测试城", "目标城", "测试机型",
                500.0, 99.0, "测试航空"
        );
        ResponseEntity<Map> postResponse = restTemplate.postForEntity(
                "/api/flights", newFlight, Map.class);
        assertEquals(HttpStatus.CREATED, postResponse.getStatusCode());

        Map<String, Object> body = postResponse.getBody();
        assertNotNull(body);
        Map<String, Object> savedFlight = (Map<String, Object>) body.get("data");
        Integer id = (Integer) savedFlight.get("id");
        assertNotNull(id);

        // 删除航班
        restTemplate.delete("/api/flights/" + id);
        ResponseEntity<Map> getResponse = restTemplate.getForEntity(
                "/api/flights/" + id, Map.class);
        assertEquals(HttpStatus.NOT_FOUND, getResponse.getStatusCode());
    }
}
