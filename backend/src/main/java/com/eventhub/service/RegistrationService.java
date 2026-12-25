package com.eventhub.service;

import com.eventhub.dto.ParticipantResponse;
import com.eventhub.dto.RegistrationResponse;
import com.eventhub.entity.*;
import com.eventhub.exception.ConflictException;
import com.eventhub.exception.ForbiddenException;
import com.eventhub.exception.ResourceNotFoundException;
import com.eventhub.repository.EventRepository;
import com.eventhub.repository.RegistrationRepository;
import com.eventhub.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class RegistrationService {

    private final EventRepository eventRepository;
    private final UserRepository userRepository;
    private final RegistrationRepository registrationRepository;
    private final EventService eventService;

    public RegistrationService(EventRepository eventRepository,
                               UserRepository userRepository,
                               RegistrationRepository registrationRepository,
                               EventService eventService) {
        this.eventRepository = eventRepository;
        this.userRepository = userRepository;
        this.registrationRepository = registrationRepository;
        this.eventService = eventService;
    }

    @Transactional
    public RegistrationResponse registerForEvent(Long eventId, Long participantId) {
        User participant = userRepository.findById(participantId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        if (participant.getRole() != Role.PARTICIPANT) {
            throw new ForbiddenException("Only users with PARTICIPANT role can register for events");
        }

        // Lock event row pessimistically to prevent race conditions
        Event event = eventRepository.findByIdWithLock(eventId)
                .orElseThrow(() -> new ResourceNotFoundException("Event not found with id: " + eventId));

        if (event.getStatus() != EventStatus.UPCOMING) {
            throw new ConflictException("Cannot register for an event that is cancelled or completed", "EVENT_NOT_UPCOMING");
        }

        if (event.getRegistrationStatus() != RegistrationStatus.OPEN) {
            throw new ConflictException("Registration for this event is closed", "REGISTRATION_CLOSED");
        }

        Optional<Registration> existingOpt = registrationRepository.findByEventIdAndParticipantId(eventId, participantId);
        if (existingOpt.isPresent()) {
            Registration existing = existingOpt.get();
            if (existing.getStatus() == RegStatus.REGISTERED) {
                throw new ConflictException("You are already registered for this event", "DUPLICATE_REGISTRATION");
            }
            if (existing.getStatus() == RegStatus.WAITLISTED) {
                throw new ConflictException("You are already on the waitlist for this event", "DUPLICATE_WAITLIST");
            }
        }

        long activeCount = registrationRepository.countByEventIdAndStatus(eventId, RegStatus.REGISTERED);
        RegStatus newStatus = (activeCount >= event.getRegistrationCapacity()) ? RegStatus.WAITLISTED : RegStatus.REGISTERED;

        Registration registration;
        if (existingOpt.isPresent()) {
            registration = existingOpt.get();
            registration.setStatus(newStatus);
            registration.setRegisteredAt(LocalDateTime.now());
        } else {
            registration = new Registration(event, participant);
            registration.setStatus(newStatus);
        }

        Registration savedRegistration = registrationRepository.save(registration);

        return mapToRegistrationResponse(savedRegistration, participantId);
    }

    @Transactional
    public RegistrationResponse cancelRegistration(Long registrationId, Long participantId) {
        Registration registration = registrationRepository.findById(registrationId)
                .orElseThrow(() -> new ResourceNotFoundException("Registration not found with id: " + registrationId));

        if (!registration.getParticipant().getId().equals(participantId)) {
            throw new ForbiddenException("You can only cancel your own registration");
        }

        RegStatus previousStatus = registration.getStatus();
        registration.setStatus(RegStatus.CANCELLED);
        Registration savedRegistration = registrationRepository.save(registration);

        Event event = registration.getEvent();

        // AUTOMATIC PROMOTION: If a REGISTERED participant cancels, promote the first WAITLISTED participant!
        if (previousStatus == RegStatus.REGISTERED) {
            List<Registration> waitlistedList = registrationRepository.findByEventIdAndStatusOrderByRegisteredAtAsc(event.getId(), RegStatus.WAITLISTED);
            if (!waitlistedList.isEmpty()) {
                Registration firstWaitlisted = waitlistedList.get(0);
                firstWaitlisted.setStatus(RegStatus.REGISTERED);
                registrationRepository.save(firstWaitlisted);
            }
        }

        return mapToRegistrationResponse(savedRegistration, participantId);
    }

    @Transactional(readOnly = true)
    public List<RegistrationResponse> getParticipantRegistrations(Long participantId) {
        List<Registration> registrations = registrationRepository.findByParticipantIdOrderByRegisteredAtDesc(participantId);
        return registrations.stream()
                .map(reg -> mapToRegistrationResponse(reg, participantId))
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<ParticipantResponse> getEventParticipants(Long eventId, Long organizerId) {
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new ResourceNotFoundException("Event not found with id: " + eventId));

        eventService.verifyOwnership(event, organizerId);

        List<Registration> registrations = registrationRepository.findByEventIdOrderByRegisteredAtAsc(eventId);
        List<Registration> waitlistedList = registrationRepository.findByEventIdAndStatusOrderByRegisteredAtAsc(eventId, RegStatus.WAITLISTED);

        return registrations.stream()
                .map(reg -> {
                    Integer waitlistPos = null;
                    if (reg.getStatus() == RegStatus.WAITLISTED) {
                        for (int i = 0; i < waitlistedList.size(); i++) {
                            if (waitlistedList.get(i).getId().equals(reg.getId())) {
                                waitlistPos = i + 1;
                                break;
                            }
                        }
                    }
                    return new ParticipantResponse(
                            reg.getId(),
                            reg.getParticipant().getId(),
                            reg.getParticipant().getName(),
                            reg.getParticipant().getEmail(),
                            reg.getStatus(),
                            waitlistPos,
                            reg.getRegisteredAt()
                    );
                })
                .collect(Collectors.toList());
    }

    private RegistrationResponse mapToRegistrationResponse(Registration registration, Long currentUserId) {
        Integer waitlistPos = null;
        if (registration.getStatus() == RegStatus.WAITLISTED) {
            List<Registration> waitlistedList = registrationRepository.findByEventIdAndStatusOrderByRegisteredAtAsc(registration.getEvent().getId(), RegStatus.WAITLISTED);
            for (int i = 0; i < waitlistedList.size(); i++) {
                if (waitlistedList.get(i).getId().equals(registration.getId())) {
                    waitlistPos = i + 1;
                    break;
                }
            }
        }

        RegistrationResponse response = new RegistrationResponse();
        response.setId(registration.getId());
        response.setEvent(eventService.mapToEventResponse(registration.getEvent(), currentUserId));
        response.setParticipantId(registration.getParticipant().getId());
        response.setParticipantName(registration.getParticipant().getName());
        response.setParticipantEmail(registration.getParticipant().getEmail());
        response.setStatus(registration.getStatus());
        response.setWaitlistPosition(waitlistPos);
        response.setRegisteredAt(registration.getRegisteredAt());
        return response;
    }
}
