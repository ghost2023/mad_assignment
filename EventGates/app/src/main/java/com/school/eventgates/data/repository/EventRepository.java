package com.school.eventgates.data.repository;

import android.content.Context;

import com.school.eventgates.data.local.EventGatesDatabase;
import com.school.eventgates.data.local.dao.EventDao;
import com.school.eventgates.data.local.entity.EventEntity;
import com.school.eventgates.data.remote.RetrofitClient;
import com.school.eventgates.data.remote.dto.EventDto;
import com.school.eventgates.model.Event;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Response;

public class EventRepository {

    private final EventDao eventDao;

    public EventRepository(Context context) {
        this.eventDao = EventGatesDatabase.getInstance(context).eventDao();
    }

    public List<Event> getAllEvents() {
        return toDomain(eventDao.getAll());
    }

    public Event getEventById(String eventId) {
        EventEntity entity = eventDao.getById(eventId);
        return entity == null ? null : toDomain(entity);
    }

    public List<Event> getEventsForOrganizer(String organizerId) {
        return toDomain(eventDao.getByOrganizer(organizerId));
    }

    public List<Event> searchEvents(String query) {
        if (query == null || query.isEmpty()) {
            return toDomain(eventDao.getAll());
        }
        return toDomain(eventDao.search(query));
    }

    public void insertEvent(Event event) {
        EventEntity entity = toEntity(event, true);
        entity.isDirty = true;
        eventDao.insert(entity);
    }

    public void updateEvent(Event event) {
        EventEntity entity = toEntity(event, true);
        entity.isDirty = true;
        eventDao.update(entity);
    }

    public void deleteEvent(String eventId) {
        EventEntity entity = eventDao.getById(eventId);
        if (entity != null) {
            entity.isDeleted = true;
            entity.isDirty = true;
            entity.updatedAt = System.currentTimeMillis();
            eventDao.update(entity);
        }
    }

    public int getEventCount() {
        return eventDao.getCount();
    }

    public List<Event> getDirtyEvents() {
        return toDomain(eventDao.getDirty());
    }

    public List<EventDto> getDirtyEventDtos() {
        List<EventEntity> dirty = eventDao.getDirty();
        List<EventDto> dtos = new ArrayList<>();
        for (EventEntity e : dirty) {
            dtos.add(new EventDto(e.id, e.title, e.description, e.date,
                    e.location, e.ticketPrice, e.organizerId,
                    e.updatedAt, e.isDeleted));
        }
        return dtos;
    }

    public void markClean(List<Event> events) {
        for (Event e : events) {
            EventEntity entity = eventDao.getById(e.getId());
            if (entity != null) {
                entity.isDirty = false;
                entity.lastSyncedAt = System.currentTimeMillis();
                eventDao.update(entity);
            }
        }
    }

    public void replaceAllFromServer(List<EventDto> dtos) {
        List<EventEntity> entities = new ArrayList<>();
        long now = System.currentTimeMillis();
        for (EventDto dto : dtos) {
            entities.add(new EventEntity(
                    dto.getId(), dto.getTitle(), dto.getDescription(),
                    dto.getDate(), dto.getLocation(), dto.getTicketPrice(),
                    dto.getOrganizerId(), dto.getUpdatedAt(), now,
                    false, dto.isDeleted()
            ));
        }
        eventDao.insertAll(entities);
    }

    public boolean pullFromServer() {
        try {
            Response<com.school.eventgates.data.remote.dto.SyncDtos.PullResponse> response =
                    RetrofitClient.getInstance().getSyncApi()
                            .pull(new Object()).execute();
            if (response.isSuccessful() && response.body() != null) {
                replaceAllFromServer(response.body().getEvents());
                return true;
            }
        } catch (Exception ignored) {}
        return false;
    }

    private Event toDomain(EventEntity entity) {
        return new Event(entity.id, entity.title, entity.description,
                entity.date, entity.location, entity.ticketPrice, entity.organizerId);
    }

    private List<Event> toDomain(List<EventEntity> entities) {
        List<Event> list = new ArrayList<>();
        for (EventEntity e : entities) {
            list.add(toDomain(e));
        }
        return list;
    }

    private EventEntity toEntity(Event event, boolean setTimestamps) {
        long now = setTimestamps ? System.currentTimeMillis() : 0;
        return new EventEntity(
                event.getId(), event.getTitle(), event.getDescription(),
                event.getDate(), event.getLocation(), event.getTicketPrice(),
                event.getOrganizerId(), now, now, false, false
        );
    }
}
