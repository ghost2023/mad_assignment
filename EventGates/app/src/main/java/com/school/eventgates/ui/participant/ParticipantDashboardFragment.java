package com.school.eventgates.ui.participant;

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
import com.school.eventgates.databinding.FragmentParticipantDashboardBinding;
import com.school.eventgates.model.Event;
import com.school.eventgates.model.Registration;
import com.school.eventgates.ui.EventAdapter;
import com.school.eventgates.ui.MainActivity;
import java.util.ArrayList;
import java.util.List;

public class ParticipantDashboardFragment extends Fragment {
    private static final String ARG_INITIAL_TAB = "initial_tab";

    private FragmentParticipantDashboardBinding binding;
    private EventAdapter adapter;
    private String query = "";
    private int selectedTab = 0;

    public static ParticipantDashboardFragment newInstance(int initialTab) {
        ParticipantDashboardFragment fragment = new ParticipantDashboardFragment();
        Bundle args = new Bundle();
        args.putInt(ARG_INITIAL_TAB, initialTab);
        fragment.setArguments(args);
        return fragment;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentParticipantDashboardBinding.inflate(inflater, container, false);

        binding.eventsRecyclerView.setLayoutManager(new LinearLayoutManager(getContext()));

        String userId = FakeDataSource.getInstance().getCurrentUser().getId();

        selectedTab = getArguments() == null ? 0 : getArguments().getInt(ARG_INITIAL_TAB, 0);
        binding.participantTabs.addTab(binding.participantTabs.newTab().setText("All events"));
        binding.participantTabs.addTab(binding.participantTabs.newTab().setText("My passes"));

        adapter = new EventAdapter(new ArrayList<>(), new EventAdapter.OnEventActionListener() {
            @Override
            public void onAction(Event event) {
                if (FakeDataSource.getInstance().isRegistered(event.getId(), userId)) {
                    FakeDataSource.getInstance().cancelRegistration(event.getId(), userId);
                } else {
                    FakeDataSource.getInstance().registerForEvent(event.getId(), userId);
                }
                refresh();
            }

            @Override
            public void onEventClicked(Event event) {
                ((MainActivity) requireActivity()).openEventDetail(event.getId());
            }

            @Override
            public boolean isActionEnabled(Event event) {
                return true;
            }

            @Override
            public String getActionText(Event event) {
                return FakeDataSource.getInstance().isRegistered(event.getId(), userId) ? "Cancel" : "Register";
            }
        });

        binding.eventsRecyclerView.setAdapter(adapter);
        binding.participantTabs.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                selectedTab = tab.getPosition();
                refresh();
            }

            @Override public void onTabUnselected(TabLayout.Tab tab) { }
            @Override public void onTabReselected(TabLayout.Tab tab) { }
        });
        binding.searchEditText.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) { }
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                query = s == null ? "" : s.toString();
                refresh();
            }
            @Override public void afterTextChanged(Editable s) { }
        });
        TabLayout.Tab initialTab = binding.participantTabs.getTabAt(selectedTab);
        if (initialTab != null) initialTab.select();
        refresh();

        return binding.getRoot();
    }

    @Override
    public void onResume() {
        super.onResume();
        if (adapter != null) refresh();
    }

    private void refresh() {
        FakeDataSource data = FakeDataSource.getInstance();
        String userId = data.getCurrentUser().getId();
        List<Event> source = selectedTab == 0 ? data.searchEvents(query) : registeredEvents(data.getRegistrationsForUser(userId), query);
        adapter.submitList(source);
        int passes = data.getRegistrationsForUser(userId).size();
        binding.participantSummary.setText(passes + " active " + (passes == 1 ? "pass" : "passes") + " · " + data.getEvents().size() + " events available");

        // Show empty state
        if (source.isEmpty()) {
            binding.emptyState.setVisibility(View.VISIBLE);
            binding.eventsRecyclerView.setVisibility(View.GONE);
            binding.emptyState.setText(selectedTab == 0
                    ? "No events found. Try a different search."
                    : "No passes yet. Register for an event to get started.");
        } else {
            binding.emptyState.setVisibility(View.GONE);
            binding.eventsRecyclerView.setVisibility(View.VISIBLE);
        }
    }

    private List<Event> registeredEvents(List<Registration> registrations, String filter) {
        List<Event> events = new ArrayList<>();
        String normalized = filter == null ? "" : filter.toLowerCase();
        for (Registration registration : registrations) {
            Event event = FakeDataSource.getInstance().getEventById(registration.getEventId());
            if (event == null) continue;
            boolean matches = normalized.isEmpty()
                    || event.getTitle().toLowerCase().contains(normalized)
                    || event.getLocation().toLowerCase().contains(normalized);
            if (matches) events.add(event);
        }
        return events;
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
