
package services;

import model.NetworkRecord;
import structures.CustomGraph;
import structures.CustomQueue;
import structures.CustomHashMap;
import structures.CustomHashSet;
import structures.CustomHeap;
import structures.CustomStack;

public class GraphAnalyzer {

    // Weighted directed graph
    private CustomHashMap<String, CustomHashMap<String, Double>>
            weightedGraph = new CustomHashMap<>();

    // Build unweighted graph for BFS and DFS
    public CustomGraph buildGraph(CustomQueue<NetworkRecord> records) {

        CustomGraph graph = new CustomGraph();

        while (!records.isEmpty()) {

            NetworkRecord record = records.dequeue();

            String source = record.getSourceIP();
            String destination = record.getDestinationIP();

            graph.addEdge(source, destination);
        }

        return graph;
    }

    // Explore network using BFS and DFS
    public void exploreNetwork(CustomGraph graph, String startIP) {

        System.out.println("\n===== NETWORK EXPLORER =====");

        System.out.println("\nBFS Traversal:");
        graph.BFS(startIP);

        System.out.println("\nDFS Traversal:");
        graph.DFS(startIP);
    }

    // Build weighted graph using latency
    public void buildWeightedGraph(CustomQueue<NetworkRecord> records) {

        // Reset the graph whenever a new dataset is loaded.
        weightedGraph = new CustomHashMap<>();

        while (!records.isEmpty()) {

            NetworkRecord record = records.dequeue();

            String source = record.getSourceIP();
            String destination = record.getDestinationIP();

            double latency = record.getLatency();

            // Treat every observed connection as a bidirectional link.
            // This allows Dijkstra to discover indirect routes regardless
            // of which endpoint appeared as source in the CSV record.
            addWeightedEdge(source, destination, latency);
            addWeightedEdge(destination, source, latency);
        }
    }

    // Add an edge and retain the lowest observed latency for that direction.
    private void addWeightedEdge(
            String source,
            String destination,
            double latency) {

        if (!weightedGraph.containsKey(source)) {
            weightedGraph.put(
                source,
                new CustomHashMap<String, Double>()
            );
        }

        CustomHashMap<String, Double> neighbours =
                weightedGraph.get(source);

        if (!neighbours.containsKey(destination) ||
            latency < neighbours.get(destination)) {

            neighbours.put(destination, latency);
        }
    }

    // Node used by Min Heap
    private static class PathNode
            implements Comparable<PathNode> {

        String ip;
        double distance;

        PathNode(String ip, double distance) {
            this.ip = ip;
            this.distance = distance;
        }

        @Override
        public int compareTo(PathNode other) {
            return Double.compare(this.distance, other.distance);
        }
    }

    // Dijkstra's shortest path algorithm
    public void findShortestPath(String startIP, String endIP) {

        System.out.println("\n===== SHORTEST PATH FINDER =====");

        if (!weightedGraph.containsKey(startIP) ||
            !weightedGraph.containsKey(endIP)) {

            System.out.println("Source or destination IP not found.");
            return;
        }

        CustomHashMap<String, Double> distances =
                new CustomHashMap<>();

        CustomHashMap<String, String> previous =
                new CustomHashMap<>();

        CustomHashSet<String> visited =
                new CustomHashSet<>();

        CustomHeap<PathNode> minHeap =
                new CustomHeap<>(true);

        distances.put(startIP, 0.0);

        minHeap.insert(new PathNode(startIP, 0.0));

        while (!minHeap.isEmpty()) {

            PathNode current = minHeap.remove();

            if (visited.contains(current.ip)) {
                continue;
            }

            visited.add(current.ip);

            if (current.ip.equals(endIP)) {
                break;
            }

            CustomHashMap<String, Double> neighbours =
                    weightedGraph.get(current.ip);

            for (String neighbour : neighbours.getKeys()) {

                if (visited.contains(neighbour)) {
                    continue;
                }

                double newDistance =
                        distances.get(current.ip) +
                        neighbours.get(neighbour);

                if (!distances.containsKey(neighbour) ||
                    newDistance < distances.get(neighbour)) {

                    distances.put(neighbour, newDistance);

                    previous.put(neighbour, current.ip);

                    minHeap.insert(
                        new PathNode(neighbour, newDistance)
                    );
                }
            }
        }

        if (!distances.containsKey(endIP)) {

            System.out.println("No path exists between these IPs.");
            return;
        }

        // Reconstruct shortest path using CustomStack
        CustomStack<String> path = new CustomStack<>();

        String current = endIP;

        while (current != null) {

            path.push(current);

            if (current.equals(startIP)) {
                break;
            }

            current = previous.get(current);
        }

        System.out.println("Source IP: " + startIP);
        System.out.println("Destination IP: " + endIP);

        System.out.print("Shortest Path: ");

        while (!path.isEmpty()) {

            System.out.print(path.pop());

            if (!path.isEmpty()) {
                System.out.print(" -> ");
            }
        }

        System.out.println(
            "\nTotal Latency: " + distances.get(endIP) + " ms"
        );
    }
}
