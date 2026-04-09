package com.example.space_api.controller;

import com.example.space_api.dto.*;
import com.example.space_api.service.SpaceService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1")
public class SpaceApiController {

    private final SpaceService service;

    public SpaceApiController(SpaceService service) {
        this.service = service;
    }

    @PostMapping("/robinson_cruise")
    public ResponseEntity<RobinsonCruiseResponse> robinsonCruise(@Valid @RequestBody RobinsonCruiseRequest req) {
        return ResponseEntity.ok(service.solveRobinsonCruise(req));
    }

    @PostMapping("/star_visibility")
    public ResponseEntity<StarVisibilityResponse> starVisibility(@Valid @RequestBody StarVisibilityRequest req) {
        return ResponseEntity.ok(service.solveStarVisibility(req));
    }

    @PostMapping("/constellation_finder")
    public ResponseEntity<ConstellationFinderResponse> constellationFinder(@Valid @RequestBody ConstellationFinderRequest req) {
        return ResponseEntity.ok(service.solveConstellationFinder(req));
    }
}