package com.atmira.asteroids.client.impl;

import com.atmira.asteroids.client.NasaApiClient;
import com.atmira.asteroids.dto.nasa.NasaFeedResponse;
import com.atmira.asteroids.exception.NasaApiException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

@Component
public class NasaApiClientImpl implements NasaApiClient {

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    private final RestTemplate restTemplate;
    private final String nasaApiUrl;
    private final String nasaApiKey;

    public NasaApiClientImpl(RestTemplate restTemplate,
                             @Value("${nasa.api.url}") String nasaApiUrl,
                             @Value("${nasa.api.key}") String nasaApiKey) {
        this.restTemplate = restTemplate;
        this.nasaApiUrl = nasaApiUrl;
        this.nasaApiKey = nasaApiKey;
    }

    @Override
    public NasaFeedResponse fetchAsteroids(LocalDate startDate, LocalDate endDate) {
        String url = UriComponentsBuilder.fromHttpUrl(nasaApiUrl)
                .queryParam("start_date", startDate.format(DATE_FORMATTER))
                .queryParam("end_date", endDate.format(DATE_FORMATTER))
                .queryParam("api_key", nasaApiKey)
                .toUriString();

        try {
            NasaFeedResponse response = restTemplate.getForObject(url, NasaFeedResponse.class);
            if (response == null) {
                throw new NasaApiException("Empty response received from NASA API");
            }
            return response;
        } catch (HttpClientErrorException e) {
            throw new NasaApiException("NASA API error: " + e.getMessage());
        }
    }
}
