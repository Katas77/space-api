package com.example.space_api.service.robinson;

import com.example.space_api.dto.*;
import com.example.space_api.model.RobinsonModels;
import com.example.space_api.util.MathUtils;

import java.util.*;

public class RobinsonCruiseSolver {

    private static final double EPS = 1e-9;
    private static final double VELOCITY_BUCKET = 10.0;

    public RobinsonCruiseResponse solve(RobinsonCruiseRequest req) {
        validateRequest(req);
        var graph = buildGraph(req);
        var allNodes = collectAllNodes(req);
        if (!allNodes.contains("start_point") || !allNodes.contains("rescue_point")) {
            return new RobinsonCruiseResponse(false, null, null);
        }
        var result = dijkstraWithState(req, graph);
        if (result == null) {
            return new RobinsonCruiseResponse(false, null, null);
        }
        return new RobinsonCruiseResponse(
                true,
                MathUtils.roundToOneDecimal(result.time()),
                result.path()
        );
    }

    private void validateRequest(RobinsonCruiseRequest req) {
        if (req == null) throw new IllegalArgumentException("Null request");

        if (req.massShuttle() <= 0) {
            throw new IllegalArgumentException("Invalid mass_shuttle");
        }
        if (req.massFuelUnit() <= 0) {
            throw new IllegalArgumentException("Invalid mass_fuel_unit");
        }
        if (req.powerPerUnit() <= 0) {
            throw new IllegalArgumentException("Invalid power_per_unit");
        }
        if (req.oxygenTime() < 0) {
            throw new IllegalArgumentException("Invalid oxygen_time");
        }
        if (req.totalFuel() < 0) {
            throw new IllegalArgumentException("Invalid total_fuel");
        }
        if (req.fuelConsumption() <= 0) {
            throw new IllegalArgumentException("Invalid fuel_consumption");
        }
        if (req.bodies() == null) {
            throw new IllegalArgumentException("Missing bodies");
        }
        if (req.edges() == null || req.edges().isEmpty()) {
            throw new IllegalArgumentException("Missing or empty edges");
        }

        Set<String> bodyIds = new HashSet<>();
        for (var body : req.bodies()) {
            if (body == null || body.id() == null || !bodyIds.add(body.id())) {
                throw new IllegalArgumentException("Duplicate or null body id");
            }
            if (body.gravityAssists() != null) {
                for (var assist : body.gravityAssists()) {
                    if (assist == null || assist.velocityGain() < 0 ||
                            assist.fuelConsumption() < 0 || assist.timeToExecute() < 0) {
                        throw new IllegalArgumentException("Invalid gravity assist");
                    }
                }
            }
        }

        for (var edge : req.edges()) {
            if (edge == null || edge.from() == null || edge.to() == null || edge.distance() < 0) {
                throw new IllegalArgumentException("Invalid edge");
            }
        }
    }
    private Map<String, List<RobinsonModels.EdgeInfo>> buildGraph(RobinsonCruiseRequest req) {
        Map<String, List<RobinsonModels.EdgeInfo>> graph = new HashMap<>();
        for (var edge : req.edges()) {
            graph.computeIfAbsent(edge.from(), k -> new ArrayList<>())
                    .add(new RobinsonModels.EdgeInfo(edge.to(), edge.distance()));
            graph.computeIfAbsent(edge.to(), k -> new ArrayList<>())
                    .add(new RobinsonModels.EdgeInfo(edge.from(), edge.distance()));
        }
        return graph;
    }

    private Set<String> collectAllNodes(RobinsonCruiseRequest req) {
        Set<String> nodes = new HashSet<>(List.of("start_point", "rescue_point"));
        for (var body : req.bodies()) nodes.add(body.id());
        for (var edge : req.edges()) {
            nodes.add(edge.from());
            nodes.add(edge.to());
        }
        return nodes;
    }

    private RobinsonModels.State dijkstraWithState(RobinsonCruiseRequest req,
                                                   Map<String, List<RobinsonModels.EdgeInfo>> graph) {
        PriorityQueue<RobinsonModels.State> pq = new PriorityQueue<>(
                Comparator.comparingDouble(RobinsonModels.State::time)
        );
        Map<String, Double> bestTime = new HashMap<>();
        int fuelAfterLaunch = calculateFuelAfterLaunch(req);
        if (fuelAfterLaunch < 0) return null;
        double initialMass = req.massShuttle() + fuelAfterLaunch * req.massFuelUnit();
        pq.offer(new RobinsonModels.State(
                "start_point", fuelAfterLaunch, 0.0, 0.0,
                List.of("start_point"), initialMass
        ));
        while (!pq.isEmpty()) {
            var cur = pq.poll();
            if (cur.node().equals("rescue_point")) {
                if (canDecelerateToZero(cur, req)) return cur;
                continue;
            }
            String stateKey = cur.node() + "|" + cur.fuel() + "|" + (long)(cur.velocity() / VELOCITY_BUCKET);
            if (bestTime.getOrDefault(stateKey, Double.MAX_VALUE) < cur.time() - EPS) continue;
            bestTime.put(stateKey, cur.time());
            for (var nextEdge : graph.getOrDefault(cur.node(), List.of())) {
                var result = simulateEdgeFlight(cur, nextEdge, req);
                if (result != null && result.time() <= req.oxygenTime() + EPS) {
                    String nextKey = nextEdge.to() + "|" + result.fuel() + "|" + (long)(result.velocity() / VELOCITY_BUCKET);
                    if (result.time() < bestTime.getOrDefault(nextKey, Double.MAX_VALUE) - EPS) {
                        List<String> newPath = new ArrayList<>(cur.path());
                        newPath.add(nextEdge.to());
                        pq.offer(new RobinsonModels.State(
                                nextEdge.to(), result.fuel(), result.velocity(),
                                result.time(), newPath, result.mass()
                        ));
                    }
                }
            }
        }
        return null;
    }

    private int calculateFuelAfterLaunch(RobinsonCruiseRequest req) {
        long fuelForLaunch = (long) Math.ceil(req.massShuttle() * req.fuelConsumption());
        if (fuelForLaunch > req.totalFuel()) return -1;
        return req.totalFuel() - (int) fuelForLaunch;
    }

    private RobinsonModels.FlightResult simulateEdgeFlight(RobinsonModels.State cur,
                                                           RobinsonModels.EdgeInfo edge,
                                                           RobinsonCruiseRequest req) {
        double remainingDist = edge.distance();
        int fuel = cur.fuel();
        double velocity = cur.velocity();
        double time = cur.time();
        double mass = cur.mass();
        double traveledDuringAccel = 0.0;
        int maxAccelFuel = fuel / 2;
        for (int i = 0; i < maxAccelFuel && fuel > 0 && remainingDist > EPS; i++) {
            if (traveledDuringAccel > edge.distance() / 2.0 + EPS) break;
            fuel--;
            mass -= req.massFuelUnit();
            double accel = req.powerPerUnit() / mass;
            velocity += accel;
            remainingDist -= velocity;
            traveledDuringAccel += velocity;
            time += 1.0;
            if (remainingDist <= EPS) return tryDecelerate(fuel, velocity, time, mass, req);
        }
        var bestAssist = findBestAssist(cur.node(), req);
        if (bestAssist != null && fuel >= bestAssist.fuelCost()) {
            velocity += bestAssist.velocityGain();
            fuel -= bestAssist.fuelCost();
            time += bestAssist.timeCost();
        }
        if (velocity > EPS && remainingDist > EPS) {
            time += remainingDist / velocity;
            remainingDist = 0;
        }
        return remainingDist <= EPS ? tryDecelerate(fuel, velocity, time, mass, req) : null;
    }

    private RobinsonModels.AssistResult findBestAssist(String nodeId, RobinsonCruiseRequest req) {
        RobinsonModels.AssistResult best = null;
        double bestEfficiency = 0;
        for (var body : req.bodies()) {
            if (!body.id().equals(nodeId)) continue;
            for (var assist : body.gravityAssists()) {
                if (assist.fuelConsumption() <= 0) continue;
                double efficiency = assist.velocityGain() / assist.fuelConsumption();
                if (efficiency > bestEfficiency + EPS) {
                    bestEfficiency = efficiency;
                    best = new RobinsonModels.AssistResult(
                            assist.velocityGain(), assist.fuelConsumption(), assist.timeToExecute());
                }
            }
            break;
        }
        return best;
    }

    private RobinsonModels.FlightResult tryDecelerate(int fuel, double velocity,
                                                      double time, double mass,
                                                      RobinsonCruiseRequest req) {
        double v = velocity, m = mass, t = time;
        int f = fuel;
        while (v > EPS && f > 0) {
            f--;
            m -= req.massFuelUnit();
            double decel = req.powerPerUnit() / m;
            if (v <= decel + EPS) {
                t += 1.0;
                v = 0;
                break;
            }
            v -= decel;
            t += 1.0;
        }
        return v < 0.1 ? new RobinsonModels.FlightResult(f, 0.0, t, m) : null;
    }

    private boolean canDecelerateToZero(RobinsonModels.State state, RobinsonCruiseRequest req) {
        double v = state.velocity(), m = state.mass();
        int f = state.fuel();
        while (v > EPS && f > 0) {
            f--;
            m -= req.massFuelUnit();
            v = Math.max(0, v - req.powerPerUnit() / m);
        }
        return v < 0.1;
    }
}