package com.atmira.asteroids.client;

import com.atmira.asteroids.dto.nasa.NasaFeedResponse;

import java.time.LocalDate;

public interface NasaApiClient {

    NasaFeedResponse fetchAsteroids(LocalDate startDate, LocalDate endDate);
}
