
package services;

import model.IPStatistics;
import model.ThreatAlert;
import structures.CustomHashMap;

import java.util.ArrayList;

public class ThreatDetector {

    public ArrayList<ThreatAlert> detect(
            CustomHashMap<String, IPStatistics> ipData) {

        ArrayList<ThreatAlert> alerts = new ArrayList<>();

        ArrayList<String> ips = ipData.getKeys();

        for (String ip : ips) {

            IPStatistics stats = ipData.get(ip);

            int score = 0;
            String reason = "";

            // Multiple destination ports
            if (stats.getUniquePorts() >= 2) {
                score += 40;
                reason += "Multiple destination ports; ";
            }

            // Repeated denied connections
            if (stats.getDeniedConnections() >= 2) {
                score += 30;
                reason += "Repeated DENY attempts; ";
            }

            // Excessive connection activity
            if (stats.getTotalConnections() >= 5) {
                score += 30;
                reason += "High connection activity; ";
            }

            if (score == 0) {
                continue;
            }

            String severity;

            if (score >= 60) {
                severity = "HIGH";
            } else if (score >= 30) {
                severity = "MEDIUM";
            } else {
                severity = "LOW";
            }

            alerts.add(
                new ThreatAlert(ip, score, severity, reason)
            );
        }

        return alerts;
    }

    public void displayAlerts(ArrayList<ThreatAlert> alerts) {

        System.out.println("\n===== THREAT DETECTION =====");

        if (alerts.isEmpty()) {
            System.out.println("No suspicious activity detected.");
            return;
        }

        for (ThreatAlert alert : alerts) {

            System.out.println("\nIP: " + alert.getIpAddress());
            System.out.println("Threat Score: "
                    + alert.getThreatScore());
            System.out.println("Severity: "
                    + alert.getSeverity());
            System.out.println("Reason: "
                    + alert.getReason());
        }
    }
}
