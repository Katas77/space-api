package com.example.space_api.service;

import com.example.space_api.dto.*;
import org.springframework.stereotype.Service;
import java.util.ArrayList;
import java.util.List;

@Service
public class AstronomyService {
    public CruiseResponse calculateCruise(CruiseRequest req) {
        double dist = distance(req.startPos(), req.targetPos());
        double baseDeltaV = dist * 0.01;
        double gravityBonus = 0.0;
        double minDistToBody = Double.MAX_VALUE;
        for (var body : req.bodies()) {
            double d = distance(req.startPos(), body.pos());
            if (d < minDistToBody) minDistToBody = d;
            gravityBonus += body.mass() / (d + 1.0) * 0.5;
        }
        double optimalDeltaV = Math.max(0.1, baseDeltaV - gravityBonus);
        double maneuverTime = dist / (Math.sqrt(optimalDeltaV) * 10.0);
        List<double[]> trajectory = new ArrayList<>();
        for (int i = 0; i <= 4; i++) {
            double t = (double) i / 4.0;
            double[] pt = new double[3];
            for (int j = 0; j < 3; j++) {
                pt[j] = req.startPos()[j] + (req.targetPos()[j] - req.startPos()[j]) * t;
            }
            trajectory.add(pt);
        }
        return new CruiseResponse(Math.round(optimalDeltaV * 100.0) / 100.0,
                Math.round(maneuverTime * 100.0) / 100.0,
                trajectory, "success");
    }

    public VisibilityResponse findVisibilityWindow(VisibilityRequest req) {
        List<VisibilityResponse.Window> windows = new ArrayList<>();
        double step = 0.1;
        boolean isVisible = false;
        double windowStart = req.timeRange().start();
        for (double t = req.timeRange().start(); t <= req.timeRange().end(); t += step) {
            boolean blocked = false;
            for (var occ : req.occluders()) {
                if (lineIntersectsSphere(req.observerPos(), req.targetPos(), occ.center(), occ.radius())) {
                    blocked = true;
                    break;
                }
            }
            if (!blocked && !isVisible) {
                windowStart = t;
                isVisible = true;
            } else if ((blocked || t >= req.timeRange().end()) && isVisible) {
                windows.add(new VisibilityResponse.Window(windowStart, t));
                isVisible = false;
            }
        }
        return new VisibilityResponse(windows, "success");
    }

    public ConstellationResponse findConstellation(ConstellationRequest req) {
        if (req.stars().size() < req.pattern().size()) {
            return new ConstellationResponse(false, List.of(), "not_enough_stars");
        }
        double[][] patternDist = computeDistMatrix(req.pattern());
        double bestError = Double.MAX_VALUE;
        List<double[]> bestMatch = List.of();
        if (req.stars().size() >= req.pattern().size()) {
            List<double[]> candidate = req.stars().subList(0, req.pattern().size());
            double[][] candidateDist = computeDistMatrix(candidate);
            double err = matrixRMSDiff(patternDist, candidateDist);
            if (err <= req.maxError()) {
                bestMatch = new ArrayList<>(candidate);
                bestError = err;
            }
        }
        return new ConstellationResponse(bestError <= req.maxError(), bestMatch, "success");
    }

    private double distance(double[] a, double[] b) {
        double sum = 0;
        for (int i = 0; i < a.length; i++) sum += Math.pow(a[i] - b[i], 2);
        return Math.sqrt(sum);
    }

    private boolean lineIntersectsSphere(double[] a, double[] b, double[] center, double radius) {
        double[] ab = {b[0]-a[0], b[1]-a[1], b[2]-a[2]};
        double[] ac = {center[0]-a[0], center[1]-a[1], center[2]-a[2]};
        double t = dot(ab, ac) / dot(ab, ab);
        if (t < 0 || t > 1) return false;
        double[] proj = {a[0] + t*ab[0], a[1] + t*ab[1], a[2] + t*ab[2]};
        return distance(proj, center) <= radius;
    }

    private double dot(double[] a, double[] b) {
        return a[0]*b[0] + a[1]*b[1] + a[2]*b[2];
    }

    private double[][] computeDistMatrix(List<double[]> points) {
        int n = points.size();
        double[][] m = new double[n][n];
        for (int i=0; i<n; i++)
            for (int j=0; j<n; j++)
                m[i][j] = distance(points.get(i), points.get(j));
        return m;
    }

    private double matrixRMSDiff(double[][] a, double[][] b) {
        int n = a.length;
        double sum = 0;
        for (int i=0; i<n; i++)
            for (int j=0; j<n; j++)
                sum += Math.pow(a[i][j] - b[i][j], 2);
        return Math.sqrt(sum / (n*n));
    }
}
