
package services;

import model.NetworkRecord;
import model.IPStatistics;
import structures.CustomQueue;
import structures.CustomHashMap;
import java.util.ArrayList;

public class TrafficAnalyzer {

    public CustomHashMap<String, IPStatistics> analyze(
            CustomQueue<NetworkRecord> records) {

        CustomHashMap<String, IPStatistics> ipData =
                new CustomHashMap<>();

        while (!records.isEmpty()) {

            NetworkRecord record = records.dequeue();

            String sourceIP = record.getSourceIP();

            IPStatistics stats = ipData.get(sourceIP);

            if (stats == null) {
                stats = new IPStatistics();
                ipData.put(sourceIP, stats);
            }

            stats.addRecord(record);
        }

        return ipData;
    }

    public void displayResults(
            CustomHashMap<String, IPStatistics> ipData) {

        ArrayList<String> ips = ipData.getKeys();

        System.out.println("\n===== IP INTELLIGENCE =====");

        for (String ip : ips) {

            IPStatistics stats = ipData.get(ip);

            System.out.println("\nIP Address: " + ip);
            System.out.println("Total Connections: "
                    + stats.getTotalConnections());
            System.out.println("Total Bytes: "
                    + stats.getTotalBytes());
            System.out.println("Unique Destinations: "
                    + stats.getUniqueDestinations());
            System.out.println("Unique Ports: "
                    + stats.getUniquePorts());
            System.out.println("Allowed: "
                    + stats.getAllowedConnections());
            System.out.println("Denied: "
                    + stats.getDeniedConnections());
            System.out.printf("Average Latency: %.2f ms%n",
                    stats.getAverageLatency());
        }
    }
}