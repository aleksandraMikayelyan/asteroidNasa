package com.atmira.asteroids.controller;

import com.atmira.asteroids.dto.AsteroidDto;
import com.atmira.asteroids.service.AsteroidService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AsteroidController.class)
class AsteroidControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private AsteroidService asteroidService;

    @Test
    @DisplayName("GET /asteroids?days=3 should return 200 with asteroid list")
    void shouldReturn200WithAsteroidList() throws Exception {
        List<AsteroidDto> mockAsteroids = List.of(
                AsteroidDto.builder()
                        .nombre("(2024) Test")
                        .diametro(1.5)
                        .velocidad("60000")
                        .fecha("2024-01-03")
                        .planeta("Earth")
                        .build()
        );
        when(asteroidService.getTopHazardousAsteroids(3)).thenReturn(mockAsteroids);

        mockMvc.perform(get("/asteroids").param("days", "3"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$[0].nombre").value("(2024) Test"))
                .andExpect(jsonPath("$[0].diametro").value(1.5))
                .andExpect(jsonPath("$[0].velocidad").value("60000"))
                .andExpect(jsonPath("$[0].fecha").value("2024-01-03"))
                .andExpect(jsonPath("$[0].planeta").value("Earth"));
    }

    @Test
    @DisplayName("GET /asteroids without days param should return 400")
    void shouldReturn400WhenDaysParamMissing() throws Exception {
        mockMvc.perform(get("/asteroids"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").exists());
    }

    @Test
    @DisplayName("GET /asteroids?days=0 should return 400")
    void shouldReturn400WhenDaysIsZero() throws Exception {
        mockMvc.perform(get("/asteroids").param("days", "0"))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("GET /asteroids?days=8 should return 400")
    void shouldReturn400WhenDaysExceedsMax() throws Exception {
        mockMvc.perform(get("/asteroids").param("days", "8"))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("GET /asteroids?days=7 should return 200")
    void shouldReturn200WhenDaysIsMax() throws Exception {
        when(asteroidService.getTopHazardousAsteroids(7)).thenReturn(List.of());

        mockMvc.perform(get("/asteroids").param("days", "7"))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("GET /asteroids?days=1 should return 200")
    void shouldReturn200WhenDaysIsMin() throws Exception {
        when(asteroidService.getTopHazardousAsteroids(1)).thenReturn(List.of());

        mockMvc.perform(get("/asteroids").param("days", "1"))
                .andExpect(status().isOk());
    }
}
