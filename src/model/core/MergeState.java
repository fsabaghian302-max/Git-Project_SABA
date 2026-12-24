package model.core;

import model.datastructures.MyArrayList;

public class MergeState {
    private String sourceBranch;
    private String baseCommitId;
    private String sourceCommitId;
    private MyArrayList<Conflict> conflicts;

    public MergeState(String sourceBranch, String baseCommitId, String sourceCommitId, MyArrayList<Conflict> conflicts) {
        this.sourceBranch = sourceBranch;
        this.baseCommitId = baseCommitId;
        this.sourceCommitId = sourceCommitId;
        this.conflicts = conflicts;
    }

    public String getSourceBranch() {
        return sourceBranch;
    }

    public void setSourceBranch(String sourceBranch) {
        this.sourceBranch = sourceBranch;
    }

    public String getBaseCommitId() {
        return baseCommitId;
    }

    public void setBaseCommitId(String baseCommitId) {
        this.baseCommitId = baseCommitId;
    }

    public String getSourceCommitId() {
        return sourceCommitId;
    }

    public void setSourceCommitId(String sourceCommitId) {
        this.sourceCommitId = sourceCommitId;
    }

    public MyArrayList<Conflict> getConflicts() {
        return conflicts;
    }

    public void setConflicts(MyArrayList<Conflict> conflicts) {
        this.conflicts = conflicts;
    }
}

