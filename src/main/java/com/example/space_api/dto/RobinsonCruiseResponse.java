package com.example.space_api.dto;

import java.util.List;

public record RobinsonCruiseResponse(
        boolean canReach,
        Double minFlightTime,
        List<String> route
) {}