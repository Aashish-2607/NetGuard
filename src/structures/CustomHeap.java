
package structures;

public class CustomHeap<T extends Comparable<T>> {

    private Object[] arr;
    private int size;
    private boolean isMinHeap;

    public CustomHeap(boolean isMinHeap) {

        arr = new Object[10];
        size = 0;
        this.isMinHeap = isMinHeap;
    }

    // Check which element should come first
    private boolean comesBefore(T a, T b) {

        if (isMinHeap) {
            return a.compareTo(b) < 0;
        }

        return a.compareTo(b) > 0;
    }

    // Insert element
    public void insert(T value) {

        if (size == arr.length) {
            resize();
        }

        arr[size] = value;

        heapifyUp(size);

        size++;
    }

    // Restore heap property upwards
    @SuppressWarnings("unchecked")
    private void heapifyUp(int index) {

        while (index > 0) {

            int parent = (index - 1) / 2;

            T childValue = (T) arr[index];
            T parentValue = (T) arr[parent];

            if (comesBefore(childValue, parentValue)) {

                swap(index, parent);
                index = parent;

            } else {
                break;
            }
        }
    }

    // View root element
    @SuppressWarnings("unchecked")
    public T peek() {

        if (isEmpty()) {
            throw new IllegalStateException("Heap is empty");
        }

        return (T) arr[0];
    }

    // Remove root element
    @SuppressWarnings("unchecked")
    public T remove() {

        if (isEmpty()) {
            throw new IllegalStateException("Heap is empty");
        }

        T root = (T) arr[0];

        arr[0] = arr[size - 1];
        arr[size - 1] = null;

        size--;

        if (size > 0) {
            heapifyDown(0);
        }

        return root;
    }

    // Restore heap property downwards
    @SuppressWarnings("unchecked")
    private void heapifyDown(int index) {

        while (true) {

            int left = 2 * index + 1;
            int right = 2 * index + 2;

            int best = index;

            if (left < size &&
                comesBefore((T) arr[left], (T) arr[best])) {

                best = left;
            }

            if (right < size &&
                comesBefore((T) arr[right], (T) arr[best])) {

                best = right;
            }

            if (best == index) {
                break;
            }

            swap(index, best);
            index = best;
        }
    }

    // Swap two elements
    private void swap(int i, int j) {

        Object temp = arr[i];
        arr[i] = arr[j];
        arr[j] = temp;
    }

    // Increase capacity
    private void resize() {

        Object[] newArr = new Object[arr.length * 2];

        for (int i = 0; i < size; i++) {
            newArr[i] = arr[i];
        }

        arr = newArr;
    }

    public boolean isEmpty() {
        return size == 0;
    }

    public int size() {
        return size;
    }
}
