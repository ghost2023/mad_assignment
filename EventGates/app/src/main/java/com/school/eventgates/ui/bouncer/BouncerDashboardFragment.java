package com.school.eventgates.ui.bouncer;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import com.google.android.material.tabs.TabLayout;
import com.school.eventgates.R;
import com.school.eventgates.data.FakeDataSource;
import com.school.eventgates.data.sync.SyncWorker;
import com.school.eventgates.databinding.FragmentBouncerDashboardBinding;
import com.school.eventgates.model.Event;
import com.school.eventgates.model.Registration;
import com.school.eventgates.model.User;
import java.util.ArrayList;
import java.util.List;

public class BouncerDashboardFragment extends Fragment {

    private FragmentBouncerDashboardBinding binding;
    private BouncerAdapter adapter;
    private String query = "";
    private int selectedTab = 0;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentBouncerDashboardBinding.inflate(inflater, container, false);

        binding.bouncerRecyclerView.setLayoutManager(new LinearLayoutManager(getContext()));

        binding.bouncerTabs.addTab(binding.bouncerTabs.newTab().setText("Pending"));
        binding.bouncerTabs.addTab(binding.bouncerTabs.newTab().setText("Checked in"));
        adapter = new BouncerAdapter(new ArrayList<>(), true);
        adapter.setOnCheckIn(() -> {
            SyncWorker.enqueueSync(requireContext());
            refresh();
        });
        binding.bouncerRecyclerView.setAdapter(adapter);

        binding.bouncerTabs.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                selectedTab = tab.getPosition();
                refresh();
            }

            @Override public void onTabUnselected(TabLayout.Tab tab) { }
            @Override public void onTabReselected(TabLayout.Tab tab) { }
        });

        binding.guestSearchEditText.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) { }
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                query = s == null ? "" : s.toString();
                refresh();
            }
            @Override public void afterTextChanged(Editable s) { }
        });

        refresh();
        return binding.getRoot();
    }

    private void refresh() {
        FakeDataSource data = FakeDataSource.getInstance();
        String bouncerId = data.getCurrentUser().getId();
        List<Event> assignedEvents = data.getEventsForBouncer(bouncerId);
        List<Registration> filtered = new ArrayList<>();
        int checkedIn = 0;
        int total = 0;
        for (Registration registration : data.getRegistrations()) {
            if (!isAssignedEvent(registration.getEventId(), assignedEvents)) continue;
            total++;
            if (registration.isCheckedIn()) checkedIn++;

            // Search filter by participant name
            boolean matchesQuery = query.isEmpty() || matchesParticipantName(registration, query);

            if ((selectedTab == 0 && !registration.isCheckedIn() && matchesQuery) ||
                (selectedTab == 1 && registration.isCheckedIn() && matchesQuery)) {
                filtered.add(registration);
            }
        }
        binding.bouncerSummary.setText(checkedIn + " of " + total + " assigned guests checked in");
        adapter.submitList(filtered, selectedTab == 0);

        // Empty state
        if (filtered.isEmpty()) {
            binding.emptyState.setVisibility(View.VISIBLE);
            binding.bouncerRecyclerView.setVisibility(View.GONE);
            binding.emptyState.setText(selectedTab == 0
                    ? (query.isEmpty() ? "No pending guests." : "No matching guests found.")
                    : (query.isEmpty() ? "No check-ins yet." : "No matching guests found."));
        } else {
            binding.emptyState.setVisibility(View.GONE);
            binding.bouncerRecyclerView.setVisibility(View.VISIBLE);
        }
    }

    private boolean matchesParticipantName(Registration registration, String query) {
        FakeDataSource data = FakeDataSource.getInstance();
        for (User user : data.getUsers()) {
            if (user.getId().equals(registration.getParticipantId())) {
                return user.getDisplayName().toLowerCase().contains(query.toLowerCase());
            }
        }
        return false;
    }

    private boolean isAssignedEvent(String eventId, List<Event> events) {
        for (Event event : events) {
            if (event.getId().equals(eventId)) return true;
        }
        return false;
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
