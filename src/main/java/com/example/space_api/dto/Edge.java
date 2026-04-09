package com.example.space_api.dto;

import jakarta.validation.constraints.NotNull;

public record Edge(
        @NotNull String from,
        @NotNull String to,
        double distance
) {}