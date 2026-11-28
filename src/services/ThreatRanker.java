
package services;

import model.ThreatAlert;
import structures.CustomHeap;
import java.util.ArrayList;

public class ThreatRanker {

    // Returns alerts in descending order of threat score
    public ArrayList<ThreatAlert> getRankedThreats(
            ArrayList<ThreatAlert> alerts) {

        ArrayList<ThreatAlert> rankedAlerts = new ArrayList<>();

        // false = Max Heap
        CustomHeap<ThreatAlert> heap = new CustomHeap<>(false);

        for (ThreatAlert alert : alerts) {
            heap.insert(alert);
        }

        while (!heap.isEmpty()) {
            rankedAlerts.add(heap.remove());
        }

        return rankedAlerts;
    }

    // Existing console method retained
    public void rankThreats(ArrayList<ThreatAlert> alerts) {

        ArrayList<ThreatAlert> ranked = getRankedThreats(alerts);

        System.out.println("\n===== THREAT RANKING =====");

        int rank = 1;

        for (ThreatAlert alert : ranked) {
            System.out.println("\nRank: " + rank++);
            System.out.println("IP: " + alert.getIpAddress());
            System.out.println("Score: " + alert.getThreatScore());
            System.out.println("Severity: " + alert.getSeverity());
            System.out.println("Reason: " + alert.getReason());
        }
    }
}
