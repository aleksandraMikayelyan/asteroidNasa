package com.atmira.asteroids.service;

import com.atmira.asteroids.client.NasaApiClient;
import com.atmira.asteroids.dto.AsteroidDto;
import com.atmira.asteroids.dto.nasa.CloseApproachData;
import com.atmira.asteroids.dto.nasa.EstimatedDiameter;
import com.atmira.asteroids.dto.nasa.NasaFeedResponse;
import com.atmira.asteroids.dto.nasa.NearEarthObject;
import com.atmira.asteroids.service.impl.AsteroidServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AsteroidServiceTest {

    @Mock
    private NasaApiClient nasaApiClient;

    private AsteroidServiceImpl asteroidService;

    @BeforeEach
    void setUp() {
        asteroidService = new AsteroidServiceImpl(nasaApiClient, 3);
    }

    @Test
    @DisplayName("Should return top 3 hazardous asteroids sorted by average diameter descending")
    void shouldReturnTop3HazardousAsteroidsSortedByDiameter() {
        NasaFeedResponse mockResponse = buildMockResponse();
        when(nasaApiClient.fetchAsteroids(any(LocalDate.class), any(LocalDate.class)))
                .thenReturn(mockResponse);

        List<AsteroidDto> result = asteroidService.getTopHazardousAsteroids(3);

        assertThat(result).hasSize(3);
        assertThat(result.get(0).getDiametro()).isGreaterThanOrEqualTo(result.get(1).getDiametro());
        assertThat(result.get(1).getDiametro()).isGreaterThanOrEqualTo(result.get(2).getDiametro());
    }

    @Test
    @DisplayName("Should exclude non-hazardous asteroids")
    void shouldExcludeNonHazardousAsteroids() {
        NearEarthObject nonHazardous = buildAsteroid("NonHazardous", false, 0.1, 0.2, "Earth", "30000");
        NearEarthObject hazardous = buildAsteroid("Hazardous", true, 0.5, 1.0, "Earth", "50000");

        NasaFeedResponse response = new NasaFeedResponse();
        response.setNearEarthObjects(Map.of("2024-01-01", List.of(nonHazardous, hazardous)));
        when(nasaApiClient.fetchAsteroids(any(), any())).thenReturn(response);

        List<AsteroidDto> result = asteroidService.getTopHazardousAsteroids(1);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getNombre()).isEqualTo("Hazardous");
    }

    @Test
    @DisplayName("Should return empty list when no hazardous asteroids found")
    void shouldReturnEmptyListWhenNoHazardousAsteroids() {
        NearEarthObject safe = buildAsteroid("Safe", false, 0.1, 0.2, "Earth", "20000");

        NasaFeedResponse response = new NasaFeedResponse();
        response.setNearEarthObjects(Map.of("2024-01-01", List.of(safe)));
        when(nasaApiClient.fetchAsteroids(any(), any())).thenReturn(response);

        List<AsteroidDto> result = asteroidService.getTopHazardousAsteroids(1);

        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("Should correctly map asteroid fields to DTO")
    void shouldCorrectlyMapAsteroidFieldsToDto() {
        NearEarthObject asteroid = buildAsteroid("(2024) Asteroid", true, 0.4, 0.6, "Earth", "75000.5");

        NasaFeedResponse response = new NasaFeedResponse();
        response.setNearEarthObjects(Map.of("2024-01-01", List.of(asteroid)));
        when(nasaApiClient.fetchAsteroids(any(), any())).thenReturn(response);

        List<AsteroidDto> result = asteroidService.getTopHazardousAsteroids(1);

        assertThat(result).hasSize(1);
        AsteroidDto dto = result.get(0);
        assertThat(dto.getNombre()).isEqualTo("(2024) Asteroid");
        assertThat(dto.getDiametro()).isEqualTo(0.5);
        assertThat(dto.getVelocidad()).isEqualTo("75000.5");
        assertThat(dto.getFecha()).isEqualTo("2024-01-01");
        assertThat(dto.getPlaneta()).isEqualTo("Earth");
    }

    @Test
    @DisplayName("Should return at most top-results asteroids even when more are available")
    void shouldLimitResultsToTopN() {
        List<NearEarthObject> manyAsteroids = List.of(
                buildAsteroid("A1", true, 1.0, 2.0, "Earth", "10000"),
                buildAsteroid("A2", true, 0.5, 1.5, "Earth", "20000"),
                buildAsteroid("A3", true, 0.2, 0.4, "Earth", "30000"),
                buildAsteroid("A4", true, 0.1, 0.3, "Earth", "40000"),
                buildAsteroid("A5", true, 0.05, 0.1, "Earth", "50000")
        );

        NasaFeedResponse response = new NasaFeedResponse();
        response.setNearEarthObjects(Map.of("2024-01-01", manyAsteroids));
        when(nasaApiClient.fetchAsteroids(any(), any())).thenReturn(response);

        List<AsteroidDto> result = asteroidService.getTopHazardousAsteroids(3);

        assertThat(result).hasSize(3);
    }

    private NasaFeedResponse buildMockResponse() {
        List<NearEarthObject> asteroids = List.of(
                buildAsteroid("Asteroid-Small",  true, 0.1, 0.3, "Earth", "40000"),
                buildAsteroid("Asteroid-Medium", true, 0.4, 0.8, "Earth", "50000"),
                buildAsteroid("Asteroid-Large",  true, 1.0, 2.0, "Earth", "60000"),
                buildAsteroid("Asteroid-Safe",   false, 5.0, 6.0, "Earth", "70000")
        );

        NasaFeedResponse response = new NasaFeedResponse();
        response.setNearEarthObjects(Map.of("2024-01-01", asteroids));
        return response;
    }

    private NearEarthObject buildAsteroid(String name, boolean hazardous,
                                          double diamMin, double diamMax,
                                          String orbitingBody, String velocity) {
        NearEarthObject neo = new NearEarthObject();
        neo.setName(name);
        neo.setPotentiallyHazardous(hazardous);

        EstimatedDiameter.DiameterKilometers km = new EstimatedDiameter.DiameterKilometers();
        km.setEstimatedDiameterMin(diamMin);
        km.setEstimatedDiameterMax(diamMax);

        EstimatedDiameter diameter = new EstimatedDiameter();
        diameter.setKilometers(km);
        neo.setEstimatedDiameter(diameter);

        CloseApproachData.RelativeVelocity vel = new CloseApproachData.RelativeVelocity();
        vel.setKilometersPerHour(velocity);

        CloseApproachData approach = new CloseApproachData();
        approach.setCloseApproachDate("2024-01-01");
        approach.setRelativeVelocity(vel);
        approach.setOrbitingBody(orbitingBody);

        neo.setCloseApproachData(List.of(approach));
        return neo;
    }
}
