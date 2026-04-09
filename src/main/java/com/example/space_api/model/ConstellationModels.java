package com.example.space_api.model;

import java.util.List;

public class ConstellationModels {
    public record GraphEdge(int u, int v, double weight) {}
    public record Component(List<Integer> starIndices, List<GraphEdge> mst) {}
}