package model.core;

public class Conflict {
    private String path;
    private String oursHash;
    private String oursSourceCommitId;
    private String theirsHash;
    private String theirsSourceCommitId;

    public Conflict(String path, String oursHash, String oursSourceCommitId, String theirsHash, String theirsSourceCommitId) {
        this.path = path;
        this.oursHash = oursHash;
        this.oursSourceCommitId = oursSourceCommitId;
        this.theirsHash = theirsHash;
        this.theirsSourceCommitId = theirsSourceCommitId;
    }

    public String getPath() {
        return path;
    }

    public void setPath(String path) {
        this.path = path;
    }

    public String getOursHash() {
        return oursHash;
    }

    public void setOursHash(String oursHash) {
        this.oursHash = oursHash;
    }

    public String getOursSourceCommitId() {
        return oursSourceCommitId;
    }

    public void setOursSourceCommitId(String oursSourceCommitId) {
        this.oursSourceCommitId = oursSourceCommitId;
    }

    public String getTheirsHash() {
        return theirsHash;
    }

    public void setTheirsHash(String theirsHash) {
        this.theirsHash = theirsHash;
    }

    public String getTheirsSourceCommitId() {
        return theirsSourceCommitId;
    }

    public void setTheirsSourceCommitId(String theirsSourceCommitId) {
        this.theirsSourceCommitId = theirsSourceCommitId;
    }
}
