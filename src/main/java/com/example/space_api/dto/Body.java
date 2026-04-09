package com.example.space_api.dto;


import java.util.List;

public record Body(
        String id,
        List<Assist> gravityAssists
) {
}