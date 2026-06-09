package com.school.eventgates.data.remote.dto;

public class BouncerAssignmentDto {
    private String eventId;
    private String bouncerId;

    public BouncerAssignmentDto() {}

    public BouncerAssignmentDto(String eventId, String bouncerId) {
        this.eventId = eventId;
        this.bouncerId = bouncerId;
    }

    public String getEventId() { return eventId; }
    public String getBouncerId() { return bouncerId; }
}
