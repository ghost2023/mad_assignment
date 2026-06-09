package com.school.eventgates.model;

public class Event {
    private String id;
    private String title;
    private String description;
    private String date;
    private String location;
    private double ticketPrice;
    private String organizerId;

    public Event(String id, String title, String description, String date, String location, double ticketPrice, String organizerId) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.date = date;
        this.location = location;
        this.ticketPrice = ticketPrice;
        this.organizerId = organizerId;
    }

    public String getId() { return id; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public String getDate() { return date; }
    public String getLocation() { return location; }
    public double getTicketPrice() { return ticketPrice; }
    public String getOrganizerId() { return organizerId; }

    public void setTitle(String title) { this.title = title; }
    public void setDescription(String description) { this.description = description; }
    public void setDate(String date) { this.date = date; }
    public void setLocation(String location) { this.location = location; }
    public void setTicketPrice(double ticketPrice) { this.ticketPrice = ticketPrice; }
}
