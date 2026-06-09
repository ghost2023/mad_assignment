package com.school.eventgates.data.local.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import com.school.eventgates.data.local.entity.UserEntity;

import java.util.List;

@Dao
public interface UserDao {
    @Query("SELECT * FROM users")
    List<UserEntity> getAll();

    @Query("SELECT * FROM users WHERE id = :userId LIMIT 1")
    UserEntity getById(String userId);

    @Query("SELECT * FROM users WHERE username = :username AND password = :password LIMIT 1")
    UserEntity login(String username, String password);

    @Query("SELECT * FROM users WHERE role = 'BOUNCER'")
    List<UserEntity> getBouncers();

    @Query("SELECT * FROM users WHERE token IS NOT NULL AND token != '' LIMIT 1")
    UserEntity getLoggedInUser();

    @Query("UPDATE users SET token = NULL WHERE id = :userId")
    void clearToken(String userId);

    @Query("SELECT * FROM users WHERE username = :username LIMIT 1")
    UserEntity getByUsername(String username);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertAll(List<UserEntity> users);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insert(UserEntity user);
}
