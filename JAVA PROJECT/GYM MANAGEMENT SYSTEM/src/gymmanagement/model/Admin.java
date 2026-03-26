package gymmanagement.model;

import java.time.LocalDateTime;

public class Admin {
    private final String username;
    private final String passwordHash;
    private final String accessCode;
    private final String role;
    private int loginAttempts;
    private LocalDateTime lockedUntil;

    public Admin(String username, String passwordHash, String accessCode, String role) {
        this.username = username;
        this.passwordHash = passwordHash;
        this.accessCode = accessCode;
        this.role = role;
    }

    public String getUsername() {
        return username;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public String getAccessCode() {
        return accessCode;
    }

    public String getRole() {
        return role;
    }

    public int getLoginAttempts() {
        return loginAttempts;
    }

    public void setLoginAttempts(int loginAttempts) {
        this.loginAttempts = loginAttempts;
    }

    public LocalDateTime getLockedUntil() {
        return lockedUntil;
    }

    public void setLockedUntil(LocalDateTime lockedUntil) {
        this.lockedUntil = lockedUntil;
    }
}
