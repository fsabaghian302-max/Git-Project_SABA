package model.datastructures;

public class
AVLTree<T> {
    private static class Node<T> {
        String key;
        T val;
        int height;
        Node<T> left;
        Node<T> right;

        Node(String key, T val) {
            this.key = key;
            this.val = val;
            this.height = 1;
            this.left = null;
            this.right = null;
        }
    }

    private Node<T> root;
    private int count;

    public AVLTree() {
        this.root = null;
        this.count = 0;
    }

    private int height(Node<T> node) {
        if (node == null) {
            return 0;
        }
        return node.height;
    }

    private int maxInt(int a, int b) {
        if (a > b) {
            return a;
        } else {
            return b;
        }
    }

    private int balanceFactor(Node<T> node) {
        if (node == null) {
            return 0;
        }
        return height(node.left) - height(node.right);
    }

    private Node<T> rotateRight(Node<T> y) {
        Node<T> x = y.left;
        Node<T> t2 = x.right;
        x.right = y;
        y.left = t2;
        y.height = maxInt(height(y.left), height(y.right)) + 1;
        x.height = maxInt(height(x.left), height(x.right)) + 1;
        return x;
    }

    private Node<T> rotateLeft(Node<T> x) {
        Node<T> y = x.right;
        Node<T> t2 = y.left;
        y.left = x;
        x.right = t2;
        x.height = maxInt(height(x.left), height(x.right)) + 1;
        y.height = maxInt(height(y.left), height(y.right)) + 1;
        return y;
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
            return node;
        }

        node.height = 1 + maxInt(height(node.left), height(node.right));
        int bf = balanceFactor(node);

        if (bf > 1 && key.compareTo(node.left.key) < 0) {
            return rotateRight(node);
        }
        if (bf < -1 && key.compareTo(node.right.key) > 0) {
            return rotateLeft(node);
        }
        if (bf > 1 && key.compareTo(node.left.key) > 0) {
            node.left = rotateLeft(node.left);
            return rotateRight(node);
        }
        if (bf < -1 && key.compareTo(node.right.key) < 0) {
            node.right = rotateRight(node.right);
            return rotateLeft(node);
        }
        return node;
    }

    public void delete(String key) {
        if (contains(key)) {
            root = deleteRec(root, key);
            count--;
        }
    }

    private Node<T> deleteRec(Node<T> node, String key) {
        if (node == null) {
            return null;
        }
        int cmp = key.compareTo(node.key);
        if (cmp < 0) {
            node.left = deleteRec(node.left, key);
        } else if (cmp > 0) {
            node.right = deleteRec(node.right, key);
        } else {
            if (node.left == null || node.right == null) {
                Node<T> temp;
                if (node.left != null) {
                    temp = node.left;
                } else {
                    temp = node.right;
                }
                if (temp == null) {
                    node = null;
                } else {
                    node = temp;
                }
            } else {
                Node<T> minNode = findMin(node.right);
                node.key = minNode.key;
                node.val = minNode.val;
                node.right = deleteRec(node.right, minNode.key);
            }
        }

        if (node == null) {
            return null;
        }

        node.height = 1 + maxInt(height(node.left), height(node.right));
        int bf = balanceFactor(node);

        if (bf > 1 && balanceFactor(node.left) >= 0) {
            return rotateRight(node);
        }
        if (bf > 1 && balanceFactor(node.left) < 0) {
            node.left = rotateLeft(node.left);
            return rotateRight(node);
        }
        if (bf < -1 && balanceFactor(node.right) <= 0) {
            return rotateLeft(node);
        }
        if (bf < -1 && balanceFactor(node.right) > 0) {
            node.right = rotateRight(node.right);
            return rotateLeft(node);
        }
        return node;
    }

    private Node<T> findMin(Node<T> node) {
        Node<T> cur = node;
        while (cur.left != null) {
            cur = cur.left;
        }
        return cur;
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

    public void clear() {
        root = null;
        count = 0;
    }
}
