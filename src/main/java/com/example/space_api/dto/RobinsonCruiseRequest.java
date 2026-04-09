package com.example.space_api.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import java.util.List;

public record RobinsonCruiseRequest(
        double massShuttle,
        double massFuelUnit,
        double powerPerUnit,
        int oxygenTime,
        int totalFuel,
        double fuelConsumption,
        @NotEmpty @Valid List<Body> bodies,
        @NotEmpty @Valid List<Edge> edges
) {}