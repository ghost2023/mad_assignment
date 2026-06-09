package com.school.eventgates.ui.events;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.school.eventgates.data.FakeDataSource;
import com.school.eventgates.data.sync.SyncWorker;
import com.school.eventgates.databinding.FragmentEventFormBinding;
import com.school.eventgates.model.Event;
import com.school.eventgates.model.User;
import java.util.Calendar;

public class EventFormFragment extends Fragment {
    private static final String ARG_EVENT_ID = "event_id";
    private String eventId;
    private FragmentEventFormBinding binding;

    public static EventFormFragment newInstance(@Nullable String eventId) {
        EventFormFragment fragment = new EventFormFragment();
        Bundle args = new Bundle();
        args.putString(ARG_EVENT_ID, eventId);
        fragment.setArguments(args);
        return fragment;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentEventFormBinding.inflate(inflater, container, false);
        eventId = getArguments() == null ? null : getArguments().getString(ARG_EVENT_ID);

        binding.backButton.setOnClickListener(v -> requireActivity().getOnBackPressedDispatcher().onBackPressed());
        bind();

        binding.dateInput.setFocusable(false);
        binding.dateInput.setOnClickListener(v -> showDatePicker());

        return binding.getRoot();
    }

    private void showDatePicker() {
        Calendar cal = Calendar.getInstance();
        new DatePickerDialog(requireContext(), (view, year, month, day) -> {
            String date = String.format("%04d-%02d-%02d", year, month + 1, day);
            binding.dateInput.setText(date);
        }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show();
    }

    private void bind() {
        Event event = eventId == null ? null : FakeDataSource.getInstance().getEventById(eventId);
        boolean editing = event != null;
        binding.formTitle.setText(editing ? "Edit event" : "Create event");
        binding.saveButton.setText(editing ? "Save changes" : "Create event");
        binding.deleteButton.setVisibility(editing ? View.VISIBLE : View.GONE);

        if (editing) {
            binding.titleInput.setText(event.getTitle());
            binding.dateInput.setText(event.getDate());
            binding.locationInput.setText(event.getLocation());
            binding.priceInput.setText(event.getTicketPrice() == Math.rint(event.getTicketPrice())
                    ? String.valueOf((int) event.getTicketPrice())
                    : String.valueOf(event.getTicketPrice()));
            binding.descriptionInput.setText(event.getDescription());
        }

        binding.saveButton.setOnClickListener(v -> save(editing ? event : null));
        binding.deleteButton.setOnClickListener(v -> {
            FakeDataSource.getInstance().deleteEvent(event.getId());
            SyncWorker.enqueueSync(requireContext());
            Toast.makeText(getContext(), "Event deleted", Toast.LENGTH_SHORT).show();
            requireActivity().getOnBackPressedDispatcher().onBackPressed();
        });
    }

    private void save(@Nullable Event existing) {
        User user = FakeDataSource.getInstance().getCurrentUser();
        if (user == null) return;

        String title = valueOf(binding.titleInput);
        String date = valueOf(binding.dateInput);
        String location = valueOf(binding.locationInput);
        String description = valueOf(binding.descriptionInput);
        String priceStr = valueOf(binding.priceInput);

        if (title.isEmpty()) {
            binding.titleInput.setError("Title is required");
            return;
        }
        if (date.isEmpty()) {
            binding.dateInput.setError("Date is required");
            return;
        }
        double price = parsePrice(priceStr.isEmpty() ? "0" : priceStr);

        if (existing == null) {
            String id = "e" + System.currentTimeMillis();
            FakeDataSource.getInstance().addEvent(new Event(id, title, description, date, location, price, user.getId()));
            Toast.makeText(getContext(), "Event created", Toast.LENGTH_SHORT).show();
        } else {
            FakeDataSource.getInstance().updateEvent(new Event(existing.getId(), title, description, date, location, price, user.getId()));
            Toast.makeText(getContext(), "Event updated", Toast.LENGTH_SHORT).show();
        }
        SyncWorker.enqueueSync(requireContext());
        requireActivity().getOnBackPressedDispatcher().onBackPressed();
    }

    private String valueOf(com.google.android.material.textfield.TextInputEditText input) {
        if (input.getText() == null) return "";
        return input.getText().toString().trim();
    }

    private double parsePrice(String value) {
        try {
            return Math.max(0, Double.parseDouble(value));
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
