public class User {

    public static final int MAX_FAILED = 3;   

    private final String username;
    private final String role;
    private String salt;
    private long passwordHash;
    private int failedAttempts;
    private boolean locked;
    private boolean mustChangePassword;

    public User(String username, String role, String password, boolean mustChangePassword) {
        this.username = username;
        this.role = role;
        this.salt = Security.newSalt();
        this.passwordHash = Security.hash(salt, password);
        this.failedAttempts = 0;
        this.locked = false;
        this.mustChangePassword = mustChangePassword;
    }

    public String getUsername() { return username; }
    public String getRole() { return role; }
    public boolean isLocked() { return locked; }
    public boolean mustChangePassword() { return mustChangePassword; }
    public int getFailedAttempts() { return failedAttempts; }

    public boolean checkPassword(String password) {
        return Security.hash(salt, password) == passwordHash;
    }

    public boolean registerFailure(boolean canLock) {
        failedAttempts++;
        if (canLock && failedAttempts >= MAX_FAILED && !locked) {
            locked = true;
            return true;
        }
        return false;
    }

    public void resetFailures() {
        failedAttempts = 0;
    }

    public void unlock() {
        locked = false;
        failedAttempts = 0;
    }

    public void setPassword(String newPassword) {
        this.salt = Security.newSalt();
        this.passwordHash = Security.hash(salt, newPassword);
        this.mustChangePassword = false;
    }

    public String toString() {
        String state = "active";
        if (locked) {
            state = "LOCKED";
        }
        return Format.pad(username, 20) + " " + Format.pad(role, 6) + " " + state;
    }
}
