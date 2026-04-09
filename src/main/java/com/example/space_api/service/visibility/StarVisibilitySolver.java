package com.example.space_api.service.visibility;

import com.example.space_api.dto.CelestialBody;
import com.example.space_api.dto.StarVisibilityRequest;
import com.example.space_api.dto.StarVisibilityResponse;
import com.example.space_api.model.VisibilityModels;
import com.example.space_api.util.MathUtils;

import java.util.*;

public class StarVisibilitySolver {

    private static final double EPS = 1e-9;

    public StarVisibilityResponse solve(StarVisibilityRequest req) {
        validateRequest(req);

        double[] dir = normalizeVector(req.targetStarVector().x(), req.targetStarVector().y());
        var bodyMap = indexBodies(req.celestialBodies());
        var childrenMap = buildChildrenMap(req.celestialBodies());

        int requiredTime = req.observationParams().requiredTransmissionTime();
        double maxSearchTime = 1e9;
        double t = 0;

        while (t <= maxSearchTime) {
            if (isStarVisibleAtTime(t, dir, bodyMap, childrenMap)) {
                double windowEnd = findWindowEnd(t, dir, bodyMap, childrenMap, maxSearchTime);
                double duration = windowEnd - t;

                if (duration >= requiredTime - EPS) {
                    String durationStr = (windowEnd >= maxSearchTime - 1) ? "inf" : String.valueOf((long) duration);
                    return new StarVisibilityResponse(true, (long) t, durationStr);
                }
                t = windowEnd;
            } else {
                t += 1.0;
            }
        }
        return new StarVisibilityResponse(false, null, null);
    }

    private void validateRequest(StarVisibilityRequest req) {
        if (req.observationParams() == null || req.observationParams().requiredTransmissionTime() <= 0) {
            throw new IllegalArgumentException("Invalid observation params");
        }
        double len = Math.hypot(req.targetStarVector().x(), req.targetStarVector().y());
        if (len < EPS) throw new IllegalArgumentException("Zero star vector");
    }

    private double[] normalizeVector(double x, double y) {
        double len = Math.sqrt(x * x + y * y);
        return new double[]{x / len, y / len};
    }

    private Map<String, CelestialBody> indexBodies(List<CelestialBody> bodies) {
        Map<String, CelestialBody> map = new HashMap<>();
        for (var b : bodies) map.put(b.id(), b);
        return map;
    }

    private Map<String, List<String>> buildChildrenMap(List<CelestialBody> bodies) {
        Map<String, List<String>> children = new HashMap<>();
        for (var b : bodies) {
            if (b.parentId() != null) {
                children.computeIfAbsent(b.parentId(), k -> new ArrayList<>()).add(b.id());
            }
        }
        return children;
    }

    private boolean isStarVisibleAtTime(double timeSec, double[] dir,
                                        Map<String, CelestialBody> bodyMap,
                                        Map<String, List<String>> childrenMap) {
        Map<String, VisibilityModels.BodyPosition> positions = new HashMap<>();

        for (var body : bodyMap.values()) {
            if ("star".equals(body.type()) && body.position() != null) {
                positions.put(body.id(), new VisibilityModels.BodyPosition(
                        body.position().x(), body.position().y()));
            }
        }

        computePositionsRecursive("Atlas", new VisibilityModels.BodyPosition(0, 0),
                timeSec, bodyMap, childrenMap, positions);

        for (var body : bodyMap.values()) {
            if (body.radius() == null || body.radius() <= EPS) continue;
            var pos = positions.get(body.id());
            if (pos == null) continue;
            if (MathUtils.rayIntersectsSphere(pos.x(), pos.y(), body.radius(), dir[0], dir[1])) {
                return false;
            }
        }
        return true;
    }

    private void computePositionsRecursive(String parentId, VisibilityModels.BodyPosition parentPos,
                                           double timeSec,
                                           Map<String, CelestialBody> bodyMap,
                                           Map<String, List<String>> childrenMap,
                                           Map<String, VisibilityModels.BodyPosition> positions) {
        for (String childId : childrenMap.getOrDefault(parentId, List.of())) {
            var body = bodyMap.get(childId);
            if (body == null || body.orbitRadius() == null) continue;

            double angle = MathUtils.orbitalAngle(
                    body.initialAngle() != null ? body.initialAngle() : 0,
                    body.angularVelocity() != null ? body.angularVelocity() : 0,
                    timeSec,
                    body.rotationClockwise() != null && body.rotationClockwise());

            var childPos = MathUtils.orbitalPosition(parentPos.x(), parentPos.y(), body.orbitRadius(), angle);
            positions.put(childId, new VisibilityModels.BodyPosition(childPos[0], childPos[1]));

            computePositionsRecursive(childId, new VisibilityModels.BodyPosition(childPos[0], childPos[1]),
                    timeSec, bodyMap, childrenMap, positions);
        }
    }

    private double findWindowEnd(double startTime, double[] dir,
                                 Map<String, CelestialBody> bodyMap,
                                 Map<String, List<String>> childrenMap,
                                 double maxTime) {
        double left = startTime, right = Math.min(startTime + 1e6, maxTime);
        while (right - left > 0.1) {
            double mid = (left + right) / 2;
            if (isStarVisibleAtTime(mid, dir, bodyMap, childrenMap)) left = mid;
            else right = mid;
        }
        return left;
    }
}