package com.school.eventgates.ui;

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
import com.school.eventgates.ui.events.EventUi;

public class EventAdapter extends ListAdapter<Event, EventAdapter.ViewHolder> {

    private OnEventActionListener listener;

    public interface OnEventActionListener {
        void onAction(Event event);
        void onEventClicked(Event event);
        boolean isActionEnabled(Event event);
        String getActionText(Event event);
    }

    private static final DiffUtil.ItemCallback<Event> DIFF_CALLBACK = new DiffUtil.ItemCallback<Event>() {
        @Override
        public boolean areItemsTheSame(@NonNull Event oldItem, @NonNull Event newItem) {
            return oldItem.getId().equals(newItem.getId());
        }

        @Override
        public boolean areContentsTheSame(@NonNull Event oldItem, @NonNull Event newItem) {
            return oldItem.getTitle().equals(newItem.getTitle())
                    && oldItem.getDate().equals(newItem.getDate())
                    && oldItem.getLocation().equals(newItem.getLocation())
                    && oldItem.getDescription().equals(newItem.getDescription())
                    && Double.compare(oldItem.getTicketPrice(), newItem.getTicketPrice()) == 0;
        }
    };

    public EventAdapter(OnEventActionListener listener) {
        super(DIFF_CALLBACK);
        this.listener = listener;
    }

    /** @deprecated Use the single-arg constructor with DiffUtil. */
    @Deprecated
    public EventAdapter(java.util.List<Event> events, OnEventActionListener listener) {
        super(DIFF_CALLBACK);
        this.listener = listener;
        submitList(new java.util.ArrayList<>(events));
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_event, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Event event = getItem(position);
        int registrations = FakeDataSource.getInstance().getRegistrationsForEvent(event.getId()).size();
        String actionText = listener.getActionText(event);
        holder.title.setText(event.getTitle());
        holder.date.setText(event.getDate() + "  ·  " + event.getLocation());
        holder.description.setText(event.getDescription());
        holder.meta.setText(registrations + (registrations == 1 ? " registration" : " registrations"));
        holder.price.setText(EventUi.priceLabel(event));

        // Color-coded status badge
        boolean isGoing = actionText.equals("Registered") || actionText.equals("Cancel");
        holder.status.setText(isGoing ? "Going" : "Open");
        holder.status.setBackgroundResource(isGoing ? R.color.success_container : R.color.accent);
        holder.status.setTextColor(holder.itemView.getContext().getResources().getColor(
                isGoing ? R.color.success : R.color.accent_foreground, holder.itemView.getContext().getTheme()));

        holder.itemView.setOnClickListener(v -> listener.onEventClicked(event));
        holder.actionButton.setText(actionText);
        holder.actionButton.setEnabled(listener.isActionEnabled(event));
        holder.actionButton.setOnClickListener(v -> listener.onAction(event));
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView title, date, description, meta, price, status;
        MaterialButton actionButton;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            title = itemView.findViewById(R.id.eventTitle);
            date = itemView.findViewById(R.id.eventDate);
            description = itemView.findViewById(R.id.eventDescription);
            meta = itemView.findViewById(R.id.eventMeta);
            price = itemView.findViewById(R.id.eventPrice);
            status = itemView.findViewById(R.id.eventStatus);
            actionButton = itemView.findViewById(R.id.actionButton);
        }
    }
}
