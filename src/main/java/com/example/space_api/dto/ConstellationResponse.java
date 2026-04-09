package com.example.space_api.dto;

import java.util.List;

public record ConstellationResponse(
        boolean found,
        List<double[]> matchedStars,
        String status
) {}