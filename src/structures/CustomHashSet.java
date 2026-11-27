
package structures;

import java.util.ArrayList;

public class CustomHashSet<T> {

    private CustomHashMap<T, Boolean> map;

    public CustomHashSet() {
        map = new CustomHashMap<>();
    }

    // Add an element
    public void add(T value) {
        map.put(value, true);
    }

    // Check if element exists
    public boolean contains(T value) {
        return map.containsKey(value);
    }

    // Return number of unique elements
    public int size() {
        return map.size();
    }
    
    public ArrayList<T> getElements() {
        return map.getKeys();
    }

}
