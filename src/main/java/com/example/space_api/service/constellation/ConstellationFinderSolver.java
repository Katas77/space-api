package com.example.space_api.service.constellation;

import com.example.space_api.dto.*;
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
        if (!isValidTree(targetEdges)) {
            throw new IllegalArgumentException("Invalid target constellation");
        }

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
        if (req.stars() == null) throw new IllegalArgumentException("Missing stars");
        Set<String> names = new HashSet<>();
        for (var s : req.stars()) {
            if (s.name() == null || !names.add(s.name())) throw new IllegalArgumentException("Duplicate star name");
        }
    }

    private boolean isValidTree(List<ConstellationEdge> edges) {
        if (edges == null || edges.isEmpty()) return false;
        Set<Integer> vertices = new HashSet<>();
        for (var e : edges) {
            vertices.add(e.from());
            vertices.add(e.to());
        }
        int n = vertices.size();
        if (edges.size() != n - 1) return false;

        Map<Integer, List<Integer>> adj = new HashMap<>();
        for (var v : vertices) adj.put(v, new ArrayList<>());
        for (var e : edges) {
            adj.get(e.from()).add(e.to());
            adj.get(e.to()).add(e.from());
        }

        Set<Integer> visited = new HashSet<>();
        validateTreeDfs(vertices.iterator().next(), adj, visited);
        return visited.size() == n;
    }

    private void validateTreeDfs(Integer node, Map<Integer, List<Integer>> adj, Set<Integer> visited) {
        if (node == null || visited.contains(node)) return;
        visited.add(node);
        for (Integer neighbor : adj.getOrDefault(node, List.of())) {
            validateTreeDfs(neighbor, adj, visited);
        }
    }

    private List<List<Integer>> buildConnectivityGraph(List<Star> stars, double maxDist) {
        int n = stars.size();
        List<List<Integer>> adj = new ArrayList<>(n);
        for (int i = 0; i < n; i++) adj.add(new ArrayList<>());
        for (int i = 0; i < n; i++) {
            for (int j = i + 1; j < n; j++) {
                double d = MathUtils.distance3d(stars.get(i).x(), stars.get(i).y(), stars.get(i).z(),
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
                componentDfs(i, adj, visited, comp);
                components.add(comp);
            }
        }
        return components;
    }

    private void componentDfs(int v, List<List<Integer>> adj, boolean[] visited, List<Integer> comp) {
        visited[v] = true;
        comp.add(v);
        for (int to : adj.get(v)) {
            if (!visited[to]) componentDfs(to, adj, visited, comp);
        }
    }

    private List<ConstellationModels.GraphEdge> buildMST(List<Integer> vertices, List<Star> stars) {
        List<ConstellationModels.GraphEdge> edges = new ArrayList<>();
        for (int i = 0; i < vertices.size(); i++) {
            for (int j = i + 1; j < vertices.size(); j++) {
                int vi = vertices.get(i), vj = vertices.get(j);
                double d = MathUtils.distance3d(stars.get(vi).x(), stars.get(vi).y(), stars.get(vi).z(),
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
        String targetCanonical = getCanonicalForm(targetEdges, targetSize);
        var targetEdgeRanks = getEdgeRanksMap(targetEdges);

        for (var cand : candidates) {
            if (cand.starIndices().size() != targetSize || cand.mst().size() != targetEdges.size()) continue;
            String candCanonical = getCanonicalFormForComponent(cand, stars);
            if (!candCanonical.equals(targetCanonical)) continue;
            var candEdgeRanks = getEdgeRanksMapForComponent(cand, stars);
            if (!edgeRanksMatch(candEdgeRanks, targetEdgeRanks)) continue;
            var mapping = findVertexMapping(cand, targetEdges, stars);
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

    private String getCanonicalForm(List<ConstellationEdge> edges, int n) {
        Map<Integer, List<Integer>> adj = new HashMap<>();
        for (int i = 0; i < n; i++) adj.put(i, new ArrayList<>());
        for (var e : edges) {
            adj.get(e.from()).add(e.to());
            adj.get(e.to()).add(e.from());
        }
        List<Integer> centers = findTreeCenters(adj, n);
        List<String> codes = new ArrayList<>();
        for (int center : centers) codes.add(encodeTree(center, -1, adj));
        Collections.sort(codes);
        return codes.get(0);
    }

    private String getCanonicalFormForComponent(ConstellationModels.Component comp, List<Star> stars) {
        List<ConstellationEdge> edges = new ArrayList<>();
        Map<Integer, Integer> indexMap = new HashMap<>();
        List<Integer> vertices = comp.starIndices();
        for (int i = 0; i < vertices.size(); i++) indexMap.put(vertices.get(i), i);
        for (var e : comp.mst()) {
            int u = indexMap.get(e.u()), v = indexMap.get(e.v());
            edges.add(new ConstellationEdge(u, v, 0));
        }
        return getCanonicalForm(edges, vertices.size());
    }

    private String encodeTree(int node, int parent, Map<Integer, List<Integer>> adj) {
        List<String> childCodes = new ArrayList<>();
        for (int child : adj.get(node)) {
            if (child != parent) childCodes.add(encodeTree(child, node, adj));
        }
        Collections.sort(childCodes);
        return "(" + String.join("", childCodes) + ")";
    }

    private List<Integer> findTreeCenters(Map<Integer, List<Integer>> adj, int n) {
        if (n == 1) return List.of(0);
        int[] degree = new int[n];
        Queue<Integer> leaves = new LinkedList<>();
        for (int i = 0; i < n; i++) {
            degree[i] = adj.get(i).size();
            if (degree[i] <= 1) leaves.offer(i);
        }
        int remaining = n;
        while (remaining > 2) {
            int leafCount = leaves.size();
            remaining -= leafCount;
            for (int i = 0; i < leafCount; i++) {
                int leaf = leaves.poll();
                for (int neighbor : adj.get(leaf)) {
                    degree[neighbor]--;
                    if (degree[neighbor] == 1) leaves.offer(neighbor);
                }
            }
        }
        return new ArrayList<>(leaves);
    }

    private boolean edgeRanksMatch(Map<String, Integer> candRanks, Map<String, Integer> targetRanks) {
        if (candRanks.size() != targetRanks.size()) return false;
        var candSorted = new ArrayList<>(candRanks.values());
        var targetSorted = new ArrayList<>(targetRanks.values());
        Collections.sort(candSorted);
        Collections.sort(targetSorted);
        return candSorted.equals(targetSorted);
    }

    private Map<String, Integer> getEdgeRanksMap(List<ConstellationEdge> edges) {
        var sorted = edges.stream()
                .sorted(Comparator.comparingDouble(ConstellationEdge::distance))
                .toList();
        Map<String, Integer> ranks = new HashMap<>();
        for (int i = 0; i < sorted.size(); i++) {
            ranks.put(edgeKey(sorted.get(i).from(), sorted.get(i).to()), i);
        }
        return ranks;
    }

    private Map<String, Integer> getEdgeRanksMapForComponent(ConstellationModels.Component comp, List<Star> stars) {
        Map<String, Double> edgeWeights = new HashMap<>();
        for (var e : comp.mst()) {
            double d = MathUtils.distance3d(stars.get(e.u()).x(), stars.get(e.u()).y(), stars.get(e.u()).z(),
                    stars.get(e.v()).x(), stars.get(e.v()).y(), stars.get(e.v()).z());
            edgeWeights.put(edgeKey(e.u(), e.v()), d);
        }
        var sorted = edgeWeights.values().stream().sorted().toList();
        Map<String, Integer> ranks = new HashMap<>();
        for (var entry : edgeWeights.entrySet()) {
            ranks.put(entry.getKey(), sorted.indexOf(entry.getValue()));
        }
        return ranks;
    }

    private String edgeKey(int u, int v) {
        return u < v ? u + "-" + v : v + "-" + u;
    }

    private Map<Integer, Integer> findVertexMapping(ConstellationModels.Component cand,
                                                    List<ConstellationEdge> targetEdges,
                                                    List<Star> stars) {
        int n = cand.starIndices().size();
        if (n > 10) return null;
        Map<Integer, Set<Integer>> candAdj = buildAdjacency(cand.mst());
        Map<Integer, Set<Integer>> targetAdj = buildAdjacencyFromEdges(targetEdges, n);
        return backtrackMapping(0, new HashMap<>(), new boolean[n], candAdj, targetAdj, targetEdges, cand.starIndices());
    }

    private Map<Integer, Set<Integer>> buildAdjacency(List<ConstellationModels.GraphEdge> edges) {
        Map<Integer, Set<Integer>> adj = new HashMap<>();
        for (var e : edges) {
            adj.computeIfAbsent(e.u(), k -> new HashSet<>()).add(e.v());
            adj.computeIfAbsent(e.v(), k -> new HashSet<>()).add(e.u());
        }
        return adj;
    }

    private Map<Integer, Set<Integer>> buildAdjacencyFromEdges(List<ConstellationEdge> edges, int n) {
        Map<Integer, Set<Integer>> adj = new HashMap<>();
        for (int i = 0; i < n; i++) adj.put(i, new HashSet<>());
        for (var e : edges) {
            adj.get(e.from()).add(e.to());
            adj.get(e.to()).add(e.from());
        }
        return adj;
    }

    private Map<Integer, Integer> backtrackMapping(int targetVertex,
                                                   Map<Integer, Integer> mapping,
                                                   boolean[] used,
                                                   Map<Integer, Set<Integer>> candAdj,
                                                   Map<Integer, Set<Integer>> targetAdj,
                                                   List<ConstellationEdge> targetEdges,
                                                   List<Integer> candVertices) {
        int n = targetAdj.size();
        if (targetVertex == n) {
            for (var te : targetEdges) {
                Integer cu = mapping.get(te.from()), cv = mapping.get(te.to());
                if (cu == null || cv == null || !candAdj.getOrDefault(cu, Set.of()).contains(cv)) return null;
            }
            return new HashMap<>(mapping);
        }
        for (int ci = 0; ci < candVertices.size(); ci++) {
            if (used[ci]) continue;
            int candVertex = candVertices.get(ci);
            if (candAdj.getOrDefault(candVertex, Set.of()).size() != targetAdj.getOrDefault(targetVertex, Set.of()).size()) continue;
            mapping.put(targetVertex, candVertex);
            used[ci] = true;
            var result = backtrackMapping(targetVertex + 1, mapping, used, candAdj, targetAdj, targetEdges, candVertices);
            if (result != null) return result;
            used[ci] = false;
            mapping.remove(targetVertex);
        }
        return null;
    }

    private int getMaxVertexIndex(List<ConstellationEdge> edges) {
        return edges.stream().mapToInt(e -> Math.max(e.from(), e.to())).max().orElse(0);
    }
}