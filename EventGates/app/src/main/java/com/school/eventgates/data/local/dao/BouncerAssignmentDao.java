package com.school.eventgates.data.local.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import com.school.eventgates.data.local.entity.BouncerAssignmentEntity;

import java.util.List;

@Dao
public interface BouncerAssignmentDao {
    @Query("SELECT * FROM bouncer_assignments")
    List<BouncerAssignmentEntity> getAll();

    @Query("SELECT * FROM bouncer_assignments WHERE eventId = :eventId")
    List<BouncerAssignmentEntity> getByEvent(String eventId);

    @Query("SELECT * FROM bouncer_assignments WHERE bouncerId = :bouncerId")
    List<BouncerAssignmentEntity> getByBouncer(String bouncerId);

    @Query("SELECT * FROM bouncer_assignments WHERE eventId = :eventId AND bouncerId = :bouncerId LIMIT 1")
    BouncerAssignmentEntity get(String eventId, String bouncerId);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insert(BouncerAssignmentEntity assignment);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertAll(List<BouncerAssignmentEntity> assignments);

    @Query("DELETE FROM bouncer_assignments")
    void deleteAll();

    @Query("DELETE FROM bouncer_assignments WHERE eventId = :eventId AND bouncerId = :bouncerId")
    void delete(String eventId, String bouncerId);

    @Query("DELETE FROM bouncer_assignments WHERE eventId = :eventId")
    void deleteByEvent(String eventId);
}
