package com.example.space_api.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import java.util.List;

public record TargetConstellation(
        @NotEmpty @Valid List<ConstellationEdge> edges
) {}