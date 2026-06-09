package com.school.eventgates.data.repository;

import android.content.Context;

import com.school.eventgates.data.local.EventGatesDatabase;
import com.school.eventgates.data.local.dao.BouncerAssignmentDao;
import com.school.eventgates.data.local.entity.BouncerAssignmentEntity;
import com.school.eventgates.model.User;

import java.util.ArrayList;
import java.util.List;

/**
 * Repository for bouncer-to-event assignments.
 * Handles assign/unassign operations from Room.
 */
public class BouncerRepository {

    private final BouncerAssignmentDao assignmentDao;
    private final AuthRepository authRepository;

    public BouncerRepository(Context context) {
        this.assignmentDao = EventGatesDatabase.getInstance(context).bouncerAssignmentDao();
        this.authRepository = new AuthRepository(context);
    }

    public void assign(String eventId, String bouncerId) {
        if (!isAssigned(eventId, bouncerId)) {
            assignmentDao.insert(new BouncerAssignmentEntity(
                    eventId, bouncerId, System.currentTimeMillis()
            ));
        }
    }

    public void unassign(String eventId, String bouncerId) {
        assignmentDao.delete(eventId, bouncerId);
    }

    public boolean isAssigned(String eventId, String bouncerId) {
        return assignmentDao.get(eventId, bouncerId) != null;
    }

    public List<User> getBouncersForEvent(String eventId) {
        List<BouncerAssignmentEntity> assignments = assignmentDao.getByEvent(eventId);
        List<User> result = new ArrayList<>();
        for (BouncerAssignmentEntity a : assignments) {
            User user = authRepository.getUserById(a.bouncerId);
            if (user != null) result.add(user);
        }
        return result;
    }

    public List<String> getEventIdsForBouncer(String bouncerId) {
        List<BouncerAssignmentEntity> assignments = assignmentDao.getByBouncer(bouncerId);
        List<String> eventIds = new ArrayList<>();
        for (BouncerAssignmentEntity a : assignments) {
            eventIds.add(a.eventId);
        }
        return eventIds;
    }

    public void deleteByEvent(String eventId) {
        assignmentDao.deleteByEvent(eventId);
    }
}
