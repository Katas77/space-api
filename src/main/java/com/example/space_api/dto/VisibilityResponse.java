package com.example.space_api.dto;

import java.util.List;

public record VisibilityResponse(
        List<Window> windows,
        String status
) {
    public record Window(
            double start,
            double end
    ) {}
}