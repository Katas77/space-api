package com.example.space_api.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public record TargetConstellation(
        @NotNull @Valid List<ConstellationEdge> edges
) {}