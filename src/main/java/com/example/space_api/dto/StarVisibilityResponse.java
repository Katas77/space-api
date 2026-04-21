package com.example.space_api.dto;


public record StarVisibilityResponse(
        boolean found,
        Long next_fitting_interval_in,
        Object interval_duration
) {}