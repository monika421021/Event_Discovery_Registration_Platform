package com.eventhub.controller;

import com.eventhub.dto.EventCreateRequest;
import com.eventhub.dto.EventResponse;
import com.eventhub.dto.EventUpdateRequest;
import com.eventhub.security.UserPrincipal;
import com.eventhub.service.EventService;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/events")
public class EventController {

    private final EventService eventService;

    public EventController(EventService eventService) {
        this.eventService = eventService;
    }

    @GetMapping
    public ResponseEntity<List<EventResponse>> getAllEvents(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @AuthenticationPrincipal UserPrincipal userPrincipal) {

        Long currentUserId = userPrincipal != null ? userPrincipal.getId() : null;
        List<EventResponse> events = eventService.searchAndFilterEvents(search, category, date, currentUserId);
        return ResponseEntity.ok(events);
    }

    @GetMapping("/{id}")
    public ResponseEntity<EventResponse> getEventById(
            @PathVariable Long id,
            @AuthenticationPrincipal UserPrincipal userPrincipal) {

        Long currentUserId = userPrincipal != null ? userPrincipal.getId() : null;
        EventResponse event = eventService.getEventById(id, currentUserId);
        return ResponseEntity.ok(event);
    }

    @PostMapping
    public ResponseEntity<EventResponse> createEvent(
            @Valid @RequestBody EventCreateRequest request,
            @AuthenticationPrincipal UserPrincipal userPrincipal) {

        EventResponse createdEvent = eventService.createEvent(request, userPrincipal.getId());
        return new ResponseEntity<>(createdEvent, HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<EventResponse> updateEvent(
            @PathVariable Long id,
            @Valid @RequestBody EventUpdateRequest request,
            @AuthenticationPrincipal UserPrincipal userPrincipal) {

        EventResponse updatedEvent = eventService.updateEvent(id, request, userPrincipal.getId());
        return ResponseEntity.ok(updatedEvent);
    }

    @PatchMapping("/{id}/cancel")
    public ResponseEntity<EventResponse> cancelEvent(
            @PathVariable Long id,
            @AuthenticationPrincipal UserPrincipal userPrincipal) {

        EventResponse cancelledEvent = eventService.cancelEvent(id, userPrincipal.getId());
        return ResponseEntity.ok(cancelledEvent);
    }
}
