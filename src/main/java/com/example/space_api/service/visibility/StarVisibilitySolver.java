package com.example.space_api.service.visibility;

import com.example.space_api.dto.*;
import com.example.space_api.util.MathUtils;

import java.util.*;

public class StarVisibilitySolver {

    private static final double EPS = 1e-9;
    private static final double MAX_SEARCH_TIME = 1e9;

    public StarVisibilityResponse solve(StarVisibilityRequest req) {
        validateRequest(req);
        double[] dir = normalizeVector(req.targetStarVector().x(), req.targetStarVector().y());
        var bodyMap = indexBodies(req.celestialBodies());
        var childrenMap = buildChildrenMap(req.celestialBodies());
        int requiredTime = req.observationParams().requiredTransmissionTime();
        var events = collectOcclusionEvents(dir, bodyMap, childrenMap, MAX_SEARCH_TIME);
        events.add(0.0);
        events.add(MAX_SEARCH_TIME);
        Collections.sort(events);
        for (int i = 0; i < events.size() - 1; i++) {
            double intervalStart = events.get(i);
            double intervalEnd = events.get(i + 1);
            double checkTime = (intervalStart + intervalEnd) / 2;
            if (isStarVisibleAtTime(checkTime, dir, bodyMap, childrenMap)) {
                double duration = intervalEnd - intervalStart;
                if (duration >= requiredTime - EPS) {
                    long waitTime = (long) Math.ceil(intervalStart);
                    String durationStr = (intervalEnd >= MAX_SEARCH_TIME - EPS) ? "inf" : String.valueOf((long) Math.floor(duration));
                    return new StarVisibilityResponse(true, waitTime, durationStr);
                }
            }
        }
        return new StarVisibilityResponse(false, null, null);
    }

    private void validateRequest(StarVisibilityRequest req) {
        if (req == null) throw new IllegalArgumentException("Null request");
        if (req.targetStarVector() == null) {
            throw new IllegalArgumentException("Missing target_star_vector");
        }

        double len = Math.hypot(req.targetStarVector().x(), req.targetStarVector().y());
        if (len < EPS) throw new IllegalArgumentException("Zero star vector");

        if (req.observationParams() == null) {
            throw new IllegalArgumentException("Missing observation_params");
        }

        int reqTime = req.observationParams().requiredTransmissionTime();
        if (reqTime < 1 || reqTime > 1_000_000) {
            throw new IllegalArgumentException("Invalid required_transmission_time");
        }

        if (req.celestialBodies() == null) {
            throw new IllegalArgumentException("Missing celestial_bodies");
        }

        Set<String> ids = new HashSet<>();
        for (var body : req.celestialBodies()) {
            if (body == null || body.id() == null || !ids.add(body.id())) {
                throw new IllegalArgumentException("Duplicate or null body id");
            }
            if (body.type() == null) {
                throw new IllegalArgumentException("Missing body type");
            }
            if ("star".equals(body.type())) {
                if (body.position() == null || body.radius() < 0) {
                    throw new IllegalArgumentException("Invalid star body");
                }
            } else {
                if (body.parentId() == null || body.orbitRadius() == null || body.radius() == null ||
                        body.angularVelocity() == null || body.initialAngle() == null ||
                        body.orbitRadius() < 0 || body.radius() < 0 || body.angularVelocity() <= 0 ||
                        body.initialAngle() < 0 || body.initialAngle() >= 360) {
                    throw new IllegalArgumentException("Invalid planet/moon body");
                }
            }
        }

        for (var body : req.celestialBodies()) {
            if (body.parentId() != null && !body.parentId().equals("Atlas") && !ids.contains(body.parentId())) {
                throw new IllegalArgumentException("Invalid parent_id reference");
            }
        }
    }
    private double[] normalizeVector(double x, double y) {
        double len = Math.sqrt(x * x + y * y);
        return new double[]{x / len, y / len};
    }

    private Map<String, CelestialBody> indexBodies(List<CelestialBody> bodies) {
        Map<String, CelestialBody> map = new HashMap<>();
        for (var b : bodies) if (b != null) map.put(b.id(), b);
        return map;
    }

    private Map<String, List<String>> buildChildrenMap(List<CelestialBody> bodies) {
        Map<String, List<String>> children = new HashMap<>();
        for (var b : bodies) {
            if (b != null && b.parentId() != null) {
                children.computeIfAbsent(b.parentId(), k -> new ArrayList<>()).add(b.id());
            }
        }
        return children;
    }

    private List<Double> collectOcclusionEvents(double[] dir,
                                                Map<String, CelestialBody> bodyMap,
                                                Map<String, List<String>> childrenMap,
                                                double maxTime) {
        List<Double> events = new ArrayList<>();
        for (var body : bodyMap.values()) {
            if (body == null || body.radius() == null || body.radius() <= EPS) continue;
            if ("star".equals(body.type())) continue;
            for (double t = 0; t <= maxTime; t += 60) {
                var pos = calculateBodyPosition(body, bodyMap, childrenMap, t);
                if (pos == null) continue;
                double dist = MathUtils.distancePointToRay(pos[0], pos[1], dir[0], dir[1]);
                if (Math.abs(dist - body.radius()) < 1e6) {
                    double eventTime = refineEventTime(body, dir, bodyMap, childrenMap, t, maxTime);
                    if (eventTime >= 0) events.add(eventTime);
                }
            }
        }
        return events;
    }

    private double refineEventTime(CelestialBody body, double[] dir,
                                   Map<String, CelestialBody> bodyMap,
                                   Map<String, List<String>> childrenMap,
                                   double guessTime, double maxTime) {
        double left = Math.max(0, guessTime - 30), right = Math.min(maxTime, guessTime + 30);
        for (int iter = 0; iter < 50; iter++) {
            double mid = (left + right) / 2;
            var pos = calculateBodyPosition(body, bodyMap, childrenMap, mid);
            if (pos == null) break;
            double dist = MathUtils.distancePointToRay(pos[0], pos[1], dir[0], dir[1]);
            if (Math.abs(dist - body.radius()) < 100) return mid;
            if (dist < body.radius()) left = mid;
            else right = mid;
        }
        return -1;
    }

    private double[] calculateBodyPosition(CelestialBody body,
                                           Map<String, CelestialBody> bodyMap,
                                           Map<String, List<String>> childrenMap,
                                           double timeSec) {
        if ("star".equals(body.type()) && body.position() != null) {
            return new double[]{body.position().x(), body.position().y()};
        }
        if (body.parentId() == null) return null;
        var parent = bodyMap.get(body.parentId());
        if (parent == null && !body.parentId().equals("Atlas")) return null;
        double[] parentPos = body.parentId().equals("Atlas")
                ? new double[]{0, 0}
                : calculateBodyPosition(parent, bodyMap, childrenMap, timeSec);
        if (parentPos == null || body.orbitRadius() == null) return null;
        double angle = MathUtils.orbitalAngle(
                body.initialAngle() != null ? body.initialAngle() : 0,
                body.angularVelocity() != null ? body.angularVelocity() : 0,
                timeSec,
                body.rotationClockwise() != null && body.rotationClockwise());
        return MathUtils.orbitalPosition(parentPos[0], parentPos[1], body.orbitRadius(), angle);
    }

    private boolean isStarVisibleAtTime(double timeSec, double[] dir,
                                        Map<String, CelestialBody> bodyMap,
                                        Map<String, List<String>> childrenMap) {
        for (var body : bodyMap.values()) {
            if (body == null || body.radius() == null || body.radius() <= EPS) continue;
            if ("star".equals(body.type())) continue;
            var pos = calculateBodyPosition(body, bodyMap, childrenMap, timeSec);
            if (pos == null) continue;
            if (MathUtils.rayIntersectsSphere(pos[0], pos[1], body.radius(), dir[0], dir[1])) {
                return false;
            }
        }
        return true;
    }
}