package com.school.eventgates.data.repository;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;

import com.school.eventgates.data.local.EventGatesDatabase;
import com.school.eventgates.data.local.dao.UserDao;
import com.school.eventgates.data.local.entity.UserEntity;
import com.school.eventgates.data.remote.RetrofitClient;
import com.school.eventgates.data.remote.dto.LoginRequest;
import com.school.eventgates.data.remote.dto.LoginResponse;
import com.school.eventgates.data.remote.dto.SignupRequest;
import com.school.eventgates.model.User;

import java.net.ConnectException;
import java.net.UnknownHostException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executors;

import retrofit2.Response;

public class AuthRepository {

    private final UserDao userDao;
    private User currentUser;

    public interface AuthCallback {
        void onSuccess(User user);
        void onError(String message);
    }

    public AuthRepository(Context context) {
        this.userDao = EventGatesDatabase.getInstance(context).userDao();
    }

    public void login(String username, String password, AuthCallback callback) {
        Executors.newSingleThreadExecutor().execute(() -> {
            try {
                Response<LoginResponse> response = RetrofitClient.getInstance()
                        .getAuthApi().login(new LoginRequest(username, password)).execute();
                if (response.isSuccessful() && response.body() != null) {
                    applyLoginResponse(response.body());
                    post(() -> callback.onSuccess(currentUser));
                } else {
                    post(() -> callback.onError("Invalid credentials"));
                }
            } catch (ConnectException | UnknownHostException e) {
                UserEntity local = userDao.login(username, password);
                if (local != null) {
                    currentUser = toDomain(local);
                    post(() -> callback.onSuccess(currentUser));
                } else {
                    post(() -> callback.onError("Server unreachable and no local account found"));
                }
            } catch (Exception e) {
                post(() -> callback.onError(e.getMessage()));
            }
        });
    }

    public void signup(String username, String password, String email,
                       String displayName, String role, AuthCallback callback) {
        Executors.newSingleThreadExecutor().execute(() -> {
            try {
                Response<LoginResponse> response = RetrofitClient.getInstance()
                        .getAuthApi().signup(new SignupRequest(username, password, email, displayName, role))
                        .execute();
                if (response.isSuccessful() && response.body() != null) {
                    applyLoginResponse(response.body());
                    post(() -> callback.onSuccess(currentUser));
                } else if (response.code() == 409) {
                    post(() -> callback.onError("Username already taken"));
                } else {
                    post(() -> callback.onError("Signup failed"));
                }
            } catch (ConnectException | UnknownHostException e) {
                post(() -> callback.onError("Server unreachable — signup requires the backend"));
            } catch (Exception e) {
                post(() -> callback.onError(e.getMessage()));
            }
        });
    }

    private void applyLoginResponse(LoginResponse resp) {
        UserEntity entity = new UserEntity(
                resp.getId(), resp.getUsername(), "",
                resp.getRole(), resp.getEmail(), resp.getDisplayName(),
                resp.getToken(), System.currentTimeMillis()
        );
        userDao.insert(entity);
        RetrofitClient.setAuthToken(resp.getToken());
        currentUser = toDomain(entity);
    }

    public void setCurrentUser(User user) {
        this.currentUser = user;
    }

    public User getCurrentUser() {
        return currentUser;
    }

    public void logout() {
        Executors.newSingleThreadExecutor().execute(() -> {
            try {
                RetrofitClient.getInstance().getAuthApi()
                        .logout("Bearer " + RetrofitClient.getAuthToken()).execute();
            } catch (Exception ignored) {}
            if (currentUser != null) {
                userDao.clearToken(currentUser.getId());
            }
            RetrofitClient.setAuthToken(null);
            currentUser = null;
        });
    }

    public boolean restoreSession() {
        UserEntity entity = userDao.getLoggedInUser();
        if (entity != null && entity.token != null && !entity.token.isEmpty()) {
            RetrofitClient.setAuthToken(entity.token);
            currentUser = toDomain(entity);
            return true;
        }
        return false;
    }

    public List<User> getBouncers() {
        return toDomain(userDao.getBouncers());
    }

    public User getUserById(String userId) {
        UserEntity entity = userDao.getById(userId);
        return entity == null ? null : toDomain(entity);
    }

    public void insertAll(List<User> users) {
        List<UserEntity> entities = new ArrayList<>();
        long now = System.currentTimeMillis();
        for (User u : users) {
            entities.add(new UserEntity(
                    u.getId(), u.getUsername(), u.getPassword(),
                    u.getRole().name(), u.getEmail(), u.getDisplayName(), now
            ));
        }
        userDao.insertAll(entities);
    }

    public void updateUser(User user) {
        UserEntity existing = userDao.getById(user.getId());
        UserEntity entity = new UserEntity(
                user.getId(), user.getUsername(), user.getPassword(),
                user.getRole().name(), user.getEmail(), user.getDisplayName(),
                existing != null ? existing.token : null,
                System.currentTimeMillis()
        );
        userDao.insert(entity);
    }

    public User getByUsername(String username) {
        UserEntity entity = userDao.getByUsername(username);
        return entity == null ? null : toDomain(entity);
    }

    public List<User> getAllUsers() {
        return toDomain(userDao.getAll());
    }

    private User toDomain(UserEntity entity) {
        User user = new User(entity.id, entity.username, entity.password,
                User.Role.valueOf(entity.role));
        user.setEmail(entity.email);
        user.setDisplayName(entity.displayName);
        return user;
    }

    private List<User> toDomain(List<UserEntity> entities) {
        List<User> list = new ArrayList<>();
        for (UserEntity e : entities) {
            list.add(toDomain(e));
        }
        return list;
    }

    private void post(Runnable r) {
        new Handler(Looper.getMainLooper()).post(r);
    }
}
