package com.smallworlds.util;

public class Queue {
    Node head;
    Node tail;

public Queue() {
        head = null;
        tail = null;
    }

    public void enqueue(String name, String value) {
        Node node = new Node(name, value);
        if (head == null) {
            head = node;
        } else {
            tail.setNext(node);
        }
        tail = node;
    }

    public Node dequeue() {
        Node node = head;
        head = head.getNext();
        if (head == null) {
            tail = null;
        }
        return node;
    }

    public boolean isEmpty() {
        return head == null;
    }

    public void printQueue() {
        Node node = head;
        while (node != null) {
            System.out.println(node.getName() + " " + node.getValue());
            node = node.getNext();
        }
    }


}
