package com.example.space_api.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.util.List;

public record CruiseRequest(
        @NotNull double[] startPos,
        @NotNull double[] startVel,
        @NotNull double[] targetPos,
        @NotEmpty List<Body> bodies
) {
    public record Body(
            double mass,
            @NotNull double[] pos
    ) {}
}