package com.example.space_api.dto;

public record StarVisibilityResponse(
        boolean found,
        Long nextFittingIntervalIn,   
        String intervalDuration
) {}