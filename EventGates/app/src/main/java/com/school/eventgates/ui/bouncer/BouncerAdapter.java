package com.school.eventgates.ui.bouncer;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.button.MaterialButton;
import com.school.eventgates.R;
import com.school.eventgates.data.FakeDataSource;
import com.school.eventgates.model.Event;
import com.school.eventgates.model.Registration;
import com.school.eventgates.model.User;

public class BouncerAdapter extends ListAdapter<Registration, BouncerAdapter.ViewHolder> {

    private boolean actionEnabled;
    private Runnable onCheckIn;

    private static final DiffUtil.ItemCallback<Registration> DIFF_CALLBACK = new DiffUtil.ItemCallback<Registration>() {
        @Override
        public boolean areItemsTheSame(@NonNull Registration oldItem, @NonNull Registration newItem) {
            return oldItem.getId().equals(newItem.getId());
        }

        @Override
        public boolean areContentsTheSame(@NonNull Registration oldItem, @NonNull Registration newItem) {
            return oldItem.isCheckedIn() == newItem.isCheckedIn()
                    && oldItem.getEventId().equals(newItem.getEventId())
                    && oldItem.getParticipantId().equals(newItem.getParticipantId());
        }
    };

    public BouncerAdapter(boolean actionEnabled) {
        super(DIFF_CALLBACK);
        this.actionEnabled = actionEnabled;
    }

    /** @deprecated Use the single-arg constructor with DiffUtil. */
    @Deprecated
    public BouncerAdapter(java.util.List<Registration> registrations, boolean actionEnabled) {
        super(DIFF_CALLBACK);
        this.actionEnabled = actionEnabled;
        submitList(new java.util.ArrayList<>(registrations));
    }

    public void setOnCheckIn(Runnable onCheckIn) {
        this.onCheckIn = onCheckIn;
    }

    public void submitList(java.util.List<Registration> nextRegistrations, boolean nextActionEnabled) {
        this.actionEnabled = nextActionEnabled;
        submitList(nextRegistrations);
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_registration, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Registration reg = getItem(position);

        User participant = null;
        for (User u : FakeDataSource.getInstance().getUsers()) {
            if (u.getId().equals(reg.getParticipantId())) {
                participant = u;
                break;
            }
        }

        Event event = null;
        for (Event e : FakeDataSource.getInstance().getEvents()) {
            if (e.getId().equals(reg.getEventId())) {
                event = e;
                break;
            }
        }

        holder.initials.setText(initials(participant));
        holder.participantName.setText(participant != null ? participant.getDisplayName() : "Unknown");
        holder.eventName.setText(event != null ? event.getTitle() : "Unknown Event");

        holder.checkInButton.setText(reg.isCheckedIn() ? "Checked in" : "Check in");
        holder.checkInButton.setEnabled(actionEnabled && !reg.isCheckedIn());
        holder.checkInButton.setVisibility(actionEnabled || reg.isCheckedIn() ? View.VISIBLE : View.GONE);

        // Green styling for checked-in state
        if (reg.isCheckedIn()) {
            holder.checkInButton.setBackgroundColor(holder.itemView.getContext().getResources().getColor(
                    R.color.success_container, holder.itemView.getContext().getTheme()));
        }

        holder.checkInButton.setOnClickListener(v -> {
            // Persist check-in to Room via FakeDataSource
            FakeDataSource.getInstance().checkInRegistration(reg.getId());
            reg.setCheckedIn(true);
            if (onCheckIn != null) {
                onCheckIn.run();
            } else {
                notifyItemChanged(position);
            }
        });
    }

    private String initials(User user) {
        if (user == null || user.getDisplayName() == null || user.getDisplayName().isEmpty()) return "?";
        String[] parts = user.getDisplayName().trim().split("\\s+");
        String first = parts[0].substring(0, 1);
        String second = parts.length > 1 ? parts[1].substring(0, 1) : "";
        return (first + second).toUpperCase();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView initials, participantName, eventName;
        MaterialButton checkInButton;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            initials = itemView.findViewById(R.id.initials);
            participantName = itemView.findViewById(R.id.participantName);
            eventName = itemView.findViewById(R.id.eventName);
            checkInButton = itemView.findViewById(R.id.checkInButton);
        }
    }
}
