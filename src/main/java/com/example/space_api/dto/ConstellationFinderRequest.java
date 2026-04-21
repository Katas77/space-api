package com.example.space_api.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.util.List;

public record ConstellationFinderRequest(
        @NotNull @Valid List<Star> stars,
        @NotNull @Valid ClusterParams clusterParams,
        @NotNull @Valid TargetConstellation targetConstellation
) {}