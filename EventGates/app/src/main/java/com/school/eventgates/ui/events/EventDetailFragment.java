package com.school.eventgates.ui.events;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.school.eventgates.R;
import com.school.eventgates.data.FakeDataSource;
import com.school.eventgates.data.sync.SyncWorker;
import com.school.eventgates.databinding.FragmentEventDetailBinding;
import com.school.eventgates.model.Event;
import com.school.eventgates.model.User;
import com.school.eventgates.ui.MainActivity;
import java.util.List;

public class EventDetailFragment extends Fragment {
    private static final String ARG_EVENT_ID = "event_id";
    private String eventId;
    private FragmentEventDetailBinding binding;

    public static EventDetailFragment newInstance(String eventId) {
        EventDetailFragment fragment = new EventDetailFragment();
        Bundle args = new Bundle();
        args.putString(ARG_EVENT_ID, eventId);
        fragment.setArguments(args);
        return fragment;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentEventDetailBinding.inflate(inflater, container, false);
        eventId = getArguments() == null ? null : getArguments().getString(ARG_EVENT_ID);
        binding.backButton.setOnClickListener(v -> requireActivity().getOnBackPressedDispatcher().onBackPressed());
        bind();
        return binding.getRoot();
    }

    @Override
    public void onResume() {
        super.onResume();
        if (binding != null) bind();
    }

    private void bind() {
        FakeDataSource data = FakeDataSource.getInstance();
        Event event = data.getEventById(eventId);
        User user = data.getCurrentUser();
        if (event == null || user == null) {
            requireActivity().getOnBackPressedDispatcher().onBackPressed();
            return;
        }

        binding.detailTitle.setText(event.getTitle());
        binding.detailMeta.setText(event.getDate() + "  ·  " + event.getLocation());
        binding.detailPrice.setText(EventUi.priceLabel(event));
        binding.detailRegistrations.setText(String.valueOf(data.getRegistrationsForEvent(event.getId()).size()));
        binding.detailDescription.setText(event.getDescription());
        binding.detailStaff.setText("Bouncers: " + staffNames(event));

        if (user.getRole() == User.Role.ORGANIZER && event.getOrganizerId().equals(user.getId())) {
            binding.detailPrimaryButton.setText("Edit event");
            binding.detailPrimaryButton.setOnClickListener(v -> ((MainActivity) requireActivity()).openEventForm(event.getId()));
            binding.detailSecondaryButton.setVisibility(View.VISIBLE);
            binding.detailSecondaryButton.setText("Delete event");
            binding.detailSecondaryButton.setOnClickListener(v -> {
                new MaterialAlertDialogBuilder(requireContext())
                        .setTitle("Delete event")
                        .setMessage("Are you sure you want to delete \"" + event.getTitle() + "\"? This cannot be undone.")
                        .setNegativeButton("Cancel", null)
                        .setPositiveButton("Delete", (dialog, which) -> {
                            data.deleteEvent(event.getId());
                            SyncWorker.enqueueSync(requireContext());
                            Toast.makeText(getContext(), "Event deleted", Toast.LENGTH_SHORT).show();
                            requireActivity().getOnBackPressedDispatcher().onBackPressed();
                        })
                        .show();
            });
        } else if (user.getRole() == User.Role.PARTICIPANT) {
            refreshParticipantAction(event, user);
            binding.detailSecondaryButton.setVisibility(View.GONE);
        } else {
            binding.detailPrimaryButton.setText("Assigned roster");
            binding.detailPrimaryButton.setEnabled(false);
            binding.detailSecondaryButton.setVisibility(View.GONE);
        }
    }

    private void refreshParticipantAction(Event event, User user) {
        FakeDataSource data = FakeDataSource.getInstance();
        boolean registered = data.isRegistered(event.getId(), user.getId());
        binding.detailPrimaryButton.setText(registered ? "Cancel registration" : "Register");
        binding.detailPrimaryButton.setOnClickListener(v -> {
            if (data.isRegistered(event.getId(), user.getId())) {
                new MaterialAlertDialogBuilder(requireContext())
                        .setTitle("Cancel registration")
                        .setMessage("Are you sure you want to cancel your registration for \"" + event.getTitle() + "\"?")
                        .setNegativeButton("Keep registration", null)
                        .setPositiveButton("Cancel", (dialog, which) -> {
                            data.cancelRegistration(event.getId(), user.getId());
                            SyncWorker.enqueueSync(requireContext());
                            Toast.makeText(getContext(), "Registration cancelled", Toast.LENGTH_SHORT).show();
                            bind();
                        })
                        .show();
            } else {
                data.registerForEvent(event.getId(), user.getId());
                SyncWorker.enqueueSync(requireContext());
                Toast.makeText(getContext(), "Registered", Toast.LENGTH_SHORT).show();
                bind();
            }
        });
    }

    private String staffNames(Event event) {
        FakeDataSource data = FakeDataSource.getInstance();
        StringBuilder builder = new StringBuilder();
        List<User> bouncers = data.getBouncersForEvent(event.getId());
        if (bouncers.isEmpty()) return "No bouncers assigned";
        for (int i = 0; i < bouncers.size(); i++) {
            if (i > 0) builder.append(", ");
            builder.append(bouncers.get(i).getDisplayName());
        }
        return builder.toString();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
