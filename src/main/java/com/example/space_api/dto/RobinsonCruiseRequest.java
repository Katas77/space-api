package com.example.space_api.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.util.List;

public record RobinsonCruiseRequest(
        double massShuttle,
        double massFuelUnit,
        double powerPerUnit,
        int oxygenTime,
        int totalFuel,
        double fuelConsumption,
        @NotNull @Valid List<Body> bodies,
        @NotNull @Valid List<Edge> edges
) {}