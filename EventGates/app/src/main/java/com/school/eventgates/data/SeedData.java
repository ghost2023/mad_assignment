package com.school.eventgates.data;

import android.content.Context;

import com.school.eventgates.data.local.EventGatesDatabase;
import com.school.eventgates.data.local.dao.BouncerAssignmentDao;
import com.school.eventgates.data.local.dao.EventDao;
import com.school.eventgates.data.local.dao.RegistrationDao;
import com.school.eventgates.data.local.dao.UserDao;
import com.school.eventgates.data.local.entity.BouncerAssignmentEntity;
import com.school.eventgates.data.local.entity.EventEntity;
import com.school.eventgates.data.local.entity.RegistrationEntity;
import com.school.eventgates.data.local.entity.UserEntity;
import com.school.eventgates.model.User;

import java.util.ArrayList;
import java.util.List;

/**
 * Seeds Room with demo data on first launch.
 * Called once from LoginActivity or Application class.
 */
public class SeedData {

    public static void seedIfNeeded(Context context) {
        EventGatesDatabase db = EventGatesDatabase.getInstance(context);
        UserDao userDao = db.userDao();
        EventDao eventDao = db.eventDao();
        RegistrationDao regDao = db.registrationDao();
        BouncerAssignmentDao assignDao = db.bouncerAssignmentDao();

        if (userDao.getAll().size() > 0) return; // already seeded

        long now = System.currentTimeMillis();

        // --- Users (matching backend seed IDs) ---
        List<UserEntity> users = new ArrayList<>();
        users.add(new UserEntity("u1", "organizer", "pass", "ORGANIZER",
                "organizer@eventgates.test", "Nora Organizer", now));
        users.add(new UserEntity("u2", "participant", "pass", "PARTICIPANT",
                "participant@eventgates.test", "Pat Participant", now));
        users.add(new UserEntity("u3", "bouncer", "pass", "BOUNCER",
                "bouncer@eventgates.test", "Ben Bouncer", now));
        userDao.insertAll(users);

        // --- Events (matching backend seed events, organizer = u1) ---
        List<EventEntity> events = new ArrayList<>();
        events.add(new EventEntity("e1", "Spring Music Fest",
                "Annual spring music festival with live bands",
                "2026-06-15", "Main Auditorium", 25, "u1", now));
        events.add(new EventEntity("e2", "Art Gallery Night",
                "Student art exhibition and networking",
                "2026-06-20", "Arts Building", 10, "u1", now));
        events.add(new EventEntity("e3", "Tech Hackathon",
                "24-hour coding competition",
                "2026-07-01", "CS Building", 0, "u1", now));
        events.add(new EventEntity("e4", "Movie Night Under the Stars",
                "Outdoor movie screening",
                "2026-07-10", "Campus Lawn", 5, "u1", now));
        eventDao.insertAll(events);

        // --- Registrations ---
        List<RegistrationEntity> registrations = new ArrayList<>();
        registrations.add(new RegistrationEntity("r1", "e1", "u2", false, now, now));
        regDao.insertAll(registrations);

        // --- Bouncer assignments ---
        assignDao.insert(new BouncerAssignmentEntity("e1", "u3", now));
    }
}
