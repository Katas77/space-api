package com.example.space_api.dto;

import java.util.List;

public record ConstellationFinderResponse(
        boolean found,
        List<String> matchedStars // null, если found=false
) {}