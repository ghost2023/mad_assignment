package com.school.eventgates.data;

import android.content.Context;

import com.school.eventgates.model.Event;
import com.school.eventgates.model.Registration;
import com.school.eventgates.model.User;
import com.school.eventgates.data.repository.EventRepository;
import com.school.eventgates.data.repository.RegistrationRepository;
import com.school.eventgates.data.repository.AuthRepository;
import com.school.eventgates.data.repository.BouncerRepository;

import java.util.ArrayList;
import java.util.List;

public class FakeDataSource {
    private static FakeDataSource instance;

    private EventRepository eventRepo;
    private RegistrationRepository registrationRepo;
    private AuthRepository authRepo;
    private BouncerRepository bouncerRepo;

    private FakeDataSource() { }

    public static synchronized FakeDataSource getInstance() {
        if (instance == null) {
            instance = new FakeDataSource();
        }
        return instance;
    }

    public void init(Context context) {
        SeedData.seedIfNeeded(context);
        eventRepo = new EventRepository(context);
        registrationRepo = new RegistrationRepository(context);
        authRepo = new AuthRepository(context);
        bouncerRepo = new BouncerRepository(context);
    }

    public EventRepository getEventRepo() { return eventRepo; }
    public RegistrationRepository getRegistrationRepo() { return registrationRepo; }
    public AuthRepository getAuthRepo() { return authRepo; }
    public BouncerRepository getBouncerRepo() { return bouncerRepo; }

    // --- Auth ---

    public User login(String username, String password) {
        return null;
    }

    public User getCurrentUser() { return authRepo.getCurrentUser(); }
    public void setCurrentUser(User user) { authRepo.setCurrentUser(user); }
    public void logout() { authRepo.logout(); }

    // --- Events ---

    public List<Event> getEvents() { return eventRepo.getAllEvents(); }
    public Event getEventById(String eventId) { return eventRepo.getEventById(eventId); }
    public List<Event> getEventsForOrganizer(String organizerId) { return eventRepo.getEventsForOrganizer(organizerId); }
    public List<Event> searchEvents(String query) { return eventRepo.searchEvents(query); }
    public void addEvent(Event event) { eventRepo.insertEvent(event); }
    public void updateEvent(Event event) { eventRepo.updateEvent(event); }
    public void deleteEvent(String eventId) {
        eventRepo.deleteEvent(eventId);
        List<Registration> regs = registrationRepo.getByEvent(eventId);
        for (Registration r : regs) {
            registrationRepo.cancelRegistration(eventId, r.getParticipantId());
        }
        bouncerRepo.deleteByEvent(eventId);
    }

    // --- Registrations ---

    public void registerForEvent(String eventId, String userId) { registrationRepo.register(eventId, userId); }
    public void cancelRegistration(String eventId, String userId) { registrationRepo.cancelRegistration(eventId, userId); }
    public boolean isRegistered(String eventId, String userId) { return registrationRepo.isRegistered(eventId, userId); }
    public void checkInRegistration(String registrationId) { registrationRepo.checkIn(registrationId); }

    // --- User management ---

    public void addUser(User user) {
        List<User> list = new ArrayList<>();
        list.add(user);
        authRepo.insertAll(list);
    }
    public List<Registration> getRegistrations() { return registrationRepo.getAll(); }
    public List<Registration> getRegistrationsForEvent(String eventId) { return registrationRepo.getByEvent(eventId); }
    public List<Registration> getRegistrationsForUser(String userId) { return registrationRepo.getByUser(userId); }

    // --- Users ---

    public User getUserById(String userId) { return authRepo.getUserById(userId); }
    public List<User> getUsers() {
        return authRepo.getAllUsers();
    }
    public List<User> getBouncers() { return authRepo.getBouncers(); }

    // --- Bouncer assignments ---

    public void assignBouncer(String eventId, String bouncerId) { bouncerRepo.assign(eventId, bouncerId); }
    public void unassignBouncer(String eventId, String bouncerId) { bouncerRepo.unassign(eventId, bouncerId); }
    public boolean isBouncerAssigned(String eventId, String bouncerId) { return bouncerRepo.isAssigned(eventId, bouncerId); }
    public List<User> getBouncersForEvent(String eventId) { return bouncerRepo.getBouncersForEvent(eventId); }

    public List<Event> getEventsForBouncer(String bouncerId) {
        List<String> eventIds = bouncerRepo.getEventIdsForBouncer(bouncerId);
        List<Event> events = new ArrayList<>();
        for (String id : eventIds) {
            Event e = eventRepo.getEventById(id);
            if (e != null) events.add(e);
        }
        return events;
    }
}
