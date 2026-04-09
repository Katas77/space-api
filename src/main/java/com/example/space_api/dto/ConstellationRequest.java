package com.example.space_api.dto;

import jakarta.validation.constraints.NotEmpty;
import java.util.List;

public record ConstellationRequest(
        @NotEmpty List<double[]> stars,
        @NotEmpty List<double[]> pattern,
        double maxError
) {}