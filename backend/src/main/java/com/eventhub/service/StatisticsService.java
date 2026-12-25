package com.eventhub.service;

import com.eventhub.dto.EventResponse;
import com.eventhub.dto.EventStatisticsResponse;
import com.eventhub.dto.OrganizerDashboardResponse;
import com.eventhub.entity.Event;
import com.eventhub.entity.EventStatus;
import com.eventhub.entity.RegStatus;
import com.eventhub.exception.ResourceNotFoundException;
import com.eventhub.repository.EventRepository;
import com.eventhub.repository.RegistrationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class StatisticsService {

    private final EventRepository eventRepository;
    private final RegistrationRepository registrationRepository;
    private final EventService eventService;

    public StatisticsService(EventRepository eventRepository,
                             RegistrationRepository registrationRepository,
                             EventService eventService) {
        this.eventRepository = eventRepository;
        this.registrationRepository = registrationRepository;
        this.eventService = eventService;
    }

    @Transactional(readOnly = true)
    public OrganizerDashboardResponse getOrganizerDashboardStats(Long organizerId) {
        long totalEvents = eventRepository.countByOrganizerId(organizerId);
        long upcomingEvents = eventRepository.countByOrganizerIdAndStatus(organizerId, EventStatus.UPCOMING);
        long cancelledEvents = eventRepository.countByOrganizerIdAndStatus(organizerId, EventStatus.CANCELLED);

        List<EventResponse> events = eventService.getOrganizerEvents(organizerId);

        long totalRegistrations = events.stream()
                .mapToLong(EventResponse::getRegisteredCount)
                .sum();

        return new OrganizerDashboardResponse(totalEvents, upcomingEvents, cancelledEvents, totalRegistrations, events);
    }

    @Transactional(readOnly = true)
    public EventStatisticsResponse getEventStatistics(Long eventId, Long organizerId) {
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new ResourceNotFoundException("Event not found with id: " + eventId));

        eventService.verifyOwnership(event, organizerId);

        long activeRegistrations = registrationRepository.countByEventIdAndStatus(eventId, RegStatus.REGISTERED);
        long waitlistCount = registrationRepository.countByEventIdAndStatus(eventId, RegStatus.WAITLISTED);
        long cancelledRegistrations = registrationRepository.countByEventIdAndStatus(eventId, RegStatus.CANCELLED);

        int capacity = event.getRegistrationCapacity();
        int availableSeats = Math.max(0, capacity - (int) activeRegistrations);
        double filledPercentage = capacity > 0 ? ((double) activeRegistrations / capacity) * 100.0 : 0.0;
        // Round to 2 decimal places
        filledPercentage = Math.round(filledPercentage * 100.0) / 100.0;

        EventStatisticsResponse stats = new EventStatisticsResponse();
        stats.setEventId(event.getId());
        stats.setEventName(event.getName());
        stats.setRegistrationCapacity(capacity);
        stats.setActiveRegistrations(activeRegistrations);
        stats.setWaitlistCount(waitlistCount);
        stats.setCancelledRegistrations(cancelledRegistrations);
        stats.setAvailableSeats(availableSeats);
        stats.setCapacityFilledPercentage(filledPercentage);
        stats.setRegistrationStatus(event.getRegistrationStatus());
        stats.setStatus(event.getStatus());

        return stats;
    }
}
