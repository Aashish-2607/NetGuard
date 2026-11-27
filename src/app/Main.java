
package app;

import model.NetworkRecord;
import model.IPStatistics;
import model.ThreatAlert;

import services.CSVLoader;
import services.TrafficAnalyzer;
import services.ThreatDetector;

import structures.CustomQueue;
import structures.CustomHashMap;

import java.util.ArrayList;
import services.ThreatRanker;

import services.GraphAnalyzer;
import structures.CustomGraph;

public class Main {

    public static void main(String[] args) {

        CSVLoader loader = new CSVLoader();

        CustomQueue<NetworkRecord> records =
                loader.load("data/network_logs.csv");

        TrafficAnalyzer analyzer = new TrafficAnalyzer();

        CustomHashMap<String, IPStatistics> results =
                analyzer.analyze(records);

        ThreatDetector detector = new ThreatDetector();

        ArrayList<ThreatAlert> alerts =
                detector.detect(results);

        analyzer.displayResults(results);

        ThreatRanker ranker = new ThreatRanker();
        ranker.rankThreats(alerts);

        // Network Explorer
        CSVLoader graphLoader = new CSVLoader();

        CustomQueue<NetworkRecord> graphRecords =
                graphLoader.load("data/network_logs.csv");

        GraphAnalyzer graphAnalyzer = new GraphAnalyzer();

        CustomGraph network =
                graphAnalyzer.buildGraph(graphRecords);

        graphAnalyzer.exploreNetwork(network, "192.168.1.10");


        // Dijkstra's Shortest Path Finder
        CSVLoader pathLoader = new CSVLoader();

        CustomQueue<NetworkRecord> pathRecords =
                pathLoader.load("data/network_logs.csv");

        GraphAnalyzer pathAnalyzer = new GraphAnalyzer();

        pathAnalyzer.buildWeightedGraph(pathRecords);

        pathAnalyzer.findShortestPath(
                "192.168.1.10",
                "192.168.1.30"
        );
    }
}
