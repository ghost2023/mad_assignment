package com.school.eventgates.data.local.entity;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.PrimaryKey;

@Entity(tableName = "events")
public class EventEntity {
    @PrimaryKey
    @NonNull
    public String id;

    public String title;
    public String description;
    public String date;
    public String location;
    public double ticketPrice;
    public String organizerId;
    public long updatedAt;
    public long lastSyncedAt;
    public boolean isDirty;
    public boolean isDeleted;

    @Ignore
    public EventEntity(@NonNull String id, String title, String description,
                       String date, String location, double ticketPrice,
                       String organizerId, long lastSyncedAt) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.date = date;
        this.location = location;
        this.ticketPrice = ticketPrice;
        this.organizerId = organizerId;
        this.updatedAt = lastSyncedAt;
        this.lastSyncedAt = lastSyncedAt;
        this.isDirty = false;
        this.isDeleted = false;
    }

    public EventEntity(@NonNull String id, String title, String description,
                       String date, String location, double ticketPrice,
                       String organizerId, long updatedAt, long lastSyncedAt,
                       boolean isDirty, boolean isDeleted) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.date = date;
        this.location = location;
        this.ticketPrice = ticketPrice;
        this.organizerId = organizerId;
        this.updatedAt = updatedAt;
        this.lastSyncedAt = lastSyncedAt;
        this.isDirty = isDirty;
        this.isDeleted = isDeleted;
    }
}
