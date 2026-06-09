package com.school.eventgates.data.remote.dto;

public class SignupRequest {
    private String username;
    private String password;
    private String email;
    private String displayName;
    private String role;

    public SignupRequest() {}

    public SignupRequest(String username, String password, String email,
                         String displayName, String role) {
        this.username = username;
        this.password = password;
        this.email = email;
        this.displayName = displayName;
        this.role = role;
    }

    public String getUsername() { return username; }
    public String getPassword() { return password; }
    public String getEmail() { return email; }
    public String getDisplayName() { return displayName; }
    public String getRole() { return role; }
}
