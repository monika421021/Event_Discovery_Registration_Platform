package com.eventhub.dto;

import java.util.List;

public class OrganizerDashboardResponse {
    private long totalEvents;
    private long upcomingEvents;
    private long cancelledEvents;
    private long totalRegistrations;
    private List<EventResponse> events;

    public OrganizerDashboardResponse() {}

    public OrganizerDashboardResponse(long totalEvents, long upcomingEvents, long cancelledEvents, long totalRegistrations, List<EventResponse> events) {
        this.totalEvents = totalEvents;
        this.upcomingEvents = upcomingEvents;
        this.cancelledEvents = cancelledEvents;
        this.totalRegistrations = totalRegistrations;
        this.events = events;
    }

    public long getTotalEvents() {
        return totalEvents;
    }

    public void setTotalEvents(long totalEvents) {
        this.totalEvents = totalEvents;
    }

    public long getUpcomingEvents() {
        return upcomingEvents;
    }

    public void setUpcomingEvents(long upcomingEvents) {
        this.upcomingEvents = upcomingEvents;
    }

    public long getCancelledEvents() {
        return cancelledEvents;
    }

    public void setCancelledEvents(long cancelledEvents) {
        this.cancelledEvents = cancelledEvents;
    }

    public long getTotalRegistrations() {
        return totalRegistrations;
    }

    public void setTotalRegistrations(long totalRegistrations) {
        this.totalRegistrations = totalRegistrations;
    }

    public List<EventResponse> getEvents() {
        return events;
    }

    public void setEvents(List<EventResponse> events) {
        this.events = events;
    }
}
