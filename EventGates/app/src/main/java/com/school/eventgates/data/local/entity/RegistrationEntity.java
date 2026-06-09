package com.school.eventgates.data.local.entity;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.PrimaryKey;

@Entity(tableName = "registrations")
public class RegistrationEntity {
    @PrimaryKey
    @NonNull
    public String id;

    public String eventId;
    public String participantId;
    public boolean checkedIn;
    public long registeredAt;
    public long updatedAt;
    public long lastSyncedAt;
    public boolean isDirty;
    public boolean isDeleted;

    @Ignore
    public RegistrationEntity(@NonNull String id, String eventId, String participantId,
                              boolean checkedIn, long registeredAt, long lastSyncedAt) {
        this.id = id;
        this.eventId = eventId;
        this.participantId = participantId;
        this.checkedIn = checkedIn;
        this.registeredAt = registeredAt;
        this.updatedAt = lastSyncedAt;
        this.lastSyncedAt = lastSyncedAt;
        this.isDirty = false;
        this.isDeleted = false;
    }

    public RegistrationEntity(@NonNull String id, String eventId, String participantId,
                              boolean checkedIn, long registeredAt, long updatedAt,
                              long lastSyncedAt, boolean isDirty, boolean isDeleted) {
        this.id = id;
        this.eventId = eventId;
        this.participantId = participantId;
        this.checkedIn = checkedIn;
        this.registeredAt = registeredAt;
        this.updatedAt = updatedAt;
        this.lastSyncedAt = lastSyncedAt;
        this.isDirty = isDirty;
        this.isDeleted = isDeleted;
    }
}
