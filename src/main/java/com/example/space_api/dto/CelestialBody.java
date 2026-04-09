package com.example.space_api.dto;

import jakarta.validation.constraints.NotNull;

public record CelestialBody(
        @NotNull String type,
        @NotNull String id,
        Vector2d position,
        Double radius,
        String parentId,
        Double orbitRadius,
        Double angularVelocity,
        Double initialAngle,
        Boolean rotationClockwise
) {}