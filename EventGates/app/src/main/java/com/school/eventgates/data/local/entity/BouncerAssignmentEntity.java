package com.school.eventgates.data.local.entity;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "bouncer_assignments")
public class BouncerAssignmentEntity {
    @PrimaryKey(autoGenerate = true)
    public int autoId;

    @NonNull
    public String eventId;

    @NonNull
    public String bouncerId;

    public long lastSyncedAt;

    public BouncerAssignmentEntity(@NonNull String eventId, @NonNull String bouncerId, long lastSyncedAt) {
        this.eventId = eventId;
        this.bouncerId = bouncerId;
        this.lastSyncedAt = lastSyncedAt;
    }
}
