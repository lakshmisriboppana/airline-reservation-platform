package model;

public class User {
    public enum Role { USER, ADMIN }

    private final String username;
    private String password; // plain in-memory demo store; not for production
    private final Role role;

    public User(String username, String password, Role role) {
        this.username = username;
        this.password = password;
        this.role = role;
    }

    public String getUsername() { return username; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public Role getRole() { return role; }
}
