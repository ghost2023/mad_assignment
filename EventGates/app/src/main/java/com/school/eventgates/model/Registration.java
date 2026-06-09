package com.school.eventgates.model;

public class Registration {
    private String id;
    private String eventId;
    private String participantId;
    private boolean checkedIn;
    private long registeredAt;

    public Registration(String id, String eventId, String participantId) {
        this.id = id;
        this.eventId = eventId;
        this.participantId = participantId;
        this.checkedIn = false;
        this.registeredAt = System.currentTimeMillis();
    }

    public String getId() { return id; }
    public String getEventId() { return eventId; }
    public String getParticipantId() { return participantId; }
    public boolean isCheckedIn() { return checkedIn; }
    public void setCheckedIn(boolean checkedIn) { this.checkedIn = checkedIn; }
    public long getRegisteredAt() { return registeredAt; }
    public void setRegisteredAt(long registeredAt) { this.registeredAt = registeredAt; }
}
