package com.example.space_api.service;

import com.example.space_api.dto.*;
import com.example.space_api.service.robinson.RobinsonCruiseSolver;
import com.example.space_api.service.visibility.StarVisibilitySolver;
import com.example.space_api.service.constellation.ConstellationFinderSolver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class SpaceService {

    private static final Logger log = LoggerFactory.getLogger(SpaceService.class);

    private final RobinsonCruiseSolver robinsonSolver;
    private final StarVisibilitySolver visibilitySolver;
    private final ConstellationFinderSolver constellationSolver;

    public SpaceService() {
        this.robinsonSolver = new RobinsonCruiseSolver();
        this.visibilitySolver = new StarVisibilitySolver();
        this.constellationSolver = new ConstellationFinderSolver();
    }

    public RobinsonCruiseResponse solveRobinsonCruise(RobinsonCruiseRequest req) {
        try {
            return robinsonSolver.solve(req);
        } catch (Exception e) {
            log.error("Robinson error", e);
            throw new IllegalArgumentException("Invalid request parameters", e);
        }
    }

    public StarVisibilityResponse solveStarVisibility(StarVisibilityRequest req) {
        try {
            return visibilitySolver.solve(req);
        } catch (Exception e) {
            log.error("Visibility error", e);
            throw new IllegalArgumentException("Error processing visibility request", e);
        }
    }

    public ConstellationFinderResponse solveConstellationFinder(ConstellationFinderRequest req) {
        try {
            return constellationSolver.solve(req);
        } catch (Exception e) {
            log.error("Constellation error", e);
            throw new IllegalArgumentException("Error processing constellation request", e);
        }
    }
}