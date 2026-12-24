package model.datastructures;

public class BST<T> {
    private static class Node<T> {
        String key;
        T val;
        Node<T> left;
        Node<T> right;

        Node(String key, T val) {
            this.key = key;
            this.val = val;
            this.left = null;
            this.right = null;
        }
    }

    private Node<T> root;
    private int count;

    public BST() {
        this.root = null;
        this.count = 0;
    }

    public void insert(String key, T val) {
        root = insertRec(root, key, val);
    }

    private Node<T> insertRec(Node<T> node, String key, T val) {
        if (node == null) {
            count++;
            return new Node<T>(key, val);
        }
        int cmp = key.compareTo(node.key);
        if (cmp < 0) {
            node.left = insertRec(node.left, key, val);
        } else if (cmp > 0) {
            node.right = insertRec(node.right, key, val);
        } else {
            node.val = val;
        }
        return node;
    }

    public T search(String key) {
        Node<T> cur = root;
        while (cur != null) {
            int cmp = key.compareTo(cur.key);
            if (cmp < 0) {
                cur = cur.left;
            } else if (cmp > 0) {
                cur = cur.right;
            } else {
                return cur.val;
            }
        }
        return null;
    }

    public boolean contains(String key) {
        if (search(key) != null) {
            return true;
        } else {
            return false;
        }
    }

    public MyArrayList<T> inOrder() {
        MyArrayList<T> list = new MyArrayList<T>();
        inOrderRec(root, list);
        return list;
    }

    private void inOrderRec(Node<T> node, MyArrayList<T> list) {
        if (node == null) {
            return;
        }
        inOrderRec(node.left, list);
        list.add(node.val);
        inOrderRec(node.right, list);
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
}
