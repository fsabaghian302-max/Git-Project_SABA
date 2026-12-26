package model.storage;

import model.core.Branch;
import model.core.Commit;
import model.core.Config;
import model.core.Conflict;
import model.core.MergeState;
import model.core.PullRequest;
import model.core.RefTable;
import model.core.Repository;
import model.core.StagingArea;
import model.core.StagingEntry;
import model.core.StorageException;
import model.core.TrackedFile;
import model.core.VcsException;
import model.datastructures.AVLTree;
import model.datastructures.BST;
import model.datastructures.BranchTree;
import model.datastructures.MyArrayList;
import model.datastructures.MyHashMap;
import model.datastructures.MyLinkedList;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

public class FileManager implements RepositoryStorage {
    private static final String MYGIT = ".mygit";

    @Override
    public boolean isRepoInitialized(String workingDir) {
        File dir = new File(workingDir, MYGIT);
        if (dir.exists() && dir.isDirectory()) {
            return true;
        } else {
            return false;
        }
    }

    @Override
    public void initRepository(String workingDir) throws VcsException {
        try {
            File root = new File(workingDir);
            if (!root.exists()) {
                root.mkdirs();
            }
            File mygit = new File(root, MYGIT);
            mygit.mkdirs();
            new File(mygit, "staging/files").mkdirs();
            new File(mygit, "commits").mkdirs();
            new File(mygit, "refs/heads").mkdirs();
            saveHead(workingDir, "main", false);
            saveConfig(workingDir, new Config());
            saveStagingIndex(workingDir, new StagingArea());
            saveBranchRef(workingDir, new Branch("main", "", "", ""));
        } catch (VcsException e) {
            throw e;
        } catch (Exception e) {
            throw new StorageException("Failed to initialize repository: " + e.getMessage(), e);
        }
    }

    @Override
    public void loadRepository(Repository repo) throws VcsException {
        String wd = repo.getWorkingDir();
        if (!isRepoInitialized(wd)) {
            repo.setInitialized(false);
            return;
        }
        repo.setInitialized(true);

        BST<Commit> commits = loadCommitsFromRoot(wd);
        repo.setCommits(commits);

        Config config = loadConfig(wd);
        repo.setConfig(config);

        loadHead(wd, repo);

        MyArrayList<Branch> branchList = loadAllBranchRefs(wd);
        RefTable refTable = new RefTable();
        BranchTree branchTree = new BranchTree();

        MyHashMap<String, Branch> branchMap = new MyHashMap<String, Branch>();
        for (int i = 0; i < branchList.size(); i++) {
            Branch b = branchList.get(i);
            branchMap.put(b.getName(), b);
            refTable.getRefs().put(b.getName(), b.getHeadCommitId());
        }

        if (!branchMap.containsKey("main")) {
            Branch mainB = new Branch("main", "", "", "");
            branchMap.put("main", mainB);
            refTable.getRefs().put("main", "");
        }

        MyHashMap<String, Boolean> added = new MyHashMap<String, Boolean>();
        added.put("main", true);
        boolean progress = true;
        while (progress) {
            progress = false;
            for (int i = 0; i < branchList.size(); i++) {
                Branch b = branchList.get(i);
                if (!added.containsKey(b.getName())) {
                    String pName = b.getParentBranch();
                    if (pName == null || pName.length() == 0) {
                        pName = "main";
                    }
                    if (added.containsKey(pName)) {
                        branchTree.addBranch(pName, b.getName(), b.getForkCommitId());
                        added.put(b.getName(), true);
                        progress = true;
                    }
                }
            }
        }
        for (int i = 0; i < branchList.size(); i++) {
            Branch b = branchList.get(i);
            if (!added.containsKey(b.getName())) {
                branchTree.addBranch("main", b.getName(), b.getForkCommitId());
                added.put(b.getName(), true);
            }
        }

        MyArrayList<BranchTree.BranchNode> allNodes = branchTree.getAllBranches();
        for (int i = 0; i < allNodes.size(); i++) {
            BranchTree.BranchNode node = allNodes.get(i);
            Branch b = branchMap.get(node.getName());
            if (b != null) {
                rebuildBranchCommits(node, b.getHeadCommitId(), b.getForkCommitId(), commits);
            }
        }

        repo.setRefTable(refTable);
        repo.setBranchTree(branchTree);

        StagingArea staging = loadStagingArea(wd);
        repo.setStagingArea(staging);

        MergeState ms = loadMergeState(wd);
        repo.setMergeState(ms);
    }

    private void rebuildBranchCommits(BranchTree.BranchNode node, String headId, String forkId, BST<Commit> commits) {
        if (headId == null || headId.length() == 0) {
            return;
        }
        MyArrayList<String> chain = new MyArrayList<String>();
        String cur = headId;
        while (cur != null && cur.length() > 0) {
            if (forkId != null && forkId.length() > 0 && cur.equals(forkId)) {
                break;
            }
            Commit c = commits.search(cur);
            if (c == null) {
                break;
            }
            chain.add(cur);
            cur = c.getParentHash();
        }
        MyLinkedList<String> list = node.getCommits();
        list.clear();
        for (int i = chain.size() - 1; i >= 0; i--) {
            list.addLast(chain.get(i));
        }
    }

    private void loadHead(String workingDir, Repository repo) throws VcsException {
        File f = new File(workingDir, MYGIT + "/HEAD");
        if (!f.exists()) {
            repo.setHeadRef("main");
            repo.setDetachedHead(false);
            return;
        }
        String text = readTextFile(f).trim();
        if (text.startsWith("ref:")) {
            String branchName = text.substring(4).trim();
            repo.setHeadRef(branchName);
            repo.setDetachedHead(false);
        } else {
            repo.setHeadRef(text);
            repo.setDetachedHead(true);
        }
    }

    @Override
    public void saveHead(String workingDir, String headRef, boolean detached) throws VcsException {
        File f = new File(workingDir, MYGIT + "/HEAD");
        String content;
        if (detached) {
            content = headRef + "\n";
        } else {
            content = "ref: " + headRef + "\n";
        }
        writeTextFile(f, content);
    }

    private Config loadConfig(String workingDir) throws VcsException {
        Config cfg = new Config();
        File f = new File(workingDir, MYGIT + "/config");
        if (!f.exists()) {
            return cfg;
        }
        String text = readTextFile(f);
        String[] lines = text.split("\r?\n", -1);
        for (int i = 0; i < lines.length; i++) {
            String line = lines[i];
            if (line.startsWith("name=")) {
                cfg.setUserName(line.substring(5));
            } else if (line.startsWith("email=")) {
                cfg.setUserEmail(line.substring(6));
            } else if (line.startsWith("remote=")) {
                cfg.setRemotePath(line.substring(7));
            }
        }
        return cfg;
    }

    @Override
    public void saveConfig(String workingDir, Config config) throws VcsException {
        File f = new File(workingDir, MYGIT + "/config");
        StringBuilder sb = new StringBuilder();
        sb.append("name=").append(nonNull(config.getUserName())).append("\n");
        sb.append("email=").append(nonNull(config.getUserEmail())).append("\n");
        sb.append("remote=").append(nonNull(config.getRemotePath())).append("\n");
        writeTextFile(f, sb.toString());
    }

    @Override
    public void saveBranchRef(String workingDir, Branch branch) throws VcsException {
        File dir = new File(workingDir, MYGIT + "/refs/heads");
        if (!dir.exists()) {
            dir.mkdirs();
        }
        File f = new File(dir, branch.getName());
        StringBuilder sb = new StringBuilder();
        sb.append("commitId=").append(nonNull(branch.getHeadCommitId())).append("\n");
        sb.append("parentBranch=").append(nonNull(branch.getParentBranch())).append("\n");
        sb.append("forkCommitId=").append(nonNull(branch.getForkCommitId())).append("\n");
        writeTextFile(f, sb.toString());
    }

    @Override
    public Branch loadBranchRef(String repoRoot, String branchName) throws VcsException {
        File f = new File(repoRoot, MYGIT + "/refs/heads/" + branchName);
        if (!f.exists()) {
            return null;
        }
        String text = readTextFile(f);
        String commitId = "";
        String parentBranch = "";
        String forkCommitId = "";
        String[] lines = text.split("\r?\n", -1);
        for (int i = 0; i < lines.length; i++) {
            String line = lines[i];
            if (line.startsWith("commitId=")) {
                commitId = line.substring(9);
            } else if (line.startsWith("parentBranch=")) {
                parentBranch = line.substring(13);
            } else if (line.startsWith("forkCommitId=")) {
                forkCommitId = line.substring(13);
            }
        }
        return new Branch(branchName, commitId, parentBranch, forkCommitId);
    }

    @Override
    public MyArrayList<Branch> loadAllBranchRefs(String repoRoot) throws VcsException {
        MyArrayList<Branch> list = new MyArrayList<Branch>();
        File dir = new File(repoRoot, MYGIT + "/refs/heads");
        if (!dir.exists() || !dir.isDirectory()) {
            return list;
        }
        File[] files = dir.listFiles();
        if (files == null) {
            return list;
        }
        for (int i = 0; i < files.length; i++) {
            if (files[i].isFile()) {
                Branch b = loadBranchRef(repoRoot, files[i].getName());
                if (b != null) {
                    list.add(b);
                }
            }
        }
        return list;
    }

    private StagingArea loadStagingArea(String workingDir) throws VcsException {
        StagingArea area = new StagingArea();
        File f = new File(workingDir, MYGIT + "/staging/index.txt");
        if (!f.exists()) {
            return area;
        }
        String text = readTextFile(f);
        String[] lines = text.split("\r?\n", -1);
        for (int i = 0; i < lines.length; i++) {
            String line = lines[i].trim();
            if (line.length() == 0) {
                continue;
            }
            String[] parts = splitPipe(line, 3);
            if (parts.length >= 3) {
                StagingEntry entry = new StagingEntry(parts[0], parts[1], parts[2]);
                area.getEntries().insert(entry.getPath(), entry);
            }
        }
        return area;
    }

    @Override
    public void saveStagingIndex(String workingDir, StagingArea stagingArea) throws VcsException {
        File dir = new File(workingDir, MYGIT + "/staging");
        if (!dir.exists()) {
            dir.mkdirs();
        }
        File f = new File(dir, "index.txt");
        MyArrayList<StagingEntry> list = stagingArea.getEntries().inOrder();
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < list.size(); i++) {
            StagingEntry e = list.get(i);
            sb.append(e.getPath()).append("|").append(e.getStatus()).append("|").append(nonNull(e.getHash())).append("\n");
        }
        writeTextFile(f, sb.toString());
    }

    @Override
    public void copyToStaging(String workingDir, String relPath) throws VcsException {
        byte[] data = readWorkingFile(workingDir, relPath);
        writeToStaging(workingDir, relPath, data);
    }

    @Override
    public void writeToStaging(String workingDir, String relPath, byte[] data) throws VcsException {
        File target = new File(workingDir, MYGIT + "/staging/files/" + relPath);
        writeBytesFile(target, data);
    }

    @Override
    public void deleteFromStaging(String workingDir, String relPath) throws VcsException {
        File target = new File(workingDir, MYGIT + "/staging/files/" + relPath);
        if (target.exists()) {
            target.delete();
        }
    }

    @Override
    public void clearStaging(String workingDir) throws VcsException {
        File filesDir = new File(workingDir, MYGIT + "/staging/files");
        if (filesDir.exists()) {
            deleteRecursive(filesDir);
        }
        filesDir.mkdirs();
        saveStagingIndex(workingDir, new StagingArea());
    }

    @Override
    public byte[] readStagedFile(String workingDir, String relPath) throws VcsException {
        File f = new File(workingDir, MYGIT + "/staging/files/" + relPath);
        return readBytesFile(f);
    }

    @Override
    public boolean stagedFileExists(String workingDir, String relPath) {
        File f = new File(workingDir, MYGIT + "/staging/files/" + relPath);
        if (f.exists() && f.isFile()) {
            return true;
        } else {
            return false;
        }
    }

    @Override
    public void saveCommit(String workingDir, Commit commit, MyArrayList<String> physicalPaths, boolean fromStaging) throws VcsException {
        MyArrayList<byte[]> dataList = new MyArrayList<byte[]>();
        for (int i = 0; i < physicalPaths.size(); i++) {
            String p = physicalPaths.get(i);
            if (fromStaging) {
                dataList.add(readStagedFile(workingDir, p));
            } else {
                dataList.add(readWorkingFile(workingDir, p));
            }
        }
        saveCommitWithBytes(workingDir, commit, physicalPaths, dataList);
    }

    @Override
    public void saveCommitWithBytes(String workingDir, Commit commit, MyArrayList<String> physicalPaths, MyArrayList<byte[]> physicalBytes) throws VcsException {
        File commitDir = new File(workingDir, MYGIT + "/commits/" + commit.getHash());
        File filesDir = new File(commitDir, "files");
        filesDir.mkdirs();

        for (int i = 0; i < physicalPaths.size(); i++) {
            File out = new File(filesDir, physicalPaths.get(i));
            writeBytesFile(out, physicalBytes.get(i));
        }

        StringBuilder meta = new StringBuilder();
        meta.append("hash=").append(commit.getHash()).append("\n");
        meta.append("parentHash=").append(nonNull(commit.getParentHash())).append("\n");
        meta.append("author=").append(nonNull(commit.getAuthor())).append("\n");
        meta.append("timestamp=").append(commit.getTimestamp()).append("\n");
        meta.append("message=").append(escapeNewlines(nonNull(commit.getMessage()))).append("\n");
        writeTextFile(new File(commitDir, "meta.txt"), meta.toString());

        MyArrayList<TrackedFile> allFiles = commit.getFiles().inOrder();
        StringBuilder fl = new StringBuilder();
        for (int i = 0; i < allFiles.size(); i++) {
            TrackedFile tf = allFiles.get(i);
            fl.append(tf.getPath()).append("|").append(tf.getHash()).append("|").append(tf.getSourceCommitId()).append("\n");
        }
        writeTextFile(new File(commitDir, "files.txt"), fl.toString());
    }

    @Override
    public BST<Commit> loadCommitsFromRoot(String repoRoot) throws VcsException {
        BST<Commit> bst = new BST<Commit>();
        File commitsDir = new File(repoRoot, MYGIT + "/commits");
        if (!commitsDir.exists() || !commitsDir.isDirectory()) {
            return bst;
        }
        File[] dirs = commitsDir.listFiles();
        if (dirs == null) {
            return bst;
        }
        for (int i = 0; i < dirs.length; i++) {
            if (dirs[i].isDirectory()) {
                Commit c = loadSingleCommit(dirs[i]);
                if (c != null) {
                    bst.insert(c.getHash(), c);
                }
            }
        }
        return bst;
    }

    private Commit loadSingleCommit(File commitDir) throws VcsException {
        File metaFile = new File(commitDir, "meta.txt");
        if (!metaFile.exists()) {
            return null;
        }
        String metaText = readTextFile(metaFile);
        String hash = commitDir.getName();
        String parentHash = "";
        String author = "";
        long timestamp = 0L;
        String message = "";

        String[] lines = metaText.split("\r?\n", -1);
        for (int i = 0; i < lines.length; i++) {
            String line = lines[i];
            if (line.startsWith("hash=")) {
                hash = line.substring(5);
            } else if (line.startsWith("parentHash=")) {
                parentHash = line.substring(11);
            } else if (line.startsWith("author=")) {
                author = line.substring(7);
            } else if (line.startsWith("timestamp=")) {
                String ts = line.substring(10).trim();
                if (ts.length() > 0) {
                    timestamp = Long.parseLong(ts);
                }
            } else if (line.startsWith("message=")) {
                message = unescapeNewlines(line.substring(8));
            }
        }

        AVLTree<TrackedFile> tree = new AVLTree<TrackedFile>();
        File filesFile = new File(commitDir, "files.txt");
        if (filesFile.exists()) {
            String filesText = readTextFile(filesFile);
            String[] flines = filesText.split("\r?\n", -1);
            for (int i = 0; i < flines.length; i++) {
                String fl = flines[i].trim();
                if (fl.length() == 0) {
                    continue;
                }
                String[] parts = splitPipe(fl, 3);
                if (parts.length >= 3) {
                    TrackedFile tf = new TrackedFile(parts[0], parts[1], parts[2]);
                    tree.insert(tf.getPath(), tf);
                }
            }
        }
        return new Commit(hash, parentHash, author, timestamp, message, tree);
    }

    @Override
    public byte[] readCommitFile(String repoRoot, String sourceCommitId, String relPath) throws VcsException {
        File f = new File(repoRoot, MYGIT + "/commits/" + sourceCommitId + "/files/" + relPath);
        return readBytesFile(f);
    }

    private MergeState loadMergeState(String workingDir) throws VcsException {
        File f = new File(workingDir, MYGIT + "/MERGE_STATE");
        if (!f.exists()) {
            return null;
        }
        String text = readTextFile(f);
        String sourceBranch = "";
        String baseCommitId = "";
        String sourceCommitId = "";
        MyArrayList<Conflict> conflicts = new MyArrayList<Conflict>();
        String[] lines = text.split("\r?\n", -1);
        for (int i = 0; i < lines.length; i++) {
            String line = lines[i];
            if (line.startsWith("sourceBranch=")) {
                sourceBranch = line.substring(13);
            } else if (line.startsWith("baseCommitId=")) {
                baseCommitId = line.substring(13);
            } else if (line.startsWith("sourceCommitId=")) {
                sourceCommitId = line.substring(15);
            } else if (line.startsWith("conflict=")) {
                String rest = line.substring(9);
                String[] parts = splitPipe(rest, 5);
                if (parts.length >= 5) {
                    conflicts.add(new Conflict(parts[0], parts[1], parts[2], parts[3], parts[4]));
                }
            }
        }
        return new MergeState(sourceBranch, baseCommitId, sourceCommitId, conflicts);
    }

    @Override
    public void saveMergeState(String workingDir, MergeState mergeState) throws VcsException {
        File f = new File(workingDir, MYGIT + "/MERGE_STATE");
        StringBuilder sb = new StringBuilder();
        sb.append("sourceBranch=").append(nonNull(mergeState.getSourceBranch())).append("\n");
        sb.append("baseCommitId=").append(nonNull(mergeState.getBaseCommitId())).append("\n");
        sb.append("sourceCommitId=").append(nonNull(mergeState.getSourceCommitId())).append("\n");
        MyArrayList<Conflict> list = mergeState.getConflicts();
        for (int i = 0; i < list.size(); i++) {
            Conflict c = list.get(i);
            sb.append("conflict=")
                    .append(nonNull(c.getPath())).append("|")
                    .append(nonNull(c.getOursHash())).append("|")
                    .append(nonNull(c.getOursSourceCommitId())).append("|")
                    .append(nonNull(c.getTheirsHash())).append("|")
                    .append(nonNull(c.getTheirsSourceCommitId())).append("\n");
        }
        writeTextFile(f, sb.toString());
    }

    @Override
    public void deleteMergeState(String workingDir) throws VcsException {
        File f = new File(workingDir, MYGIT + "/MERGE_STATE");
        if (f.exists()) {
            f.delete();
        }
    }

    @Override
    public String normalizeAndValidatePath(String workingDir, String inputPath) throws VcsException {
        if (inputPath == null || inputPath.trim().length() == 0) {
            throw new VcsException("Invalid path");
        }
        Path root = Paths.get(workingDir).toAbsolutePath().normalize();
        Path resolved = root.resolve(inputPath).normalize();
        if (!resolved.startsWith(root)) {
            throw new VcsException("Path is outside working area: " + inputPath);
        }
        Path rel = root.relativize(resolved);
        String norm = rel.toString().replace("\\", "/");
        if (norm.equals(MYGIT) || norm.startsWith(MYGIT + "/")) {
            throw new VcsException("Access to .mygit directory is forbidden");
        }
        return norm;
    }

    @Override
    public boolean workingFileExists(String workingDir, String relPath) {
        File f = new File(workingDir, relPath);
        if (f.exists() && f.isFile()) {
            return true;
        } else {
            return false;
        }
    }

    @Override
    public boolean isWorkingDirectory(String workingDir, String relPath) {
        File f;
        if (relPath.length() == 0 || relPath.equals(".")) {
            f = new File(workingDir);
        } else {
            f = new File(workingDir, relPath);
        }
        if (f.exists() && f.isDirectory()) {
            return true;
        } else {
            return false;
        }
    }

    @Override
    public byte[] readWorkingFile(String workingDir, String relPath) throws VcsException {
        File f = new File(workingDir, relPath);
        return readBytesFile(f);
    }

    @Override
    public void writeWorkingFile(String workingDir, String relPath, byte[] data) throws VcsException {
        File f = new File(workingDir, relPath);
        writeBytesFile(f, data);
    }

    @Override
    public void deleteWorkingFile(String workingDir, String relPath) throws VcsException {
        File f = new File(workingDir, relPath);
        if (f.exists() && f.isFile()) {
            f.delete();
        }
    }

    @Override
    public void cleanupEmptyDirs(String workingDir) throws VcsException {
        File root = new File(workingDir);
        File[] items = root.listFiles();
        if (items == null) {
            return;
        }
        for (int i = 0; i < items.length; i++) {
            File item = items[i];
            if (item.isDirectory() && !item.getName().equals(MYGIT) && !item.getName().equals(".git")) {
                cleanupEmptyDirRec(item);
            }
        }
    }

    private boolean cleanupEmptyDirRec(File dir) {
        File[] items = dir.listFiles();
        if (items != null) {
            for (int i = 0; i < items.length; i++) {
                if (items[i].isDirectory()) {
                    cleanupEmptyDirRec(items[i]);
                }
            }
        }
        File[] after = dir.listFiles();
        if (after == null || after.length == 0) {
            dir.delete();
            return true;
        }
        return false;
    }

    @Override
    public MyArrayList<String> listWorkingFiles(String workingDir) throws VcsException {
        return listWorkingFilesUnder(workingDir, "");
    }

    @Override
    public MyArrayList<String> listWorkingFilesUnder(String workingDir, String relDir) throws VcsException {
        MyArrayList<String> res = new MyArrayList<String>();
        File root = new File(workingDir);
        File start;
        if (relDir == null || relDir.length() == 0 || relDir.equals(".")) {
            start = root;
        } else {
            start = new File(root, relDir);
        }
        if (!start.exists()) {
            return res;
        }
        Path rootPath = root.toPath().toAbsolutePath().normalize();
        walkFiles(rootPath, start, res);
        sortStrings(res);
        return res;
    }

    private void walkFiles(Path rootPath, File current, MyArrayList<String> res) {
        if (current.getName().equals(MYGIT) || current.getName().equals(".git")) {
            return;
        }
        if (current.isFile()) {
            Path p = current.toPath().toAbsolutePath().normalize();
            String rel = rootPath.relativize(p).toString().replace("\\", "/");
            res.add(rel);
            return;
        }
        if (current.isDirectory()) {
            File[] items = current.listFiles();
            if (items == null) {
                return;
            }
            for (int i = 0; i < items.length; i++) {
                walkFiles(rootPath, items[i], res);
            }
        }
    }

    @Override
    public void ensureRemoteInitialized(String remotePath) throws VcsException {
        File remote = new File(remotePath);
        File mygit = new File(remote, MYGIT);
        if (!mygit.exists()) {
            new File(mygit, "commits").mkdirs();
            new File(mygit, "refs/heads").mkdirs();
            new File(mygit, "pull-requests").mkdirs();
        } else {
            new File(mygit, "commits").mkdirs();
            new File(mygit, "refs/heads").mkdirs();
            new File(mygit, "pull-requests").mkdirs();
        }
    }

    @Override
    public boolean remoteExists(String remotePath) {
        if (remotePath == null || remotePath.trim().length() == 0) {
            return false;
        }
        File mygit = new File(remotePath, MYGIT);
        if (mygit.exists() && mygit.isDirectory()) {
            return true;
        } else {
            return false;
        }
    }

    @Override
    public void copyCommitFolder(String fromRoot, String toRoot, String commitId) throws VcsException {
        File src = new File(fromRoot, MYGIT + "/commits/" + commitId);
        File dst = new File(toRoot, MYGIT + "/commits/" + commitId);
        if (!src.exists()) {
            throw new StorageException("Commit folder not found: " + commitId);
        }
        copyDirRecursive(src, dst);
    }

    @Override
    public void cloneRemoteToLocal(String remotePath, String localPath) throws VcsException {
        if (!remoteExists(remotePath)) {
            throw new VcsException("Remote repository not found: " + remotePath);
        }
        File local = new File(localPath);
        if (local.exists()) {
            File[] items = local.listFiles();
            if (items != null && items.length > 0) {
                throw new VcsException("Destination path already exists and is not empty: " + localPath);
            }
        } else {
            local.mkdirs();
        }
        File srcMygit = new File(remotePath, MYGIT);
        File dstMygit = new File(local, MYGIT);
        copyDirRecursive(srcMygit, dstMygit);

        new File(dstMygit, "staging/files").mkdirs();
        new File(dstMygit, "commits").mkdirs();
        new File(dstMygit, "refs/heads").mkdirs();

        saveHead(localPath, "main", false);
        Config cfg = new Config();
        cfg.setRemotePath(new File(remotePath).getAbsolutePath());
        saveConfig(localPath, cfg);
        saveStagingIndex(localPath, new StagingArea());
        File ms = new File(dstMygit, "MERGE_STATE");
        if (ms.exists()) {
            ms.delete();
        }
        File prDir = new File(dstMygit, "pull-requests");
        if (prDir.exists()) {
            deleteRecursive(prDir);
        }
    }

    @Override
    public MyArrayList<PullRequest> loadPullRequests(String remotePath) throws VcsException {
        MyArrayList<PullRequest> list = new MyArrayList<PullRequest>();
        File dir = new File(remotePath, MYGIT + "/pull-requests");
        if (!dir.exists() || !dir.isDirectory()) {
            return list;
        }
        File[] files = dir.listFiles();
        if (files == null) {
            return list;
        }
        for (int i = 0; i < files.length; i++) {
            if (files[i].isFile() && files[i].getName().endsWith(".txt")) {
                PullRequest pr = loadSinglePr(files[i]);
                if (pr != null) {
                    list.add(pr);
                }
            }
        }
        sortPullRequests(list);
        return list;
    }

    private PullRequest loadSinglePr(File f) throws VcsException {
        String text = readTextFile(f);
        int id = 0;
        String title = "";
        String source = "";
        String target = "";
        String status = "OPEN";
        String[] lines = text.split("\r?\n", -1);
        for (int i = 0; i < lines.length; i++) {
            String line = lines[i];
            if (line.startsWith("id=")) {
                id = Integer.parseInt(line.substring(3).trim());
            } else if (line.startsWith("title=")) {
                title = line.substring(6);
            } else if (line.startsWith("sourceBranch=")) {
                source = line.substring(13);
            } else if (line.startsWith("targetBranch=")) {
                target = line.substring(13);
            } else if (line.startsWith("status=")) {
                status = line.substring(7);
            }
        }
        if (id == 0) {
            return null;
        }
        return new PullRequest(id, title, source, target, status);
    }

    @Override
    public void savePullRequest(String remotePath, PullRequest pr) throws VcsException {
        File dir = new File(remotePath, MYGIT + "/pull-requests");
        if (!dir.exists()) {
            dir.mkdirs();
        }
        File f = new File(dir, pr.getId() + ".txt");
        StringBuilder sb = new StringBuilder();
        sb.append("id=").append(pr.getId()).append("\n");
        sb.append("title=").append(nonNull(pr.getTitle())).append("\n");
        sb.append("sourceBranch=").append(nonNull(pr.getSourceBranch())).append("\n");
        sb.append("targetBranch=").append(nonNull(pr.getTargetBranch())).append("\n");
        sb.append("status=").append(nonNull(pr.getStatus())).append("\n");
        writeTextFile(f, sb.toString());
    }

    private void copyDirRecursive(File src, File dst) throws VcsException {
        if (src.isDirectory()) {
            if (!dst.exists()) {
                dst.mkdirs();
            }
            File[] items = src.listFiles();
            if (items != null) {
                for (int i = 0; i < items.length; i++) {
                    copyDirRecursive(items[i], new File(dst, items[i].getName()));
                }
            }
        } else {
            byte[] data = readBytesFile(src);
            writeBytesFile(dst, data);
        }
    }

    private void deleteRecursive(File f) {
        if (f.isDirectory()) {
            File[] items = f.listFiles();
            if (items != null) {
                for (int i = 0; i < items.length; i++) {
                    deleteRecursive(items[i]);
                }
            }
        }
        f.delete();
    }

    private byte[] readBytesFile(File f) throws VcsException {
        try {
            return Files.readAllBytes(f.toPath());
        } catch (IOException e) {
            throw new StorageException("Could not read file: " + f.getPath(), e);
        }
    }

    private void writeBytesFile(File f, byte[] data) throws VcsException {
        try {
            File parent = f.getParentFile();
            if (parent != null && !parent.exists()) {
                parent.mkdirs();
            }
            Files.write(f.toPath(), data);
        } catch (IOException e) {
            throw new StorageException("Could not write file: " + f.getPath(), e);
        }
    }

    private String readTextFile(File f) throws VcsException {
        byte[] b = readBytesFile(f);
        return new String(b, StandardCharsets.UTF_8);
    }

    private void writeTextFile(File f, String content) throws VcsException {
        writeBytesFile(f, content.getBytes(StandardCharsets.UTF_8));
    }

    private String nonNull(String s) {
        if (s == null) {
            return "";
        } else {
            return s;
        }
    }

    private String escapeNewlines(String s) {
        return s.replace("\\", "\\\\").replace("\n", "\\n").replace("\r", "");
    }

    private String unescapeNewlines(String s) {
        StringBuilder sb = new StringBuilder();
        int i = 0;
        while (i < s.length()) {
            char c = s.charAt(i);
            if (c == '\\' && i + 1 < s.length()) {
                char next = s.charAt(i + 1);
                if (next == 'n') {
                    sb.append('\n');
                    i = i + 2;
                } else if (next == '\\') {
                    sb.append('\\');
                    i = i + 2;
                } else {
                    sb.append(c);
                    i++;
                }
            } else {
                sb.append(c);
                i++;
            }
        }
        return sb.toString();
    }

    private String[] splitPipe(String line, int maxParts) {
        MyArrayList<String> parts = new MyArrayList<String>();
        StringBuilder cur = new StringBuilder();
        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (c == '|' && parts.size() < maxParts - 1) {
                parts.add(cur.toString());
                cur = new StringBuilder();
            } else {
                cur.append(c);
            }
        }
        parts.add(cur.toString());
        String[] arr = new String[parts.size()];
        for (int i = 0; i < parts.size(); i++) {
            arr[i] = parts.get(i);
        }
        return arr;
    }

    private void sortStrings(MyArrayList<String> list) {
        for (int i = 1; i < list.size(); i++) {
            String key = list.get(i);
            int j = i - 1;
            while (j >= 0 && list.get(j).compareTo(key) > 0) {
                list.set(j + 1, list.get(j));
                j--;
            }
            list.set(j + 1, key);
        }
    }

    private void sortPullRequests(MyArrayList<PullRequest> list) {
        for (int i = 1; i < list.size(); i++) {
            PullRequest key = list.get(i);
            int j = i - 1;
            while (j >= 0 && list.get(j).getId() > key.getId()) {
                list.set(j + 1, list.get(j));
                j--;
            }
            list.set(j + 1, key);
        }
    }
}
