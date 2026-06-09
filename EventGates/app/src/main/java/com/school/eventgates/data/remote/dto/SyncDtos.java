package com.school.eventgates.data.remote.dto;

import java.util.List;

public class SyncDtos {
    public static class PullResponse {
        private long serverTime;
        private List<EventDto> events;
        private List<RegistrationDto> registrations;
        private List<BouncerAssignmentDto> bouncerAssignments;

        public PullResponse() {}

        public long getServerTime() { return serverTime; }
        public List<EventDto> getEvents() { return events; }
        public List<RegistrationDto> getRegistrations() { return registrations; }
        public List<BouncerAssignmentDto> getBouncerAssignments() { return bouncerAssignments; }
    }

    public static class PushRequest {
        private long clientTime;
        private List<EventDto> events;
        private List<RegistrationDto> registrations;
        private List<BouncerAssignmentDto> bouncerAssignments;

        public PushRequest() {}

        public PushRequest(long clientTime, List<EventDto> events,
                           List<RegistrationDto> registrations,
                           List<BouncerAssignmentDto> bouncerAssignments) {
            this.clientTime = clientTime;
            this.events = events;
            this.registrations = registrations;
            this.bouncerAssignments = bouncerAssignments;
        }

        public long getClientTime() { return clientTime; }
        public List<EventDto> getEvents() { return events; }
        public List<RegistrationDto> getRegistrations() { return registrations; }
        public List<BouncerAssignmentDto> getBouncerAssignments() { return bouncerAssignments; }
    }

    public static class PushResponse {
        private long serverTime;
        private List<EventDto> events;
        private List<RegistrationDto> registrations;
        private List<BouncerAssignmentDto> bouncerAssignments;

        public PushResponse() {}

        public long getServerTime() { return serverTime; }
        public List<EventDto> getEvents() { return events; }
        public List<RegistrationDto> getRegistrations() { return registrations; }
        public List<BouncerAssignmentDto> getBouncerAssignments() { return bouncerAssignments; }
    }
}
