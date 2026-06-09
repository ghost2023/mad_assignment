package com.school.eventgates.data.local.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import com.school.eventgates.data.local.entity.RegistrationEntity;

import java.util.List;

@Dao
public interface RegistrationDao {
    @Query("SELECT * FROM registrations WHERE isDeleted = 0")
    List<RegistrationEntity> getAll();

    @Query("SELECT * FROM registrations WHERE eventId = :eventId AND isDeleted = 0")
    List<RegistrationEntity> getByEvent(String eventId);

    @Query("SELECT * FROM registrations WHERE participantId = :userId AND isDeleted = 0")
    List<RegistrationEntity> getByUser(String userId);

    @Query("SELECT * FROM registrations WHERE eventId = :eventId AND participantId = :userId AND isDeleted = 0 LIMIT 1")
    RegistrationEntity getByEventAndUser(String eventId, String userId);

    @Query("SELECT * FROM registrations WHERE id = :id AND isDeleted = 0 LIMIT 1")
    RegistrationEntity getById(String id);

    @Query("SELECT * FROM registrations WHERE isDirty = 1")
    List<RegistrationEntity> getDirty();

    @Query("SELECT COUNT(*) FROM registrations WHERE eventId = :eventId AND isDeleted = 0")
    int getCountByEvent(String eventId);

    @Query("SELECT COUNT(*) FROM registrations WHERE eventId = :eventId AND checkedIn = 1 AND isDeleted = 0")
    int getCheckedInCountByEvent(String eventId);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertAll(List<RegistrationEntity> registrations);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insert(RegistrationEntity registration);

    @Update
    void update(RegistrationEntity registration);

    @Query("DELETE FROM registrations WHERE eventId = :eventId")
    void deleteByEvent(String eventId);

    @Query("DELETE FROM registrations WHERE eventId = :eventId AND participantId = :userId")
    void deleteByEventAndUser(String eventId, String userId);
}
