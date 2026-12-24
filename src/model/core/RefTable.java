package model.core;

import model.datastructures.MyHashMap;

public class RefTable {
    private MyHashMap<String, String> refs;

    public RefTable() {
        this.refs = new MyHashMap<String, String>();
    }

    public MyHashMap<String, String> getRefs() {
        return refs;
    }

    public void setRefs(MyHashMap<String, String> refs) {
        this.refs = refs;
    }
}
