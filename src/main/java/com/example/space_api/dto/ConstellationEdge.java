package com.example.space_api.dto;

public record ConstellationEdge(
        int from,
        int to,
        double distance
) {}