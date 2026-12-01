
package structures;

import java.util.ArrayList;

public class CustomGraph {

    private CustomHashMap<String, CustomHashSet<String>> adjacencyList;

    public CustomGraph() {
        adjacencyList = new CustomHashMap<>();
    }

    // Add a vertex
    public void addVertex(String vertex) {

        if (!adjacencyList.containsKey(vertex)) {
            adjacencyList.put(vertex, new CustomHashSet<>());
        }
    }

    // Add an undirected edge
    public void addEdge(String source, String destination) {

        addVertex(source);
        addVertex(destination);

        adjacencyList.get(source).add(destination);
        adjacencyList.get(destination).add(source);
    }

    // Check whether a vertex exists
    public boolean containsVertex(String vertex) {
        return adjacencyList.containsKey(vertex);
    }

    // Get neighbours of a vertex
    public CustomHashSet<String> getNeighbours(String vertex) {
        return adjacencyList.get(vertex);
    }

    // Breadth First Search
    public void BFS(String start) {

        if (!containsVertex(start)) {
            System.out.println("Vertex not found");
            return;
        }

        CustomQueue<String> queue = new CustomQueue<>();
        CustomHashSet<String> visited = new CustomHashSet<>();

        queue.enqueue(start);
        visited.add(start);

        System.out.print("BFS: ");

        boolean first = true;

        while (!queue.isEmpty()) {

            String current = queue.dequeue();

            if (!first) {
                System.out.print(" -> ");
            }

            System.out.print(current);
            first = false;

            ArrayList<String> neighbours =
                    getNeighbours(current).getElements();

            for (String neighbour : neighbours) {

                if (!visited.contains(neighbour)) {

                    visited.add(neighbour);
                    queue.enqueue(neighbour);
                }
            }
        }

        System.out.println();
    }

    // Depth First Search
    public void DFS(String start) {

        if (!containsVertex(start)) {
            System.out.println("Vertex not found");
            return;
        }

        CustomStack<String> stack = new CustomStack<>();
        CustomHashSet<String> visited = new CustomHashSet<>();

        stack.push(start);
        visited.add(start);

        System.out.print("DFS: ");

        boolean first = true;

        while (!stack.isEmpty()) {

            String current = stack.pop();

            if (!first) {
                System.out.print(" -> ");
            }

            System.out.print(current);
            first = false;

            ArrayList<String> neighbours =
                    getNeighbours(current).getElements();

            for (String neighbour : neighbours) {

                if (!visited.contains(neighbour)) {

                    visited.add(neighbour);
                    stack.push(neighbour);
                }
            }
        }

        System.out.println();
    }
}
