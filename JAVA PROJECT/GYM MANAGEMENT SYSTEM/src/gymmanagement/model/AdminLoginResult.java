package gymmanagement.model;

public class AdminLoginResult {
    private final boolean success;
    private final String message;
    private final long secondsRemaining;
    private final Admin admin;

    public AdminLoginResult(boolean success, String message, long secondsRemaining, Admin admin) {
        this.success = success;
        this.message = message;
        this.secondsRemaining = secondsRemaining;
        this.admin = admin;
    }

    public boolean isSuccess() {
        return success;
    }

    public String getMessage() {
        return message;
    }

    public long getSecondsRemaining() {
        return secondsRemaining;
    }

    public Admin getAdmin() {
        return admin;
    }
}
