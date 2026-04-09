package com.example.space_api.model;

import java.util.List;

public class RobinsonModels {

    public record EdgeInfo(String to, double distance) {}

    public record State(
            String node,
            int fuel,
            double velocity,
            double time,
            List<String> path,
            double mass
    ) {}

    public record FlightResult(int fuel, double velocity, double time, double mass) {}

    public record AssistResult(double velocityGain, int fuelCost, int timeCost) {}
}