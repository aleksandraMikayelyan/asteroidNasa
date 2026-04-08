package com.atmira.asteroids.dto.nasa;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class EstimatedDiameter {

    @JsonProperty("kilometers")
    private DiameterKilometers kilometers;

    @Data
    public static class DiameterKilometers {

        @JsonProperty("estimated_diameter_min")
        private double estimatedDiameterMin;

        @JsonProperty("estimated_diameter_max")
        private double estimatedDiameterMax;
    }
}
