package com.school.eventgates.data.local;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

import com.school.eventgates.data.local.dao.BouncerAssignmentDao;
import com.school.eventgates.data.local.dao.EventDao;
import com.school.eventgates.data.local.dao.RegistrationDao;
import com.school.eventgates.data.local.dao.UserDao;
import com.school.eventgates.data.local.entity.BouncerAssignmentEntity;
import com.school.eventgates.data.local.entity.EventEntity;
import com.school.eventgates.data.local.entity.RegistrationEntity;
import com.school.eventgates.data.local.entity.UserEntity;

@Database(
    entities = {
        UserEntity.class,
        EventEntity.class,
        RegistrationEntity.class,
        BouncerAssignmentEntity.class
    },
    version = 2,
    exportSchema = false
)
public abstract class EventGatesDatabase extends RoomDatabase {

    private static volatile EventGatesDatabase INSTANCE;

    public abstract UserDao userDao();
    public abstract EventDao eventDao();
    public abstract RegistrationDao registrationDao();
    public abstract BouncerAssignmentDao bouncerAssignmentDao();

    public static EventGatesDatabase getInstance(Context context) {
        if (INSTANCE == null) {
            synchronized (EventGatesDatabase.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(
                            context.getApplicationContext(),
                            EventGatesDatabase.class,
                            "eventgates.db"
                    ).fallbackToDestructiveMigration().allowMainThreadQueries().build();
                }
            }
        }
        return INSTANCE;
    }
}
