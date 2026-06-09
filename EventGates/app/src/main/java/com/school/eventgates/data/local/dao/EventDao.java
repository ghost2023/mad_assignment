package com.school.eventgates.data.local.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import com.school.eventgates.data.local.entity.EventEntity;

import java.util.List;

@Dao
public interface EventDao {
    @Query("SELECT * FROM events WHERE isDeleted = 0 ORDER BY date ASC")
    List<EventEntity> getAll();

    @Query("SELECT * FROM events WHERE id = :eventId AND isDeleted = 0 LIMIT 1")
    EventEntity getById(String eventId);

    @Query("SELECT * FROM events WHERE organizerId = :organizerId AND isDeleted = 0 ORDER BY date ASC")
    List<EventEntity> getByOrganizer(String organizerId);

    @Query("SELECT * FROM events WHERE isDeleted = 0 AND (title LIKE '%' || :query || '%' OR location LIKE '%' || :query || '%')")
    List<EventEntity> search(String query);

    @Query("SELECT * FROM events WHERE isDirty = 1")
    List<EventEntity> getDirty();

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertAll(List<EventEntity> events);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insert(EventEntity event);

    @Update
    void update(EventEntity event);

    @Query("DELETE FROM events WHERE id = :eventId")
    void deleteById(String eventId);

    @Query("SELECT COUNT(*) FROM events WHERE isDeleted = 0")
    int getCount();
}
