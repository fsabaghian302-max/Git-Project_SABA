package model.core;

import model.datastructures.AVLTree;

public class StagingArea {
    private AVLTree<StagingEntry> entries;

    public StagingArea() {
        this.entries = new AVLTree<StagingEntry>();
    }

    public AVLTree<StagingEntry> getEntries() {
        return entries;
    }

    public void setEntries(AVLTree<StagingEntry> entries) {
        this.entries = entries;
    }
}
