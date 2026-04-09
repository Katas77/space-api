package com.example.space_api.dto;

import jakarta.validation.constraints.NotNull;

public record ObservationParams(
        @NotNull String startTime,
        int requiredTransmissionTime
) {}