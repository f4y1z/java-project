package gymmanagement.model;

import java.time.LocalDateTime;

public class AdminLoginLogEntry {
    private final String username;
    private final String status;
    private final LocalDateTime attemptedAt;

    public AdminLoginLogEntry(String username, String status, LocalDateTime attemptedAt) {
        this.username = username;
        this.status = status;
        this.attemptedAt = attemptedAt;
    }

    public String getUsername() {
        return username;
    }

    public String getStatus() {
        return status;
    }

    public LocalDateTime getAttemptedAt() {
        return attemptedAt;
    }
}
