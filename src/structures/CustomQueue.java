package structures;

public class CustomQueue<T> {

    private Object[] arr;
    private int front;
    private int size;

    public CustomQueue() {
        arr = new Object[10];
        front = 0;
        size = 0;
    }

    // Insert element at rear
    public void enqueue(T value) {

        if (size == arr.length) {
            resize();
        }

        int rear = (front + size) % arr.length;

        arr[rear] = value;
        size++;
    }

    // Remove element from front
    @SuppressWarnings("unchecked")
    public T dequeue() {

        if (isEmpty()) {
            throw new IllegalStateException("Queue is empty");
        }

        T value = (T) arr[front];

        arr[front] = null;
        front = (front + 1) % arr.length;
        size--;

        return value;
    }

    // View front element
    @SuppressWarnings("unchecked")
    public T peek() {

        if (isEmpty()) {
            throw new IllegalStateException("Queue is empty");
        }

        return (T) arr[front];
    }

    public boolean isEmpty() {
        return size == 0;
    }

    public int size() {
        return size;
    }

    // Increase capacity when full
    private void resize() {

        Object[] newArr = new Object[arr.length * 2];

        for (int i = 0; i < size; i++) {
            newArr[i] = arr[(front + i) % arr.length];
        }

        arr = newArr;
        front = 0;
    }
}