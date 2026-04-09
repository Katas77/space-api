package com.example.space_api.dto;

import jakarta.validation.constraints.NotNull;

public record Star(
        @NotNull String name,
        double x,
        double y,
        double z
) {}