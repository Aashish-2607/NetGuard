
package model;

public class ThreatAlert implements Comparable<ThreatAlert> {

    private String ipAddress;
    private int threatScore;
    private String severity;
    private String reason;

    public ThreatAlert(String ipAddress, int threatScore,
                       String severity, String reason) {
        this.ipAddress = ipAddress;
        this.threatScore = threatScore;
        this.severity = severity;
        this.reason = reason;
    }

    public String getIpAddress() {
        return ipAddress;
    }

    public int getThreatScore() {
        return threatScore;
    }

    public String getSeverity() {
        return severity;
    }

    public String getReason() {
        return reason;
    }

    @Override
    public int compareTo(ThreatAlert other) {
        return Integer.compare(this.threatScore, other.threatScore);
    }
}
