package hotel.model;

import java.io.Serializable;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

/**
 * Represents a system user (Admin or Customer login account).
 */
public class User implements Serializable {
    private static final long serialVersionUID = 1L;

    public enum Role { ADMIN, CUSTOMER }

    private final String username;
    private String passwordHash;
    private final Role role;
    private boolean active;
    private String linkedCustomerId; // for CUSTOMER role

    public User(String username, String password, Role role) {
        this.username  = username;
        this.passwordHash = hash(password);
        this.role      = role;
        this.active    = true;
    }

    public boolean authenticate(String password) {
        return active && passwordHash.equals(hash(password));
    }

    public void changePassword(String oldPassword, String newPassword) {
        if (!authenticate(oldPassword))
            throw new SecurityException("Current password is incorrect.");
        if (newPassword == null || newPassword.length() < 6)
            throw new IllegalArgumentException("New password must be at least 6 characters.");
        this.passwordHash = hash(newPassword);
    }

    private String hash(String input) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] digest = md.digest(input.getBytes());
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("SHA-256 not available", e);
        }
    }

    public String getUsername()          { return username; }
    public Role getRole()                { return role; }
    public boolean isActive()            { return active; }
    public String getLinkedCustomerId()  { return linkedCustomerId; }
    public void setLinkedCustomerId(String id) { this.linkedCustomerId = id; }
    public void setActive(boolean active){ this.active = active; }

    @Override
    public String toString() {
        return String.format("[%s] %s (%s)", role, username, active ? "Active" : "Inactive");
    }
}
