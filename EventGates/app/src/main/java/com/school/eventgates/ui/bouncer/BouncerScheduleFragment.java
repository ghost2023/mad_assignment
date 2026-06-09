package com.school.eventgates.ui.bouncer;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import com.school.eventgates.data.FakeDataSource;
import com.school.eventgates.databinding.FragmentBouncerScheduleBinding;
import com.school.eventgates.model.Event;
import com.school.eventgates.ui.EventAdapter;
import com.school.eventgates.ui.MainActivity;
import java.util.ArrayList;
import java.util.List;

public class BouncerScheduleFragment extends Fragment {
    private FragmentBouncerScheduleBinding binding;
    private EventAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentBouncerScheduleBinding.inflate(inflater, container, false);

        binding.scheduleRecyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new EventAdapter(new ArrayList<>(), new EventAdapter.OnEventActionListener() {
            @Override public void onAction(Event event) {
                ((MainActivity) requireActivity()).openEventDetail(event.getId());
            }

            @Override public void onEventClicked(Event event) {
                ((MainActivity) requireActivity()).openEventDetail(event.getId());
            }

            @Override public boolean isActionEnabled(Event event) { return true; }
            @Override public String getActionText(Event event) { return "Roster"; }
        });
        binding.scheduleRecyclerView.setAdapter(adapter);
        refresh();
        return binding.getRoot();
    }

    private void refresh() {
        String bouncerId = FakeDataSource.getInstance().getCurrentUser().getId();
        List<Event> events = FakeDataSource.getInstance().getEventsForBouncer(bouncerId);
        binding.scheduleSummary.setText(events.size() + " assigned " + (events.size() == 1 ? "event" : "events"));
        adapter.submitList(events);

        if (events.isEmpty()) {
            binding.emptyState.setVisibility(View.VISIBLE);
            binding.scheduleRecyclerView.setVisibility(View.GONE);
        } else {
            binding.emptyState.setVisibility(View.GONE);
            binding.scheduleRecyclerView.setVisibility(View.VISIBLE);
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
