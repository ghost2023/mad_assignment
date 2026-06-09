package com.school.eventgates.data.sync;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.work.OneTimeWorkRequest;
import androidx.work.WorkManager;
import androidx.work.Worker;
import androidx.work.WorkerParameters;

import com.school.eventgates.data.local.EventGatesDatabase;
import com.school.eventgates.data.local.entity.BouncerAssignmentEntity;
import com.school.eventgates.data.remote.RetrofitClient;
import com.school.eventgates.data.remote.dto.BouncerAssignmentDto;
import com.school.eventgates.data.remote.dto.EventDto;
import com.school.eventgates.data.remote.dto.RegistrationDto;
import com.school.eventgates.data.remote.dto.SyncDtos;

import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

import retrofit2.Response;

public class SyncWorker extends Worker {

    public static void enqueueSync(Context context) {
        OneTimeWorkRequest syncRequest = new OneTimeWorkRequest.Builder(SyncWorker.class)
                .setInitialDelay(1, TimeUnit.SECONDS)
                .build();
        WorkManager.getInstance(context).enqueue(syncRequest);
    }

    public SyncWorker(@NonNull Context context, @NonNull WorkerParameters params) {
        super(context, params);
    }

    @NonNull
    @Override
    public Result doWork() {
        if (RetrofitClient.getAuthToken() == null) {
            return Result.failure();
        }

        try {
            pushDirtyData();
            pullFreshData();
            return Result.success();
        } catch (Exception e) {
            return Result.retry();
        }
    }

    private void pushDirtyData() throws Exception {
        EventGatesDatabase db = EventGatesDatabase.getInstance(getApplicationContext());

        List<EventDto> dirtyEvents = db.eventDao().getDirty().stream()
                .map(e -> new EventDto(e.id, e.title, e.description, e.date,
                        e.location, e.ticketPrice, e.organizerId,
                        e.updatedAt, e.isDeleted))
                .collect(Collectors.toList());

        List<RegistrationDto> dirtyRegistrations = db.registrationDao().getDirty().stream()
                .map(r -> new RegistrationDto(r.id, r.eventId, r.participantId,
                        r.checkedIn, r.registeredAt, r.updatedAt, r.isDeleted))
                .collect(Collectors.toList());

        List<BouncerAssignmentDto> allAssignments = db.bouncerAssignmentDao().getAll().stream()
                .map(a -> new BouncerAssignmentDto(a.eventId, a.bouncerId))
                .collect(Collectors.toList());

        if (dirtyEvents.isEmpty() && dirtyRegistrations.isEmpty()) {
            return;
        }

        SyncDtos.PushRequest request = new SyncDtos.PushRequest(
                System.currentTimeMillis(), dirtyEvents, dirtyRegistrations, allAssignments);

        Response<SyncDtos.PushResponse> response = RetrofitClient.getInstance()
                .getSyncApi().push(request).execute();

        if (response.isSuccessful() && response.body() != null) {
            applyPushResponse(response.body());
        }
    }

    private void pullFreshData() throws Exception {
        EventGatesDatabase db = EventGatesDatabase.getInstance(getApplicationContext());

        Response<SyncDtos.PullResponse> response = RetrofitClient.getInstance()
                .getSyncApi().pull(new Object()).execute();

        if (response.isSuccessful() && response.body() != null) {
            applyPullResponse(response.body());
        }
    }

    private void applyPushResponse(SyncDtos.PushResponse body) {
        EventGatesDatabase db = EventGatesDatabase.getInstance(getApplicationContext());

        db.eventDao().insertAll(body.getEvents().stream()
                .map(dto -> {
                    com.school.eventgates.data.local.entity.EventEntity ee =
                            new com.school.eventgates.data.local.entity.EventEntity(
                                    dto.getId(), dto.getTitle(), dto.getDescription(),
                                    dto.getDate(), dto.getLocation(), dto.getTicketPrice(),
                                    dto.getOrganizerId(), System.currentTimeMillis()
                            );
                    ee.isDirty = false;
                    ee.isDeleted = dto.isDeleted();
                    return ee;
                })
                .collect(Collectors.toList()));

        db.registrationDao().insertAll(body.getRegistrations().stream()
                .map(dto -> {
                    com.school.eventgates.data.local.entity.RegistrationEntity re =
                            new com.school.eventgates.data.local.entity.RegistrationEntity(
                                    dto.getId(), dto.getEventId(), dto.getParticipantId(),
                                    dto.isCheckedIn(), dto.getRegisteredAt(),
                                    System.currentTimeMillis()
                            );
                    re.isDirty = false;
                    re.isDeleted = dto.isDeleted();
                    return re;
                })
                .collect(Collectors.toList()));

        if (body.getBouncerAssignments() != null) {
            db.bouncerAssignmentDao().deleteAll();
            db.bouncerAssignmentDao().insertAll(body.getBouncerAssignments().stream()
                    .map(dto -> new BouncerAssignmentEntity(
                            dto.getEventId(), dto.getBouncerId(), System.currentTimeMillis()))
                    .collect(Collectors.toList()));
        }
    }

    private void applyPullResponse(SyncDtos.PullResponse body) {
        EventGatesDatabase db = EventGatesDatabase.getInstance(getApplicationContext());

        db.eventDao().insertAll(body.getEvents().stream()
                .map(dto -> {
                    com.school.eventgates.data.local.entity.EventEntity ee =
                            new com.school.eventgates.data.local.entity.EventEntity(
                                    dto.getId(), dto.getTitle(), dto.getDescription(),
                                    dto.getDate(), dto.getLocation(), dto.getTicketPrice(),
                                    dto.getOrganizerId(), System.currentTimeMillis()
                            );
                    ee.isDirty = false;
                    ee.isDeleted = dto.isDeleted();
                    return ee;
                })
                .collect(Collectors.toList()));

        db.registrationDao().insertAll(body.getRegistrations().stream()
                .map(dto -> {
                    com.school.eventgates.data.local.entity.RegistrationEntity re =
                            new com.school.eventgates.data.local.entity.RegistrationEntity(
                                    dto.getId(), dto.getEventId(), dto.getParticipantId(),
                                    dto.isCheckedIn(), dto.getRegisteredAt(),
                                    System.currentTimeMillis()
                            );
                    re.isDirty = false;
                    re.isDeleted = dto.isDeleted();
                    return re;
                })
                .collect(Collectors.toList()));

        if (body.getBouncerAssignments() != null) {
            db.bouncerAssignmentDao().deleteAll();
            db.bouncerAssignmentDao().insertAll(body.getBouncerAssignments().stream()
                    .map(dto -> new BouncerAssignmentEntity(
                            dto.getEventId(), dto.getBouncerId(), System.currentTimeMillis()))
                    .collect(Collectors.toList()));
        }
    }
}
