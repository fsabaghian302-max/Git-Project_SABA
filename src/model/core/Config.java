package model.core;

public class Config {
    private String userName;
    private String userEmail;
    private String remotePath;

    public Config() {
        this.userName = "";
        this.userEmail = "";
        this.remotePath = "";
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public String getUserEmail() {
        return userEmail;
    }

    public void setUserEmail(String userEmail) {
        this.userEmail = userEmail;
    }

    public String getRemotePath() {
        return remotePath;
    }

    public void setRemotePath(String remotePath) {
        this.remotePath = remotePath;
    }
}

