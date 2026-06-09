package com.school.eventgates.ui.organizer;

import android.os.Bundle;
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
import com.school.eventgates.databinding.FragmentOrganizerDashboardBinding;
import com.school.eventgates.model.Event;
import com.school.eventgates.model.Registration;
import com.school.eventgates.ui.EventAdapter;
import com.school.eventgates.ui.MainActivity;
import com.school.eventgates.ui.bouncer.BouncerAdapter;
import java.util.ArrayList;
import java.util.List;

public class OrganizerDashboardFragment extends Fragment {

    private FragmentOrganizerDashboardBinding binding;
    private EventAdapter eventAdapter;
    private BouncerAdapter attendeeAdapter;
    private String organizerId;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentOrganizerDashboardBinding.inflate(inflater, container, false);

        binding.organizerRecyclerView.setLayoutManager(new LinearLayoutManager(getContext()));

        organizerId = FakeDataSource.getInstance().getCurrentUser().getId();
        binding.organizerTabs.addTab(binding.organizerTabs.newTab().setText("Events"));
        binding.organizerTabs.addTab(binding.organizerTabs.newTab().setText("Attendees"));

        eventAdapter = new EventAdapter(new ArrayList<>(), new EventAdapter.OnEventActionListener() {
            @Override
            public void onAction(Event event) {
                ((MainActivity) requireActivity()).openEventForm(event.getId());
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
                return "Edit";
            }
        });
        attendeeAdapter = new BouncerAdapter(new ArrayList<>(), false);

        binding.organizerRecyclerView.setAdapter(eventAdapter);
        binding.organizerTabs.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                boolean showingEvents = tab.getPosition() == 0;
                binding.organizerRecyclerView.setAdapter(showingEvents ? eventAdapter : attendeeAdapter);
                binding.fabAddEvent.setVisibility(showingEvents ? View.VISIBLE : View.GONE);
                refresh();
            }

            @Override public void onTabUnselected(TabLayout.Tab tab) { }
            @Override public void onTabReselected(TabLayout.Tab tab) { }
        });
        binding.fabAddEvent.setOnClickListener(v -> ((MainActivity) requireActivity()).openEventForm(null));
        refresh();

        return binding.getRoot();
    }

    @Override
    public void onResume() {
        super.onResume();
        if (eventAdapter != null) refresh();
    }

    private void refresh() {
        FakeDataSource data = FakeDataSource.getInstance();
        List<Event> events = data.getEventsForOrganizer(organizerId);
        List<Registration> attendees = new ArrayList<>();
        for (Event event : events) {
            attendees.addAll(data.getRegistrationsForEvent(event.getId()));
        }
        eventAdapter.submitList(events);
        attendeeAdapter.submitList(attendees, false);
        binding.eventCount.setText(String.valueOf(events.size()));
        binding.registrationCount.setText(String.valueOf(attendees.size()));
        binding.revenueTotal.setText("$" + (int) estimatedRevenue(events));
        binding.organizerSummary.setText("Manage owned events, attendees, pricing, and staffing");

        // Empty states per tab
        boolean showingEvents = binding.organizerTabs.getSelectedTabPosition() == 0;
        if (showingEvents && events.isEmpty()) {
            binding.emptyState.setVisibility(View.VISIBLE);
            binding.organizerRecyclerView.setVisibility(View.GONE);
            binding.emptyState.setText("No events yet. Tap \"New event\" to create one.");
        } else if (!showingEvents && attendees.isEmpty()) {
            binding.emptyState.setVisibility(View.VISIBLE);
            binding.organizerRecyclerView.setVisibility(View.GONE);
            binding.emptyState.setText("No attendees yet. Registrations will appear here.");
        } else {
            binding.emptyState.setVisibility(View.GONE);
            binding.organizerRecyclerView.setVisibility(View.VISIBLE);
        }
    }

    private double estimatedRevenue(List<Event> events) {
        double total = 0;
        FakeDataSource data = FakeDataSource.getInstance();
        for (Event event : events) {
            total += event.getTicketPrice() * data.getRegistrationsForEvent(event.getId()).size();
        }
        return total;
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
