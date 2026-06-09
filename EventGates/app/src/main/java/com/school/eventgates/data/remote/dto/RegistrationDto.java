package com.school.eventgates.data.remote.dto;

public class RegistrationDto {
    private String id;
    private String eventId;
    private String participantId;
    private boolean checkedIn;
    private long registeredAt;
    private long updatedAt;
    private boolean deleted;

    public RegistrationDto() {}

    public RegistrationDto(String id, String eventId, String participantId,
                           boolean checkedIn, long registeredAt,
                           long updatedAt, boolean deleted) {
        this.id = id;
        this.eventId = eventId;
        this.participantId = participantId;
        this.checkedIn = checkedIn;
        this.registeredAt = registeredAt;
        this.updatedAt = updatedAt;
        this.deleted = deleted;
    }

    public String getId() { return id; }
    public String getEventId() { return eventId; }
    public String getParticipantId() { return participantId; }
    public boolean isCheckedIn() { return checkedIn; }
    public long getRegisteredAt() { return registeredAt; }
    public long getUpdatedAt() { return updatedAt; }
    public boolean isDeleted() { return deleted; }
}
