package com.example.space_api.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.util.List;

public record StarVisibilityRequest(
        @NotNull Vector2d targetStarVector,
        @NotNull @Valid List<CelestialBody> celestialBodies,
        @NotNull @Valid ObservationParams observationParams
) {}