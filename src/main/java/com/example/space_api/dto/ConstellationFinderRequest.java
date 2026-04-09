package com.example.space_api.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import java.util.List;

public record ConstellationFinderRequest(
        @NotEmpty @Valid List<Star> stars,
        @Valid ClusterParams clusterParams,
        @Valid TargetConstellation targetConstellation
) {}