package edu.curtin.oose2024s1.assignment2.context;

public class Notification<T> {
    private T message;

    public Notification(T message) {
        this.message = message;
    }

    public T getMessage() {
        return message;
    }
}
