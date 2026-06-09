package com.school.eventgates.ui.organizer;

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
import com.school.eventgates.model.User;

import java.util.ArrayList;
import java.util.List;

public class BouncerAssignmentAdapter extends ListAdapter<Event, BouncerAssignmentAdapter.ViewHolder> {
    private Runnable onChanged;

    private static final DiffUtil.ItemCallback<Event> DIFF_CALLBACK = new DiffUtil.ItemCallback<Event>() {
        @Override
        public boolean areItemsTheSame(@NonNull Event oldItem, @NonNull Event newItem) {
            return oldItem.getId().equals(newItem.getId());
        }

        @Override
        public boolean areContentsTheSame(@NonNull Event oldItem, @NonNull Event newItem) {
            return oldItem.getTitle().equals(newItem.getTitle())
                    && oldItem.getDate().equals(newItem.getDate());
        }
    };

    public BouncerAssignmentAdapter(Runnable onChanged) {
        super(DIFF_CALLBACK);
        this.onChanged = onChanged;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_bouncer_assignment, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Event event = getItem(position);
        FakeDataSource data = FakeDataSource.getInstance();
        List<User> assigned = data.getBouncersForEvent(event.getId());
        holder.title.setText(event.getTitle());
        holder.meta.setText(event.getDate() + "  ·  " + event.getLocation());
        holder.bouncers.setText(assigned.isEmpty() ? "No bouncers assigned" : names(assigned));
        holder.assign.setEnabled(hasUnassignedBouncer(event));
        holder.remove.setEnabled(!assigned.isEmpty());
        holder.assign.setOnClickListener(v -> {
            User next = firstUnassignedBouncer(event);
            if (next != null) {
                data.assignBouncer(event.getId(), next.getId());
                onChanged.run();
            }
        });
        holder.remove.setOnClickListener(v -> {
            if (!assigned.isEmpty()) {
                data.unassignBouncer(event.getId(), assigned.get(assigned.size() - 1).getId());
                onChanged.run();
            }
        });
    }

    private boolean hasUnassignedBouncer(Event event) {
        return firstUnassignedBouncer(event) != null;
    }

    private User firstUnassignedBouncer(Event event) {
        FakeDataSource data = FakeDataSource.getInstance();
        for (User bouncer : data.getBouncers()) {
            if (!data.isBouncerAssigned(event.getId(), bouncer.getId())) return bouncer;
        }
        return null;
    }

    private String names(List<User> users) {
        StringBuilder builder = new StringBuilder();
        for (int i = 0; i < users.size(); i++) {
            if (i > 0) builder.append(", ");
            builder.append(users.get(i).getDisplayName());
        }
        return builder.toString();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView title, meta, bouncers;
        MaterialButton assign, remove;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            title = itemView.findViewById(R.id.assignmentTitle);
            meta = itemView.findViewById(R.id.assignmentMeta);
            bouncers = itemView.findViewById(R.id.assignmentBouncers);
            assign = itemView.findViewById(R.id.assignButton);
            remove = itemView.findViewById(R.id.removeButton);
        }
    }
}
