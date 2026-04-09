package com.example.space_api.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.util.List;

public record StarVisibilityRequest(
        @NotNull Vector2d targetStarVector,
        @NotEmpty @Valid List<CelestialBody> celestialBodies,
        @Valid ObservationParams observationParams
) {}