package model.storage;

import model.core.Branch;
import model.core.Commit;
import model.core.Config;
import model.core.MergeState;
import model.core.PullRequest;
import model.core.Repository;
import model.core.StagingArea;
import model.core.VcsException;
import model.datastructures.BST;
import model.datastructures.MyArrayList;

public interface RepositoryStorage {
    boolean isRepoInitialized(String workingDir);

    void initRepository(String workingDir) throws VcsException;

    void loadRepository(Repository repo) throws VcsException;

    void saveHead(String workingDir, String headRef, boolean detached) throws VcsException;

    void saveConfig(String workingDir, Config config) throws VcsException;

    void saveBranchRef(String workingDir, Branch branch) throws VcsException;

    Branch loadBranchRef(String repoRoot, String branchName) throws VcsException;

    MyArrayList<Branch> loadAllBranchRefs(String repoRoot) throws VcsException;

    void saveStagingIndex(String workingDir, StagingArea stagingArea) throws VcsException;

    void copyToStaging(String workingDir, String relPath) throws VcsException;

    void writeToStaging(String workingDir, String relPath, byte[] data) throws VcsException;

    void deleteFromStaging(String workingDir, String relPath) throws VcsException;

    void clearStaging(String workingDir) throws VcsException;

    byte[] readStagedFile(String workingDir, String relPath) throws VcsException;

    boolean stagedFileExists(String workingDir, String relPath);

    void saveCommit(String workingDir, Commit commit, MyArrayList<String> physicalPaths, boolean fromStaging) throws VcsException;

    void saveCommitWithBytes(String workingDir, Commit commit, MyArrayList<String> physicalPaths, MyArrayList<byte[]> physicalBytes) throws VcsException;

    byte[] readCommitFile(String repoRoot, String sourceCommitId, String relPath) throws VcsException;

    void saveMergeState(String workingDir, MergeState mergeState) throws VcsException;

    void deleteMergeState(String workingDir) throws VcsException;

    String normalizeAndValidatePath(String workingDir, String inputPath) throws VcsException;

    boolean workingFileExists(String workingDir, String relPath);

    boolean isWorkingDirectory(String workingDir, String relPath);

    byte[] readWorkingFile(String workingDir, String relPath) throws VcsException;

    void writeWorkingFile(String workingDir, String relPath, byte[] data) throws VcsException;

    void deleteWorkingFile(String workingDir, String relPath) throws VcsException;

    void cleanupEmptyDirs(String workingDir) throws VcsException;

    MyArrayList<String> listWorkingFiles(String workingDir) throws VcsException;

    MyArrayList<String> listWorkingFilesUnder(String workingDir, String relDir) throws VcsException;

    void ensureRemoteInitialized(String remotePath) throws VcsException;

    boolean remoteExists(String remotePath);

    BST<Commit> loadCommitsFromRoot(String repoRoot) throws VcsException;

    void copyCommitFolder(String fromRoot, String toRoot, String commitId) throws VcsException;

    void cloneRemoteToLocal(String remotePath, String localPath) throws VcsException;

    MyArrayList<PullRequest> loadPullRequests(String remotePath) throws VcsException;

    void savePullRequest(String remotePath, PullRequest pr) throws VcsException;
}
