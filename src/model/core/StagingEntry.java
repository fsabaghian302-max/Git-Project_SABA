package model.core;

public class StagingEntry {
    private String path;
    private String status;
    private String hash;

    public StagingEntry(String path, String status, String hash) {
        this.path = path;
        this.status = status;
        this.hash = hash;
    }

    public String getPath() {
        return path;
    }

    public void setPath(String path) {
        this.path = path;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getHash() {
        return hash;
    }

    public void setHash(String hash) {
        this.hash = hash;
    }
}
