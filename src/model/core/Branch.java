package model.core;

public class Branch {
    private String name;
    private String headCommitId;
    private String parentBranch;
    private String forkCommitId;

    public Branch(String name, String headCommitId, String parentBranch, String forkCommitId) {
        this.name = name;
        this.headCommitId = headCommitId;
        this.parentBranch = parentBranch;
        this.forkCommitId = forkCommitId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getHeadCommitId() {
        return headCommitId;
    }

    public void setHeadCommitId(String headCommitId) {
        this.headCommitId = headCommitId;
    }

    public String getParentBranch() {
        return parentBranch;
    }

    public void setParentBranch(String parentBranch) {
        this.parentBranch = parentBranch;
    }

    public String getForkCommitId() {
        return forkCommitId;
    }

    public void setForkCommitId(String forkCommitId) {
        this.forkCommitId = forkCommitId;
    }
}
