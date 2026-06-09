package com.school.eventgates.ui.events;

import com.school.eventgates.model.Event;

public final class EventUi {
    private EventUi() { }

    public static String priceLabel(Event event) {
        if (event == null || event.getTicketPrice() <= 0) return "Free";
        if (event.getTicketPrice() == Math.rint(event.getTicketPrice())) {
            return "$" + (int) event.getTicketPrice();
        }
        return "$" + String.format("%.2f", event.getTicketPrice());
    }
}
