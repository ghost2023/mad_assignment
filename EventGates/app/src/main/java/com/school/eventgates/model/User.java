package com.school.eventgates.model;

public class User {
    public enum Role {
        PARTICIPANT,
        ORGANIZER,
        BOUNCER
    }

    private String id;
    private String username;
    private String password;
    private Role role;
    private String email;
    private String displayName;

    public User(String id, String username, String password, Role role) {
        this.id = id;
        this.username = username;
        this.password = password;
        this.role = role;
        this.displayName = toDisplayName(username);
        this.email = username + "@eventgates.test";
    }

    public String getId() { return id; }
    public String getUsername() { return username; }
    public String getPassword() { return password; }
    public Role getRole() { return role; }
    public String getEmail() { return email; }
    public String getDisplayName() { return displayName; }

    public void setEmail(String email) { this.email = email; }
    public void setDisplayName(String displayName) { this.displayName = displayName; }

    private String toDisplayName(String value) {
        if (value == null || value.isEmpty()) return "EventGates User";
        return value.substring(0, 1).toUpperCase() + value.substring(1);
    }
}
