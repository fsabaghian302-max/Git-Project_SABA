package model.datastructures;

public class BranchTree {
    public static class BranchNode {
        private String name;
        private BranchNode parent;
        private String forkCommitId;
        private MyLinkedList<String> commits;
        private MyArrayList<BranchNode> children;

        public BranchNode(String name, BranchNode parent, String forkCommitId) {
            this.name = name;
            this.parent = parent;
            this.forkCommitId = forkCommitId;
            this.commits = new MyLinkedList<String>();
            this.children = new MyArrayList<BranchNode>();
        }

        public String getName() {
            return name;
        }

        public BranchNode getParent() {
            return parent;
        }

        public void setParent(BranchNode parent) {
            this.parent = parent;
        }

        public String getForkCommitId() {
            return forkCommitId;
        }

        public void setForkCommitId(String forkCommitId) {
            this.forkCommitId = forkCommitId;
        }

        public MyLinkedList<String> getCommits() {
            return commits;
        }

        public MyArrayList<BranchNode> getChildren() {
            return children;
        }
    }

    private BranchNode root;

    public BranchTree() {
        this.root = new BranchNode("main", null, "");
    }

    public BranchNode getRoot() {
        return root;
    }

    public BranchNode findBranch(String name) {
        return findRec(root, name);
    }

    private BranchNode findRec(BranchNode node, String name) {
        if (node == null) {
            return null;
        }
        if (node.getName().equals(name)) {
            return node;
        }
        MyArrayList<BranchNode> kids = node.getChildren();
        for (int i = 0; i < kids.size(); i++) {
            BranchNode res = findRec(kids.get(i), name);
            if (res != null) {
                return res;
            }
        }
        return null;
    }

    public BranchNode addBranch(String parentName, String branchName, String forkCommitId) {
        BranchNode parentNode = findBranch(parentName);
        if (parentNode == null) {
            parentNode = root;
        }
        BranchNode child = new BranchNode(branchName, parentNode, forkCommitId);
        parentNode.getChildren().add(child);
        return child;
    }

    public MyArrayList<BranchNode> getAllBranches() {
        MyArrayList<BranchNode> list = new MyArrayList<BranchNode>();
        collectRec(root, list);
        return list;
    }

    private void collectRec(BranchNode node, MyArrayList<BranchNode> list) {
        if (node == null) {
            return;
        }
        list.add(node);
        MyArrayList<BranchNode> kids = node.getChildren();
        for (int i = 0; i < kids.size(); i++) {
            collectRec(kids.get(i), list);
        }
    }
}
