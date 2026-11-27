
package structures;

public class CustomStack<T> {

    private Object[] arr;
    private int top;

    public CustomStack() {
        arr = new Object[10];
        top = -1;
    }

    // Insert element
    public void push(T value) {

        if (top == arr.length - 1) {
            resize();
        }

        arr[++top] = value;
    }

    // Remove top element
    @SuppressWarnings("unchecked")
    public T pop() {

        if (isEmpty()) {
            throw new IllegalStateException("Stack is empty");
        }

        T value = (T) arr[top];

        arr[top] = null;
        top--;

        return value;
    }

    // View top element
    @SuppressWarnings("unchecked")
    public T peek() {

        if (isEmpty()) {
            throw new IllegalStateException("Stack is empty");
        }

        return (T) arr[top];
    }

    public boolean isEmpty() {
        return top == -1;
    }

    public int size() {
        return top + 1;
    }

    private void resize() {

        Object[] newArr = new Object[arr.length * 2];

        for (int i = 0; i <= top; i++) {
            newArr[i] = arr[i];
        }

        arr = newArr;
    }
}
