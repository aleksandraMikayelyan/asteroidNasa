package com.atmira.asteroids.controller;

import com.atmira.asteroids.dto.AsteroidDto;
import com.atmira.asteroids.service.AsteroidService;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@Validated
public class AsteroidController {

    private final AsteroidService asteroidService;

    public AsteroidController(AsteroidService asteroidService) {
        this.asteroidService = asteroidService;
    }

    @GetMapping("/asteroids")
    public ResponseEntity<List<AsteroidDto>> getAsteroids(
            @RequestParam(required = true)
            @NotNull(message = "El parámetro 'days' es obligatorio")
            @Min(value = 1, message = "El parámetro 'days' debe ser mayor o igual a 1")
            @Max(value = 7, message = "El parámetro 'days' debe ser menor o igual a 7")
            Integer days) {

        List<AsteroidDto> asteroids = asteroidService.getTopHazardousAsteroids(days);
        return ResponseEntity.ok(asteroids);
    }
}
