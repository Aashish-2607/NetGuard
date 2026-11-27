
package model;

import structures.CustomHashSet;

public class IPStatistics {

    private int totalConnections;
    private long totalBytes;
    private int allowedConnections;
    private int deniedConnections;
    private double totalLatency;

    private CustomHashSet<String> destinations;
    private CustomHashSet<Integer> ports;

    public IPStatistics() {

        totalConnections = 0;
        totalBytes = 0;
        allowedConnections = 0;
        deniedConnections = 0;
        totalLatency = 0;

        destinations = new CustomHashSet<>();
        ports = new CustomHashSet<>();
    }

    public void addRecord(NetworkRecord record) {

        totalConnections++;
        totalBytes += record.getBytes();
        totalLatency += record.getLatency();

        destinations.add(record.getDestinationIP());
        ports.add(record.getDestinationPort());

        if (record.getAction().equalsIgnoreCase("ALLOW")) {
            allowedConnections++;
        } else if (record.getAction().equalsIgnoreCase("DENY")) {
            deniedConnections++;
        }
    }

    public int getTotalConnections() {
        return totalConnections;
    }

    public long getTotalBytes() {
        return totalBytes;
    }

    public int getAllowedConnections() {
        return allowedConnections;
    }

    public int getDeniedConnections() {
        return deniedConnections;
    }

    public int getUniqueDestinations() {
        return destinations.size();
    }

    public int getUniquePorts() {
        return ports.size();
    }

    public double getAverageLatency() {
        if (totalConnections == 0) return 0;
        return totalLatency / totalConnections;
    }
}