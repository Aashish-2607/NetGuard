
package app;

import structures.CustomHashMap;

public class HashMapTest {

    public static void main(String[] args) {

        CustomHashMap<String, Integer> map =
            new CustomHashMap<>();

        map.put("192.168.1.10", 15);
        map.put("192.168.1.15", 8);
        map.put("192.168.1.20", 12);

        System.out.println("Connections: "
                + map.get("192.168.1.10"));

        System.out.println("Contains IP: "
                + map.containsKey("192.168.1.15"));

        System.out.println("Total entries: "
                + map.size());

        map.put("192.168.1.10", 20);

        System.out.println("Updated connections: "
                + map.get("192.168.1.10"));

        map.remove("192.168.1.15");

        System.out.println("Entries after removal: "
                + map.size());
    }
}
