package com.school.eventgates.data.local.entity;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.PrimaryKey;

@Entity(tableName = "users")
public class UserEntity {
    @PrimaryKey
    @NonNull
    public String id;

    public String username;
    public String password;
    public String role;
    public String email;
    public String displayName;
    public String token;
    public long lastSyncedAt;

    @Ignore
    public UserEntity(@NonNull String id, String username, String password,
                      String role, String email, String displayName, long lastSyncedAt) {
        this.id = id;
        this.username = username;
        this.password = password;
        this.role = role;
        this.email = email;
        this.displayName = displayName;
        this.token = null;
        this.lastSyncedAt = lastSyncedAt;
    }

    public UserEntity(@NonNull String id, String username, String password,
                      String role, String email, String displayName,
                      String token, long lastSyncedAt) {
        this.id = id;
        this.username = username;
        this.password = password;
        this.role = role;
        this.email = email;
        this.displayName = displayName;
        this.token = token;
        this.lastSyncedAt = lastSyncedAt;
    }
}
