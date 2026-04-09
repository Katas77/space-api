package com.example.space_api.service.robinson;

import com.example.space_api.dto.RobinsonCruiseRequest;
import com.example.space_api.dto.RobinsonCruiseResponse;
import com.example.space_api.model.RobinsonModels;
import com.example.space_api.util.MathUtils;

import java.util.*;

public class RobinsonCruiseSolver {

    private static final double EPS = 1e-9;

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
        if (req.massShuttle() <= EPS || req.massFuelUnit() <= EPS || req.powerPerUnit() <= EPS) {
            throw new IllegalArgumentException("Invalid physical parameters");
        }
        if (req.oxygenTime() < 0 || req.totalFuel() < 0 || req.fuelConsumption() <= 0) {
            throw new IllegalArgumentException("Negative resources or invalid consumption");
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

        double fuelNeededForLaunch = req.massShuttle() * req.fuelConsumption();
        int fuelAfterLaunch = req.totalFuel() - (int) Math.ceil(fuelNeededForLaunch);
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

            String stateKey = cur.node() + "|" + cur.fuel();
            if (bestTime.getOrDefault(stateKey, Double.MAX_VALUE) < cur.time() - EPS) continue;
            bestTime.put(stateKey, cur.time());

            for (var nextEdge : graph.getOrDefault(cur.node(), List.of())) {
                var result = simulateEdgeFlight(cur, nextEdge, req);
                if (result != null && result.time() <= req.oxygenTime() + EPS) {
                    String nextKey = nextEdge.to() + "|" + result.fuel();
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

    private RobinsonModels.FlightResult simulateEdgeFlight(RobinsonModels.State cur,
                                                           RobinsonModels.EdgeInfo edge,
                                                           RobinsonCruiseRequest req) {
        double remainingDist = edge.distance();
        int fuel = cur.fuel();
        double velocity = cur.velocity();
        double time = cur.time();
        double mass = cur.mass();

        int maxAccelFuel = fuel / 2;
        for (int i = 0; i < maxAccelFuel && fuel > 0 && remainingDist > EPS; i++) {
            double traveled = edge.distance() - remainingDist;
            if (traveled > edge.distance() / 2.0 + EPS) break;

            fuel--;
            mass -= req.massFuelUnit();
            double accel = req.powerPerUnit() / mass;
            velocity += accel;
            double avgVelocity = velocity - accel / 2.0;
            remainingDist -= avgVelocity;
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
            v = Math.max(0, v - req.powerPerUnit() / m);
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