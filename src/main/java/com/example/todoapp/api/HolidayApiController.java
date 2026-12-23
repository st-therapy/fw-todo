package com.example.todoapp.api;

import java.time.LocalDate;
import java.util.Map;
import java.util.LinkedHashMap;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HolidayApiController {

    private final HolidayClient holidayClient;

    public HolidayApiController(HolidayClient holidayClient) {
        this.holidayClient = holidayClient;
    }

    @GetMapping("/api/holidays")
    public ResponseEntity<Map<String, String>> holidays(
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        Map<String, String> holidays = holidayClient.getHolidays(from, to);
        if (holidays == null) {
            return ResponseEntity.ok()
                    .header("X-Holidays-Unavailable", "true")
                    .body(new LinkedHashMap<>());
        }
        return ResponseEntity.ok(holidays);
    }
}
