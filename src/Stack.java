/**
 * Custom Stack implementation for the LL(1) parser.
 * Does NOT use java.util.Stack as per assignment requirements.
 */
public class Stack {

    private String[] data;
    private int top;
    private int capacity;

    public Stack(int capacity) {
        this.capacity = capacity;
        this.data = new String[capacity];
        this.top = -1;
    }

    public Stack() {
        this(1000); // default capacity
    }

    /**
     * Push a symbol onto the stack.
     */
    public void push(String symbol) {
        if (top >= capacity - 1) {
            // Resize if needed
            int newCapacity = capacity * 2;
            String[] newData = new String[newCapacity];
            System.arraycopy(data, 0, newData, 0, capacity);
            data = newData;
            capacity = newCapacity;
        }
        data[++top] = symbol;
    }

    /**
     * Pop and return the top symbol.
     */
    public String pop() {
        if (isEmpty()) {
            return null;
        }
        String symbol = data[top];
        data[top] = null;
        top--;
        return symbol;
    }

    /**
     * Peek at the top symbol without removing it.
     */
    public String peek() {
        if (isEmpty()) {
            return null;
        }
        return data[top];
    }

    /**
     * Check if stack is empty.
     */
    public boolean isEmpty() {
        return top == -1;
    }

    /**
     * Get current size of the stack.
     */
    public int size() {
        return top + 1;
    }

    /**
     * Return a string representation of the stack contents (bottom to top).
     */
    @Override
    public String toString() {
        if (isEmpty()) return "";

        StringBuilder sb = new StringBuilder();
        for (int i = 0; i <= top; i++) {
            if (i > 0) sb.append(" ");
            sb.append(data[i]);
        }
        return sb.toString();
    }
}
