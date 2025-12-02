
package Model;

import java.security.Timestamp;

public class User {
    private int userID;
    private String username;
    private String password;
    private String avatarPath;
    private Timestamp createdAt;

    // Constructor
    public User(int userID, String username, String password, String avatarPath) {
        this.userID = userID;
        this.username = username;
        this.password = password;
        this.avatarPath = avatarPath;
    }

    // Getters and Setters
    public int getUserID() {
        return userID;
    }

    public void setUserID(int userID) {
        this.userID = userID;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getAvatarPath() {
        return avatarPath;
    }

    public void setAvatarPath(String avatarPath) {
        this.avatarPath = avatarPath;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }
}
