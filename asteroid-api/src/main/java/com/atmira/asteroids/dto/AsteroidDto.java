package com.atmira.asteroids.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class AsteroidDto {

    @JsonProperty("nombre")
    private String nombre;

    @JsonProperty("diametro")
    private double diametro;

    @JsonProperty("velocidad")
    private String velocidad;

    @JsonProperty("fecha")
    private String fecha;

    @JsonProperty("planeta")
    private String planeta;
}
