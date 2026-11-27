
package services;

import model.NetworkRecord;
import structures.CustomQueue;
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;

public class CSVLoader {

    private int rejectedRows = 0;

    public CustomQueue<NetworkRecord> load(String filePath) {

        CustomQueue<NetworkRecord> records = new CustomQueue<>();
        rejectedRows = 0;

        try (BufferedReader br = new BufferedReader(
                new FileReader(filePath))) {

            String line;
            boolean header = true;

            while ((line = br.readLine()) != null) {

                if (header) {
                    header = false;
                    continue;
                }

                try {
                    String[] data = line.split(",", -1);

                    if (data.length != 9) {
                        rejectedRows++;
                        continue;
                    }

                    NetworkRecord record = new NetworkRecord(
                        data[0].trim(),
                        data[1].trim(),
                        data[2].trim(),
                        Integer.parseInt(data[3].trim()),
                        Integer.parseInt(data[4].trim()),
                        data[5].trim(),
                        Long.parseLong(data[6].trim()),
                        data[7].trim(),
                        Double.parseDouble(data[8].trim())
                    );

                    records.enqueue(record);

                } catch (NumberFormatException e) {
                    rejectedRows++;
                }
            }

        } catch (IOException e) {
            System.out.println("Error reading CSV: " + e.getMessage());
        }

        return records;
    }

    public int getRejectedRows() {
        return rejectedRows;
    }
}
