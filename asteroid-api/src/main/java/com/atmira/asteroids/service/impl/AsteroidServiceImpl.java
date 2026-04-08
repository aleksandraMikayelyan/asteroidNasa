package com.atmira.asteroids.service.impl;

import com.atmira.asteroids.client.NasaApiClient;
import com.atmira.asteroids.dto.AsteroidDto;
import com.atmira.asteroids.dto.nasa.CloseApproachData;
import com.atmira.asteroids.dto.nasa.NasaFeedResponse;
import com.atmira.asteroids.dto.nasa.NearEarthObject;
import com.atmira.asteroids.service.AsteroidService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
//import java.util.Collections;
import java.util.Comparator;
import java.util.List;
//import java.util.Objects;
import java.util.stream.Collectors;

@Service
public class AsteroidServiceImpl implements AsteroidService {

    private final NasaApiClient nasaApiClient;
    private final int topResults;

    public AsteroidServiceImpl(NasaApiClient nasaApiClient,
                               @Value("${nasa.api.top-results}") int topResults) {
        this.nasaApiClient = nasaApiClient;
        this.topResults = topResults;
    }

    @Override
    public List<AsteroidDto> getTopHazardousAsteroids(int days) {
        LocalDate startDate = LocalDate.now();
        LocalDate endDate = startDate.plusDays(days);

        NasaFeedResponse response = nasaApiClient.fetchAsteroids(startDate, endDate);

        return response.getNearEarthObjects().values().stream()
                .flatMap(List::stream)
                .filter(NearEarthObject::isPotentiallyHazardous)
                .filter(neo -> neo.getEstimatedDiameter() != null
                        && neo.getEstimatedDiameter().getKilometers() != null)
                .filter(neo -> neo.getCloseApproachData() != null
                        && !neo.getCloseApproachData().isEmpty())
                .sorted(Comparator.comparingDouble(this::averageDiameter).reversed())
                .limit(topResults)
                .map(this::toAsteroidDto)
                .collect(Collectors.toList());
    }

    private double averageDiameter(NearEarthObject neo) {
        double min = neo.getEstimatedDiameter().getKilometers().getEstimatedDiameterMin();
        double max = neo.getEstimatedDiameter().getKilometers().getEstimatedDiameterMax();
        return (min + max) / 2.0;
    }

    private AsteroidDto toAsteroidDto(NearEarthObject neo) {
        CloseApproachData approach = neo.getCloseApproachData().get(0);
        double diameter = averageDiameter(neo);

        return AsteroidDto.builder()
                .nombre(neo.getName())
                .diametro(Math.round(diameter * 1000.0) / 1000.0)
                .velocidad(approach.getRelativeVelocity() != null
                        ? approach.getRelativeVelocity().getKilometersPerHour()
                        : "N/A")
                .fecha(approach.getCloseApproachDate())
                .planeta(approach.getOrbitingBody())
                .build();
    }
}
