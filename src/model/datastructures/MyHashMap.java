package model.datastructures;

public class MyHashMap<K, V> {
    private static class Entry<K, V> {
        K key;
        V val;
        Entry<K, V> next;

        Entry(K key, V val) {
            this.key = key;
            this.val = val;
            this.next = null;
        }
    }

    private Entry<K, V>[] table;
    private int count;

    @SuppressWarnings("unchecked")
    public MyHashMap() {
        this.table = (Entry<K, V>[]) new Entry[16];
        this.count = 0;
    }

    private int hash(K key, int len) {
        if (key == null) {
            return 0;
        }
        String s = key.toString();
        int h = 0;
        for (int i = 0; i < s.length(); i++) {
            h = (h * 31 + s.charAt(i)) % len;
        }
        if (h < 0) {
            h = -h;
        }
        return h;
    }

    public void put(K key, V val) {
        if ((count + 1) * 4 >= table.length * 3) {
            resize();
        }
        int idx = hash(key, table.length);
        Entry<K, V> cur = table[idx];
        while (cur != null) {
            if (keysEqual(cur.key, key)) {
                cur.val = val;
                return;
            }
            cur = cur.next;
        }
        Entry<K, V> node = new Entry<K, V>(key, val);
        node.next = table[idx];
        table[idx] = node;
        count++;
    }

    public V get(K key) {
        int idx = hash(key, table.length);
        Entry<K, V> cur = table[idx];
        while (cur != null) {
            if (keysEqual(cur.key, key)) {
                return cur.val;
            }
            cur = cur.next;
        }
        return null;
    }

    public boolean containsKey(K key) {
        int idx = hash(key, table.length);
        Entry<K, V> cur = table[idx];
        while (cur != null) {
            if (keysEqual(cur.key, key)) {
                return true;
            }
            cur = cur.next;
        }
        return false;
    }

    public V remove(K key) {
        int idx = hash(key, table.length);
        Entry<K, V> cur = table[idx];
        Entry<K, V> prev = null;
        while (cur != null) {
            if (keysEqual(cur.key, key)) {
                if (prev == null) {
                    table[idx] = cur.next;
                } else {
                    prev.next = cur.next;
                }
                count--;
                return cur.val;
            }
            prev = cur;
            cur = cur.next;
        }
        return null;
    }

    public MyArrayList<K> keys() {
        MyArrayList<K> list = new MyArrayList<K>();
        for (int i = 0; i < table.length; i++) {
            Entry<K, V> cur = table[i];
            while (cur != null) {
                list.add(cur.key);
                cur = cur.next;
            }
        }
        return list;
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

    @SuppressWarnings("unchecked")
    public void clear() {
        this.table = (Entry<K, V>[]) new Entry[16];
        this.count = 0;
    }

    @SuppressWarnings("unchecked")
    private void resize() {
        Entry<K, V>[] old = table;
        int newLen = old.length * 2;
        table = (Entry<K, V>[]) new Entry[newLen];
        count = 0;
        for (int i = 0; i < old.length; i++) {
            Entry<K, V> cur = old[i];
            while (cur != null) {
                put(cur.key, cur.val);
                cur = cur.next;
            }
        }
    }

    private boolean keysEqual(K a, K b) {
        if (a == null && b == null) {
            return true;
        }
        if (a == null || b == null) {
            return false;
        }
        return a.equals(b);
    }
}
