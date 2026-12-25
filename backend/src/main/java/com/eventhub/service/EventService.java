package com.eventhub.service;

import com.eventhub.dto.EventCreateRequest;
import com.eventhub.dto.EventResponse;
import com.eventhub.dto.EventUpdateRequest;
import com.eventhub.entity.*;
import com.eventhub.exception.BadRequestException;
import com.eventhub.exception.ForbiddenException;
import com.eventhub.exception.ResourceNotFoundException;
import com.eventhub.repository.EventRepository;
import com.eventhub.repository.RegistrationRepository;
import com.eventhub.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class EventService {

    private final EventRepository eventRepository;
    private final UserRepository userRepository;
    private final RegistrationRepository registrationRepository;

    public EventService(EventRepository eventRepository,
                        UserRepository userRepository,
                        RegistrationRepository registrationRepository) {
        this.eventRepository = eventRepository;
        this.userRepository = userRepository;
        this.registrationRepository = registrationRepository;
    }

    @Transactional(readOnly = true)
    public List<EventResponse> searchAndFilterEvents(String keyword, String category, LocalDate date, Long currentUserId) {
        String searchKeyword = (keyword != null && !keyword.trim().isEmpty()) ? keyword.trim() : null;
        String filterCategory = (category != null && !category.trim().isEmpty() && !"ALL".equalsIgnoreCase(category.trim())) ? category.trim() : null;

        List<Event> events = eventRepository.searchAndFilter(searchKeyword, filterCategory, date);

        return events.stream()
                .map(event -> mapToEventResponse(event, currentUserId))
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public EventResponse getEventById(Long eventId, Long currentUserId) {
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new ResourceNotFoundException("Event not found with id: " + eventId));
        return mapToEventResponse(event, currentUserId);
    }

    @Transactional
    public EventResponse createEvent(EventCreateRequest request, Long organizerId) {
        validateTimeRange(request.getStartTime(), request.getEndTime());

        User organizer = userRepository.findById(organizerId)
                .orElseThrow(() -> new ResourceNotFoundException("Organizer user not found"));

        if (organizer.getRole() != Role.ORGANIZER) {
            throw new ForbiddenException("Only users with ORGANIZER role can create events");
        }

        Event event = new Event();
        event.setName(request.getName().trim());
        event.setDescription(request.getDescription());
        event.setCategory(request.getCategory().trim());
        event.setDate(request.getDate());
        event.setStartTime(request.getStartTime());
        event.setEndTime(request.getEndTime());
        event.setLocation(request.getLocation().trim());
        event.setOrganizer(organizer);
        event.setRegistrationCapacity(request.getRegistrationCapacity());
        event.setRegistrationStatus(RegistrationStatus.OPEN);
        event.setStatus(EventStatus.UPCOMING);

        Event savedEvent = eventRepository.save(event);
        return mapToEventResponse(savedEvent, organizerId);
    }

    @Transactional
    public EventResponse updateEvent(Long eventId, EventUpdateRequest request, Long organizerId) {
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new ResourceNotFoundException("Event not found with id: " + eventId));

        verifyOwnership(event, organizerId);
        validateTimeRange(request.getStartTime(), request.getEndTime());

        event.setName(request.getName().trim());
        event.setDescription(request.getDescription());
        event.setCategory(request.getCategory().trim());
        event.setDate(request.getDate());
        event.setStartTime(request.getStartTime());
        event.setEndTime(request.getEndTime());
        event.setLocation(request.getLocation().trim());
        event.setRegistrationCapacity(request.getRegistrationCapacity());

        if (request.getRegistrationStatus() != null) {
            event.setRegistrationStatus(request.getRegistrationStatus());
        }

        if (request.getStatus() != null) {
            event.setStatus(request.getStatus());
            if (request.getStatus() == EventStatus.CANCELLED) {
                event.setRegistrationStatus(RegistrationStatus.CLOSED);
            }
        }

        Event updatedEvent = eventRepository.save(event);
        return mapToEventResponse(updatedEvent, organizerId);
    }

    @Transactional
    public EventResponse cancelEvent(Long eventId, Long organizerId) {
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new ResourceNotFoundException("Event not found with id: " + eventId));

        verifyOwnership(event, organizerId);

        event.setStatus(EventStatus.CANCELLED);
        event.setRegistrationStatus(RegistrationStatus.CLOSED);

        Event updatedEvent = eventRepository.save(event);
        return mapToEventResponse(updatedEvent, organizerId);
    }

    @Transactional(readOnly = true)
    public List<EventResponse> getOrganizerEvents(Long organizerId) {
        List<Event> events = eventRepository.findByOrganizerIdOrderByIdDesc(organizerId);
        return events.stream()
                .map(event -> mapToEventResponse(event, organizerId))
                .collect(Collectors.toList());
    }

    public void verifyOwnership(Event event, Long organizerId) {
        if (!event.getOrganizer().getId().equals(organizerId)) {
            throw new ForbiddenException("You do not have permission to modify or access this event");
        }
    }

    private void validateTimeRange(java.time.LocalTime startTime, java.time.LocalTime endTime) {
        if (startTime == null || endTime == null) {
            throw new BadRequestException("Start time and end time are required");
        }
        if (!startTime.isBefore(endTime)) {
            throw new BadRequestException("Event start time must be before end time");
        }
    }

    public EventResponse mapToEventResponse(Event event, Long currentUserId) {
        long activeCount = registrationRepository.countByEventIdAndStatus(event.getId(), RegStatus.REGISTERED);
        long waitlistCount = registrationRepository.countByEventIdAndStatus(event.getId(), RegStatus.WAITLISTED);
        int availableSeats = Math.max(0, event.getRegistrationCapacity() - (int) activeCount);

        boolean isUserRegistered = false;
        boolean isUserWaitlisted = false;
        Integer userWaitlistPosition = null;

        if (currentUserId != null) {
            isUserRegistered = registrationRepository.existsByEventIdAndParticipantIdAndStatus(
                    event.getId(), currentUserId, RegStatus.REGISTERED);

            var userWaitlistOpt = registrationRepository.findByEventIdAndParticipantId(event.getId(), currentUserId)
                    .filter(r -> r.getStatus() == RegStatus.WAITLISTED);
            if (userWaitlistOpt.isPresent()) {
                isUserWaitlisted = true;
                List<Registration> waitlistedList = registrationRepository.findByEventIdAndStatusOrderByRegisteredAtAsc(event.getId(), RegStatus.WAITLISTED);
                for (int i = 0; i < waitlistedList.size(); i++) {
                    if (waitlistedList.get(i).getParticipant().getId().equals(currentUserId)) {
                        userWaitlistPosition = i + 1;
                        break;
                    }
                }
            }
        }

        EventResponse response = new EventResponse();
        response.setId(event.getId());
        response.setName(event.getName());
        response.setDescription(event.getDescription());
        response.setCategory(event.getCategory());
        response.setDate(event.getDate());
        response.setStartTime(event.getStartTime());
        response.setEndTime(event.getEndTime());
        response.setLocation(event.getLocation());
        response.setOrganizerId(event.getOrganizer().getId());
        response.setOrganizerName(event.getOrganizer().getName());
        response.setRegistrationCapacity(event.getRegistrationCapacity());
        response.setRegisteredCount((int) activeCount);
        response.setWaitlistCount((int) waitlistCount);
        response.setAvailableSeats(availableSeats);
        response.setRegistrationStatus(event.getRegistrationStatus());
        response.setStatus(event.getStatus());
        response.setIsUserRegistered(isUserRegistered);
        response.setIsUserWaitlisted(isUserWaitlisted);
        response.setUserWaitlistPosition(userWaitlistPosition);
        response.setCreatedAt(event.getCreatedAt());

        return response;
    }
}
