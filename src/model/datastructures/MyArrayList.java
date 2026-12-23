package model.datastructures;

public class MyArrayList<T> {
    private Object[] arr;
    private int count;

    public MyArrayList() {
        this.arr = new Object[10];
        this.count = 0;
    }

    public MyArrayList(int cap) {
        if (cap < 1) {
            cap = 10;
        }
        this.arr = new Object[cap];
        this.count = 0;
    }

    public void add(T item) {
        if (count == arr.length) {
            grow();
        }
        arr[count] = item;
        count++;
    }

    private void grow() {
        int newCap = arr.length * 2;
        Object[] temp = new Object[newCap];
        for (int i = 0; i < count; i++) {
            temp[i] = arr[i];
        }
        arr = temp;
    }

    @SuppressWarnings("unchecked")
    public T get(int index) {
        if (index < 0 || index >= count) {
            throw new IndexOutOfBoundsException("Index: " + index);
        }
        return (T) arr[index];
    }

    public void set(int index, T item) {
        if (index < 0 || index >= count) {
            throw new IndexOutOfBoundsException("Index: " + index);
        }
        arr[index] = item;
    }

    @SuppressWarnings("unchecked")
    public T remove(int index) {
        if (index < 0 || index >= count) {
            throw new IndexOutOfBoundsException("Index: " + index);
        }
        T old = (T) arr[index];
        for (int i = index; i < count - 1; i++) {
            arr[i] = arr[i + 1];
        }
        arr[count - 1] = null;
        count--;
        return old;
    }

    public boolean removeItem(T item) {
        for (int i = 0; i < count; i++) {
            if (arr[i] == null && item == null) {
                remove(i);
                return true;
            }
            if (arr[i] != null && arr[i].equals(item)) {
                remove(i);
                return true;
            }
        }
        return false;
    }

    public boolean contains(T item) {
        for (int i = 0; i < count; i++) {
            if (arr[i] == null && item == null) {
                return true;
            }
            if (arr[i] != null && arr[i].equals(item)) {
                return true;
            }
        }
        return false;
    }

    public int size() {
        return count;
    }

    public boolean isEmpty() {
        if (count == 0) {
            return true;
        } else {
            return false;
        }
    }

    public void clear() {
        for (int i = 0; i < count; i++) {
            arr[i] = null;
        }
        count = 0;
    }
}
