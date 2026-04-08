package com.atmira.asteroids.service;

import com.atmira.asteroids.dto.AsteroidDto;

import java.util.List;

public interface AsteroidService {

    List<AsteroidDto> getTopHazardousAsteroids(int days);
}
