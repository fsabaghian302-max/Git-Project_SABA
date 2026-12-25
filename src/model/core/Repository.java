package model.core;

import model.datastructures.BST;
import model.datastructures.BranchTree;

public class Repository {
    private String workingDir;
    private boolean initialized;
    private String headRef;
    private boolean detachedHead;
    private Config config;
    private RefTable refTable;
    private StagingArea stagingArea;
    private BST<Commit> commits;
    private BranchTree branchTree;
    private MergeState mergeState;

    public Repository(String workingDir) {
        this.workingDir = workingDir;
        this.initialized = false;
        this.headRef = "main";
        this.detachedHead = false;
        this.config = new Config();
        this.refTable = new RefTable();
        this.stagingArea = new StagingArea();
        this.commits = new BST<Commit>();
        this.branchTree = new BranchTree();
        this.mergeState = null;
    }

    public String getWorkingDir() {
        return workingDir;
    }

    public void setWorkingDir(String workingDir) {
        this.workingDir = workingDir;
    }

    public boolean isInitialized() {
        return initialized;
    }

    public void setInitialized(boolean initialized) {
        this.initialized = initialized;
    }

    public String getHeadRef() {
        return headRef;
    }

    public void setHeadRef(String headRef) {
        this.headRef = headRef;
    }

    public boolean isDetachedHead() {
        return detachedHead;
    }

    public void setDetachedHead(boolean detachedHead) {
        this.detachedHead = detachedHead;
    }

    public Config getConfig() {
        return config;
    }

    public void setConfig(Config config) {
        this.config = config;
    }

    public RefTable getRefTable() {
        return refTable;
    }

    public void setRefTable(RefTable refTable) {
        this.refTable = refTable;
    }

    public StagingArea getStagingArea() {
        return stagingArea;
    }

    public void setStagingArea(StagingArea stagingArea) {
        this.stagingArea = stagingArea;
    }

    public BST<Commit> getCommits() {
        return commits;
    }

    public void setCommits(BST<Commit> commits) {
        this.commits = commits;
    }

    public BranchTree getBranchTree() {
        return branchTree;
    }

    public void setBranchTree(BranchTree branchTree) {
        this.branchTree = branchTree;
    }

    public MergeState getMergeState() {
        return mergeState;
    }

    public void setMergeState(MergeState mergeState) {
        this.mergeState = mergeState;
    }
}
