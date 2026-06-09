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
import com.school.eventgates.data.FakeDataSource;
import com.school.eventgates.data.sync.SyncWorker;
import com.school.eventgates.databinding.FragmentBouncerManagementBinding;
import com.school.eventgates.model.Event;
import java.util.ArrayList;
import java.util.List;

public class BouncerManagementFragment extends Fragment {
    private FragmentBouncerManagementBinding binding;
    private BouncerAssignmentAdapter adapter;
    private int selectedTab = 0;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentBouncerManagementBinding.inflate(inflater, container, false);

        binding.teamRecyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new BouncerAssignmentAdapter(() -> {
            SyncWorker.enqueueSync(requireContext());
            refresh();
        });
        binding.teamRecyclerView.setAdapter(adapter);

        binding.teamTabs.addTab(binding.teamTabs.newTab().setText("Assignments"));
        binding.teamTabs.addTab(binding.teamTabs.newTab().setText("Needs staff"));
        binding.teamTabs.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                selectedTab = tab.getPosition();
                refresh();
            }

            @Override public void onTabUnselected(TabLayout.Tab tab) { }
            @Override public void onTabReselected(TabLayout.Tab tab) { }
        });
        refresh();
        return binding.getRoot();
    }

    private void refresh() {
        FakeDataSource data = FakeDataSource.getInstance();
        String organizerId = data.getCurrentUser().getId();
        List<Event> source = data.getEventsForOrganizer(organizerId);
        List<Event> filtered = new ArrayList<>();
        int assignedSlots = 0;
        for (Event event : source) {
            int count = data.getBouncersForEvent(event.getId()).size();
            assignedSlots += count;
            if (selectedTab == 0 || count == 0) filtered.add(event);
        }
        binding.teamSummary.setText(data.getBouncers().size() + " bouncers available · " + assignedSlots + " event assignments");
        adapter.submitList(filtered);

        if (filtered.isEmpty()) {
            binding.emptyState.setVisibility(View.VISIBLE);
            binding.teamRecyclerView.setVisibility(View.GONE);
            binding.emptyState.setText(selectedTab == 0
                    ? "No events to staff."
                    : "All events have bouncers assigned.");
        } else {
            binding.emptyState.setVisibility(View.GONE);
            binding.teamRecyclerView.setVisibility(View.VISIBLE);
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
