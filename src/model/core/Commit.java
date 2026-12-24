package model.core;

import model.datastructures.AVLTree;

public class Commit {
    private String hash;
    private String parentHash;
    private String author;
    private long timestamp;
    private String message;
    private AVLTree<TrackedFile> files;

    public Commit(String hash, String parentHash, String author, long timestamp, String message, AVLTree<TrackedFile> files) {
        this.hash = hash;
        this.parentHash = parentHash;
        this.author = author;
        this.timestamp = timestamp;
        this.message = message;
        this.files = files;
    }

    public String getHash() {
        return hash;
    }

    public void setHash(String hash) {
        this.hash = hash;
    }

    public String getParentHash() {
        return parentHash;
    }

    public void setParentHash(String parentHash) {
        this.parentHash = parentHash;
    }

    public String getAuthor() {
        return author;
    }

    public void setAuthor(String author) {
        this.author = author;
    }

    public long getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public AVLTree<TrackedFile> getFiles() {
        return files;
    }

    public void setFiles(AVLTree<TrackedFile> files) {
        this.files = files;
    }
}
