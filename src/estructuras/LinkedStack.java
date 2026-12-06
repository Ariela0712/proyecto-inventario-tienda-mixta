package estructuras;

public class LinkedStack<E> implements IStack<E> {
    private Node<E> top;
    private int size;

    public LinkedStack() {
        this.top = null;
        this.size = 0;
    }

    @Override
    public void push(E item) {
        top = new Node<E>(item, top);
        size++;
    }

    @Override
    public E top() {
        if (isEmpty()) {
            return null;
        }
        return top.info;
    }

    @Override
    public E pop() {
        if (isEmpty()) {
            return null;
        }
        E aux = top.info;
        top = top.next;
        size--;
        return aux;
    }

    @Override
    public boolean isEmpty() {
        return top == null;
    }

    public int size() {
        return size;
    }
}
