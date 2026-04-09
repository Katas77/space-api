package com.example.space_api.dto;

public record Assist(
        double velocityGain,
        int fuelConsumption,
        int timeToExecute
) {}