package com.example.space_api.dto;

public record ClusterParams(
        int minSize,
        int maxSize,
        double maxNeighborDistance
) {}