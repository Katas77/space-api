package com.example.space_api.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.util.List;

public record VisibilityRequest(
        @NotNull double[] observerPos,
        @NotNull double[] targetPos,
        @NotNull TimeRange timeRange,
        @NotEmpty List<Occluder> occluders
) {
    public record TimeRange(
            double start,
            double end
    ) {}

    public record Occluder(
            @NotNull double[] center,
            double radius
    ) {}
}