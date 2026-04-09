package com.example.space_api.service.constellation;

import com.example.space_api.dto.ConstellationEdge;
import com.example.space_api.dto.ConstellationFinderRequest;
import com.example.space_api.dto.ConstellationFinderResponse;
import com.example.space_api.dto.Star;
import com.example.space_api.model.ConstellationModels;
import com.example.space_api.util.MathUtils;

import java.util.*;

public class ConstellationFinderSolver {

    private static final double EPS = 1e-9;

    public ConstellationFinderResponse solve(ConstellationFinderRequest req) {
        validateRequest(req);

        var params = req.clusterParams();
        var stars = req.stars();
        int n = stars.size();
        if (n == 0) return new ConstellationFinderResponse(false, null);

        var adj = buildConnectivityGraph(stars, params.maxNeighborDistance());
        var components = findConnectedComponents(adj, n);

        var candidates = new ArrayList<ConstellationModels.Component>();
        for (var comp : components) {
            if (comp.size() < params.minSize() || comp.size() > params.maxSize()) continue;
            var mst = buildMST(comp, stars);
            if (mst != null) candidates.add(new ConstellationModels.Component(comp, mst));
        }

        var targetEdges = req.targetConstellation().edges();
        var matches = findMatchingConstellations(candidates, targetEdges, stars);

        return matches.size() == 1
                ? new ConstellationFinderResponse(true, matches.get(0))
                : new ConstellationFinderResponse(false, null);
    }

    private void validateRequest(ConstellationFinderRequest req) {
        if (req.clusterParams() == null) throw new IllegalArgumentException("Missing cluster params");
        if (req.targetConstellation() == null || req.targetConstellation().edges().isEmpty())
            throw new IllegalArgumentException("Invalid target constellation");
        var p = req.clusterParams();
        if (p.minSize() < 1 || p.maxSize() < p.minSize()) throw new IllegalArgumentException("Invalid size range");
    }

    private List<List<Integer>> buildConnectivityGraph(List<Star> stars, double maxDist) {
        int n = stars.size();
        List<List<Integer>> adj = new ArrayList<>();
        for (int i = 0; i < n; i++) adj.add(new ArrayList<>());
        for (int i = 0; i < n; i++) {
            for (int j = i + 1; j < n; j++) {
                double d = MathUtils.distance3d(
                        stars.get(i).x(), stars.get(i).y(), stars.get(i).z(),
                        stars.get(j).x(), stars.get(j).y(), stars.get(j).z());
                if (d <= maxDist + EPS) {
                    adj.get(i).add(j);
                    adj.get(j).add(i);
                }
            }
        }
        return adj;
    }

    private List<List<Integer>> findConnectedComponents(List<List<Integer>> adj, int n) {
        boolean[] visited = new boolean[n];
        List<List<Integer>> components = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            if (!visited[i]) {
                var comp = new ArrayList<Integer>();
                dfs(i, adj, visited, comp);
                components.add(comp);
            }
        }
        return components;
    }

    private void dfs(int v, List<List<Integer>> adj, boolean[] visited, List<Integer> comp) {
        visited[v] = true;
        comp.add(v);
        for (int to : adj.get(v)) if (!visited[to]) dfs(to, adj, visited, comp);
    }

    private List<ConstellationModels.GraphEdge> buildMST(List<Integer> vertices, List<Star> stars) {
        List<ConstellationModels.GraphEdge> edges = new ArrayList<>();
        for (int i = 0; i < vertices.size(); i++) {
            for (int j = i + 1; j < vertices.size(); j++) {
                int vi = vertices.get(i), vj = vertices.get(j);
                double d = MathUtils.distance3d(
                        stars.get(vi).x(), stars.get(vi).y(), stars.get(vi).z(),
                        stars.get(vj).x(), stars.get(vj).y(), stars.get(vj).z());
                edges.add(new ConstellationModels.GraphEdge(vi, vj, d));
            }
        }
        edges.sort(Comparator.comparingDouble(ConstellationModels.GraphEdge::weight));

        Map<Integer, Integer> parent = new HashMap<>();
        for (int v : vertices) parent.put(v, v);

        List<ConstellationModels.GraphEdge> mst = new ArrayList<>();
        for (var e : edges) {
            int ru = find(parent, e.u()), rv = find(parent, e.v());
            if (ru != rv) {
                parent.put(ru, rv);
                mst.add(e);
                if (mst.size() == vertices.size() - 1) break;
            }
        }
        return mst.size() == vertices.size() - 1 ? mst : null;
    }

    private int find(Map<Integer, Integer> parent, int v) {
        if (!parent.get(v).equals(v)) parent.put(v, find(parent, parent.get(v)));
        return parent.get(v);
    }

    private List<List<String>> findMatchingConstellations(List<ConstellationModels.Component> candidates,
                                                          List<ConstellationEdge> targetEdges,
                                                          List<Star> stars) {
        List<List<String>> matches = new ArrayList<>();
        int targetSize = getMaxVertexIndex(targetEdges) + 1;

        for (var cand : candidates) {
            if (cand.starIndices().size() != targetSize || cand.mst().size() != targetEdges.size()) continue;
            var mapping = checkIsomorphismWithOrder(cand, targetEdges, stars);
            if (mapping != null) {
                List<String> matchedNames = new ArrayList<>();
                for (int i = 0; i < targetSize; i++) {
                    Integer idx = mapping.get(i);
                    if (idx == null) { matchedNames = null; break; }
                    matchedNames.add(stars.get(idx).name());
                }
                if (matchedNames != null) {
                    matches.add(matchedNames);
                    if (matches.size() > 1) return matches;
                }
            }
        }
        return matches;
    }

    private Map<Integer, Integer> checkIsomorphismWithOrder(ConstellationModels.Component cand,
                                                            List<ConstellationEdge> targetEdges,
                                                            List<Star> stars) {
        var candRanks = getEdgeRanks(cand.mst());
        var targetRanks = getTargetEdgeRanks(targetEdges);
        if (!candRanks.equals(targetRanks)) return null;
        return bruteForceIsomorphism(cand.starIndices(), cand.mst(), targetEdges);
    }

    private List<Integer> getEdgeRanks(List<ConstellationModels.GraphEdge> edges) {
        var sorted = edges.stream().map(ConstellationModels.GraphEdge::weight).sorted().toList();
        return edges.stream().map(e -> sorted.indexOf(e.weight())).sorted().toList();
    }

    private List<Integer> getTargetEdgeRanks(List<ConstellationEdge> edges) {
        var sorted = edges.stream().map(ConstellationEdge::distance).sorted().toList();
        return edges.stream().map(e -> sorted.indexOf(e.distance())).sorted().toList();
    }

    private Map<Integer, Integer> bruteForceIsomorphism(List<Integer> comp,
                                                        List<ConstellationModels.GraphEdge> mst,
                                                        List<ConstellationEdge> targetEdges) {
        int n = comp.size();
        if (n > 8) return null;

        int[] perm = new int[n];
        for (int i = 0; i < n; i++) perm[i] = i;

        do {
            Map<Integer, Integer> mapping = new HashMap<>();
            for (int i = 0; i < n; i++) mapping.put(i, comp.get(perm[i]));
            if (structureMatches(mapping, mst, targetEdges)) return mapping;
        } while (nextPermutation(perm));

        return null;
    }

    private boolean structureMatches(Map<Integer, Integer> mapping,
                                     List<ConstellationModels.GraphEdge> mst,
                                     List<ConstellationEdge> targetEdges) {
        for (var te : targetEdges) {
            Integer u = mapping.get(te.from()), v = mapping.get(te.to());
            if (u == null || v == null) return false;
            boolean found = false;
            for (var me : mst) {
                if ((me.u() == u && me.v() == v) || (me.u() == v && me.v() == u)) {
                    found = true;
                    break;
                }
            }
            if (!found) return false;
        }
        return true;
    }

    private boolean nextPermutation(int[] arr) {
        int i = arr.length - 2;
        while (i >= 0 && arr[i] >= arr[i + 1]) i--;
        if (i < 0) return false;
        int j = arr.length - 1;
        while (arr[j] <= arr[i]) j--;
        int tmp = arr[i]; arr[i] = arr[j]; arr[j] = tmp;
        for (int l = i + 1, r = arr.length - 1; l < r; l++, r--) {
            tmp = arr[l]; arr[l] = arr[r]; arr[r] = tmp;
        }
        return true;
    }

    private int getMaxVertexIndex(List<ConstellationEdge> edges) {
        return edges.stream().mapToInt(e -> Math.max(e.from(), e.to())).max().orElse(0);
    }
}