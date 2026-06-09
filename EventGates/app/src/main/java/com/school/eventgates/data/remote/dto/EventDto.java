package com.school.eventgates.data.remote.dto;

public class EventDto {
    private String id;
    private String title;
    private String description;
    private String date;
    private String location;
    private double ticketPrice;
    private String organizerId;
    private long updatedAt;
    private boolean deleted;

    public EventDto() {}

    public EventDto(String id, String title, String description, String date,
                    String location, double ticketPrice, String organizerId,
                    long updatedAt, boolean deleted) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.date = date;
        this.location = location;
        this.ticketPrice = ticketPrice;
        this.organizerId = organizerId;
        this.updatedAt = updatedAt;
        this.deleted = deleted;
    }

    public String getId() { return id; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public String getDate() { return date; }
    public String getLocation() { return location; }
    public double getTicketPrice() { return ticketPrice; }
    public String getOrganizerId() { return organizerId; }
    public long getUpdatedAt() { return updatedAt; }
    public boolean isDeleted() { return deleted; }
}
