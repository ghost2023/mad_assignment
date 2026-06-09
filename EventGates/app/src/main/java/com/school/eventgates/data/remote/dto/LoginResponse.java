package com.school.eventgates.data.remote.dto;

/**
 * DTO for login responses from the backend API.
 */
public class LoginResponse {
    private String id;
    private String username;
    private String role;
    private String email;
    private String displayName;
    private String token;

    public LoginResponse() {}

    public LoginResponse(String id, String username, String role,
                         String email, String displayName, String token) {
        this.id = id;
        this.username = username;
        this.role = role;
        this.email = email;
        this.displayName = displayName;
        this.token = token;
    }

    public String getId() { return id; }
    public String getUsername() { return username; }
    public String getRole() { return role; }
    public String getEmail() { return email; }
    public String getDisplayName() { return displayName; }
    public String getToken() { return token; }
}
