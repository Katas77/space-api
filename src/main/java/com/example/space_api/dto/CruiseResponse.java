package com.example.space_api.dto;

import java.util.List;

public record CruiseResponse(
        double deltaV,
        double maneuverTime,
        List<double[]> trajectoryPoints,
        String status
) {}