package com.atmira.asteroids.dto.nasa;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class CloseApproachData {

    @JsonProperty("close_approach_date")
    private String closeApproachDate;

    @JsonProperty("relative_velocity")
    private RelativeVelocity relativeVelocity;

    @JsonProperty("orbiting_body")
    private String orbitingBody;

    @Data
    public static class RelativeVelocity {

        @JsonProperty("kilometers_per_hour")
        private String kilometersPerHour;
    }
}
