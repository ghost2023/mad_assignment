package com.school.eventgates.data.repository;

import android.content.Context;

import com.school.eventgates.data.local.EventGatesDatabase;
import com.school.eventgates.data.local.dao.RegistrationDao;
import com.school.eventgates.data.local.entity.RegistrationEntity;
import com.school.eventgates.data.remote.RetrofitClient;
import com.school.eventgates.data.remote.dto.RegistrationDto;
import com.school.eventgates.data.remote.dto.SyncDtos;
import com.school.eventgates.model.Registration;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Response;

public class RegistrationRepository {

    private final RegistrationDao registrationDao;

    public RegistrationRepository(Context context) {
        this.registrationDao = EventGatesDatabase.getInstance(context).registrationDao();
    }

    public List<Registration> getByEvent(String eventId) {
        return toDomain(registrationDao.getByEvent(eventId));
    }

    public List<Registration> getByUser(String userId) {
        return toDomain(registrationDao.getByUser(userId));
    }

    public Registration getByEventAndUser(String eventId, String userId) {
        RegistrationEntity entity = registrationDao.getByEventAndUser(eventId, userId);
        return entity == null ? null : toDomain(entity);
    }

    public boolean isRegistered(String eventId, String userId) {
        return registrationDao.getByEventAndUser(eventId, userId) != null;
    }

    public int getCountByEvent(String eventId) {
        return registrationDao.getCountByEvent(eventId);
    }

    public int getCheckedInCountByEvent(String eventId) {
        return registrationDao.getCheckedInCountByEvent(eventId);
    }

    public void register(String eventId, String userId) {
        if (!isRegistered(eventId, userId)) {
            String id = "r" + System.currentTimeMillis();
            RegistrationEntity entity = new RegistrationEntity(
                    id, eventId, userId, false,
                    System.currentTimeMillis(), System.currentTimeMillis()
            );
            entity.isDirty = true;
            registrationDao.insert(entity);
        }
    }

    public void cancelRegistration(String eventId, String userId) {
        RegistrationEntity entity = registrationDao.getByEventAndUser(eventId, userId);
        if (entity != null) {
            entity.isDeleted = true;
            entity.isDirty = true;
            entity.updatedAt = System.currentTimeMillis();
            registrationDao.update(entity);
        }
    }

    public void checkIn(String registrationId) {
        RegistrationEntity entity = registrationDao.getById(registrationId);
        if (entity != null) {
            entity.checkedIn = true;
            entity.isDirty = true;
            entity.updatedAt = System.currentTimeMillis();
            registrationDao.update(entity);
        }
    }

    public List<Registration> getAll() {
        return toDomain(registrationDao.getAll());
    }

    public List<Registration> getDirtyRegistrations() {
        return toDomain(registrationDao.getDirty());
    }

    public List<RegistrationDto> getDirtyRegistrationDtos() {
        List<RegistrationEntity> dirty = registrationDao.getDirty();
        List<RegistrationDto> dtos = new ArrayList<>();
        for (RegistrationEntity e : dirty) {
            dtos.add(new RegistrationDto(e.id, e.eventId, e.participantId,
                    e.checkedIn, e.registeredAt, e.updatedAt, e.isDeleted));
        }
        return dtos;
    }

    public void markClean(List<Registration> registrations) {
        for (Registration r : registrations) {
            RegistrationEntity entity = registrationDao.getById(r.getId());
            if (entity != null) {
                entity.isDirty = false;
                entity.lastSyncedAt = System.currentTimeMillis();
                registrationDao.update(entity);
            }
        }
    }

    public void replaceAllFromServer(List<RegistrationDto> dtos) {
        List<RegistrationEntity> entities = new ArrayList<>();
        long now = System.currentTimeMillis();
        for (RegistrationDto dto : dtos) {
            entities.add(new RegistrationEntity(
                    dto.getId(), dto.getEventId(), dto.getParticipantId(),
                    dto.isCheckedIn(), dto.getRegisteredAt(), dto.getUpdatedAt(),
                    now, false, dto.isDeleted()
            ));
        }
        registrationDao.insertAll(entities);
    }

    public boolean pullFromServer() {
        try {
            Response<SyncDtos.PullResponse> response =
                    RetrofitClient.getInstance().getSyncApi()
                            .pull(new Object()).execute();
            if (response.isSuccessful() && response.body() != null) {
                replaceAllFromServer(response.body().getRegistrations());
                return true;
            }
        } catch (Exception ignored) {}
        return false;
    }

    private Registration toDomain(RegistrationEntity entity) {
        Registration r = new Registration(entity.id, entity.eventId, entity.participantId);
        r.setCheckedIn(entity.checkedIn);
        r.setRegisteredAt(entity.registeredAt);
        return r;
    }

    private List<Registration> toDomain(List<RegistrationEntity> entities) {
        List<Registration> list = new ArrayList<>();
        for (RegistrationEntity e : entities) {
            list.add(toDomain(e));
        }
        return list;
    }
}
