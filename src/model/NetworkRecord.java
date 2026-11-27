package model;

public class NetworkRecord {

    private String timestamp;
    private String sourceIP;
    private String destinationIP;
    private int sourcePort;
    private int destinationPort;
    private String protocol;
    private long bytes;
    private String action;
    private double latency;

    public NetworkRecord(String timestamp, String sourceIP,
            String destinationIP, int sourcePort,
            int destinationPort, String protocol,
            long bytes, String action, double latency) {

        this.timestamp = timestamp;
        this.sourceIP = sourceIP;
        this.destinationIP = destinationIP;
        this.sourcePort = sourcePort;
        this.destinationPort = destinationPort;
        this.protocol = protocol;
        this.bytes = bytes;
        this.action = action;
        this.latency = latency;
    }

    public String getTimestamp() {
        return timestamp;
    }

    public String getSourceIP() {
        return sourceIP;
    }

    public String getDestinationIP() {
        return destinationIP;
    }

    public int getSourcePort() {
        return sourcePort;
    }

    public int getDestinationPort() {
        return destinationPort;
    }

    public String getProtocol() {
        return protocol;
    }

    public long getBytes() {
        return bytes;
    }

    public String getAction() {
        return action;
    }

    public double getLatency() {
        return latency;
    }
}