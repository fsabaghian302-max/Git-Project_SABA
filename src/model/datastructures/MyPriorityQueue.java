package model.datastructures;

public class MyPriorityQueue<T extends Comparable<T>> {
    private Object[] heap;
    private int count;

    public MyPriorityQueue() {
        this.heap = new Object[16];
        this.count = 0;
    }

    public void insert(T item) {
        if (count == heap.length) {
            grow();
        }
        heap[count] = item;
        siftUp(count);
        count++;
    }

    @SuppressWarnings("unchecked")
    public T extractMax() {
        if (count == 0) {
            return null;
        }
        T max = (T) heap[0];
        count--;
        heap[0] = heap[count];
        heap[count] = null;
        if (count > 0) {
            siftDown(0);
        }
        return max;
    }

    @SuppressWarnings("unchecked")
    public T peek() {
        if (count == 0) {
            return null;
        }
        return (T) heap[0];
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

    private void grow() {
        Object[] temp = new Object[heap.length * 2];
        for (int i = 0; i < count; i++) {
            temp[i] = heap[i];
        }
        heap = temp;
    }

    @SuppressWarnings("unchecked")
    private void siftUp(int idx) {
        while (idx > 0) {
            int parent = (idx - 1) / 2;
            T curVal = (T) heap[idx];
            T parentVal = (T) heap[parent];
            if (curVal.compareTo(parentVal) > 0) {
                Object temp = heap[idx];
                heap[idx] = heap[parent];
                heap[parent] = temp;
                idx = parent;
            } else {
                break;
            }
        }
    }

    @SuppressWarnings("unchecked")
    private void siftDown(int idx) {
        while (true) {
            int left = 2 * idx + 1;
            int right = 2 * idx + 2;
            int largest = idx;

            if (left < count) {
                T leftVal = (T) heap[left];
                T largestVal = (T) heap[largest];
                if (leftVal.compareTo(largestVal) > 0) {
                    largest = left;
                }
            }

            if (right < count) {
                T rightVal = (T) heap[right];
                T largestVal = (T) heap[largest];
                if (rightVal.compareTo(largestVal) > 0) {
                    largest = right;
                }
            }

            if (largest != idx) {
                Object temp = heap[idx];
                heap[idx] = heap[largest];
                heap[largest] = temp;
                idx = largest;
            } else {
                break;
            }
        }
    }
}
