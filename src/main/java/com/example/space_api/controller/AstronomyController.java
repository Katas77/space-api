package com.example.space_api.controller;

import com.example.space_api.dto.*;
import com.example.space_api.service.AstronomyService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class AstronomyController {

    private final AstronomyService service;

    public AstronomyController(AstronomyService service) {
        this.service = service;
    }

    @PostMapping("/cruise")
    public ResponseEntity<CruiseResponse> cruise(@Valid @RequestBody CruiseRequest req) {
        return ResponseEntity.ok(service.calculateCruise(req));
    }

    @PostMapping("/visibility")
    public ResponseEntity<VisibilityResponse> visibility(@Valid @RequestBody VisibilityRequest req) {
        return ResponseEntity.ok(service.findVisibilityWindow(req));
    }

    @PostMapping("/constellation")
    public ResponseEntity<ConstellationResponse> constellation(@Valid @RequestBody ConstellationRequest req) {
        return ResponseEntity.ok(service.findConstellation(req));
    }
}