package com.eventhub.controller;

import com.eventhub.dto.ParticipantResponse;
import com.eventhub.dto.RegistrationResponse;
import com.eventhub.security.UserPrincipal;
import com.eventhub.service.RegistrationService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/registrations")
public class RegistrationController {

    private final RegistrationService registrationService;

    public RegistrationController(RegistrationService registrationService) {
        this.registrationService = registrationService;
    }

    @PostMapping("/events/{eventId}")
    public ResponseEntity<RegistrationResponse> registerForEvent(
            @PathVariable Long eventId,
            @AuthenticationPrincipal UserPrincipal userPrincipal) {

        RegistrationResponse response = registrationService.registerForEvent(eventId, userPrincipal.getId());
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<RegistrationResponse> cancelRegistration(
            @PathVariable Long id,
            @AuthenticationPrincipal UserPrincipal userPrincipal) {

        RegistrationResponse response = registrationService.cancelRegistration(id, userPrincipal.getId());
        return ResponseEntity.ok(response);
    }

    @GetMapping("/my")
    public ResponseEntity<List<RegistrationResponse>> getMyRegistrations(
            @AuthenticationPrincipal UserPrincipal userPrincipal) {

        List<RegistrationResponse> registrations = registrationService.getParticipantRegistrations(userPrincipal.getId());
        return ResponseEntity.ok(registrations);
    }

    @GetMapping("/events/{eventId}/participants")
    public ResponseEntity<List<ParticipantResponse>> getEventParticipants(
            @PathVariable Long eventId,
            @AuthenticationPrincipal UserPrincipal userPrincipal) {

        List<ParticipantResponse> participants = registrationService.getEventParticipants(eventId, userPrincipal.getId());
        return ResponseEntity.ok(participants);
    }
}
