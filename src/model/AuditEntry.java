package model;

import java.time.LocalDateTime;

public class AuditEntry {
    private final int id;
    private final String adminUsername;
    private final String action;
    private final LocalDateTime timestamp;

    public AuditEntry(int id, String adminUsername, String action) {
        this.id = id;
        this.adminUsername = adminUsername;
        this.action = action;
        this.timestamp = LocalDateTime.now();
    }

    public int getId() { return id; }
    public String getAdminUsername() { return adminUsername; }
    public String getAction() { return action; }
    public LocalDateTime getTimestamp() { return timestamp; }
}
