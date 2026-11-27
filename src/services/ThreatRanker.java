
package services;

import model.ThreatAlert;
import structures.CustomHeap;
import java.util.ArrayList;

public class ThreatRanker {

    public void rankThreats(ArrayList<ThreatAlert> alerts) {

        // false = Max Heap
        CustomHeap<ThreatAlert> heap = new CustomHeap<>(false);

        for (ThreatAlert alert : alerts) {
            heap.insert(alert);
        }

        System.out.println("\n===== THREAT RANKING =====");

        int rank = 1;

        while (!heap.isEmpty()) {

            ThreatAlert alert = heap.remove();

            System.out.println("\nRank: " + rank++);
            System.out.println("IP: " + alert.getIpAddress());
            System.out.println("Score: " + alert.getThreatScore());
            System.out.println("Severity: " + alert.getSeverity());
            System.out.println("Reason: " + alert.getReason());
        }
    }
}
