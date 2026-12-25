package model.algorithms;

import model.core.TrackedFile;
import model.core.VcsException;
import model.datastructures.MyArrayList;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public class Hasher {
    public String hashBlob(byte[] data) throws VcsException {
        return computeSha1("blob", data);
    }

    public String hashCommit(String parentHash, MyArrayList<TrackedFile> sortedFiles, String author, long timestamp, String message) throws VcsException {
        StringBuilder sb = new StringBuilder();
        sb.append("parent:").append(parentHash).append("\n");
        for (int i = 0; i < sortedFiles.size(); i++) {
            TrackedFile tf = sortedFiles.get(i);
            sb.append("file:").append(tf.getPath()).append("|").append(tf.getHash()).append("\n");
        }
        sb.append("author:").append(author).append("\n");
        sb.append("timestamp:").append(timestamp).append("\n");
        sb.append("message:").append(message);
        byte[] bytes = sb.toString().getBytes(StandardCharsets.UTF_8);
        return computeSha1("commit", bytes);
    }

    private String computeSha1(String type, byte[] content) throws VcsException {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-1");
            String header = type + " " + content.length + "\0";
            md.update(header.getBytes(StandardCharsets.UTF_8));
            md.update(content);
            byte[] digest = md.digest();
            StringBuilder hex = new StringBuilder();
            for (int i = 0; i < digest.length; i++) {
                int v = digest[i] & 0xff;
                if (v < 16) {
                    hex.append('0');
                }
                hex.append(Integer.toHexString(v));
            }
            return hex.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new VcsException("SHA-1 algorithm not available", e);
        }
    }
}
