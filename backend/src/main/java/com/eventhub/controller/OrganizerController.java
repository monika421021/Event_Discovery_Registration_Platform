package com.eventhub.controller;

import com.eventhub.dto.EventResponse;
import com.eventhub.dto.EventStatisticsResponse;
import com.eventhub.dto.OrganizerDashboardResponse;
import com.eventhub.security.UserPrincipal;
import com.eventhub.service.EventService;
import com.eventhub.service.StatisticsService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/organizer")
public class OrganizerController {

    private final StatisticsService statisticsService;
    private final EventService eventService;

    public OrganizerController(StatisticsService statisticsService, EventService eventService) {
        this.statisticsService = statisticsService;
        this.eventService = eventService;
    }

    @GetMapping("/dashboard")
    public ResponseEntity<OrganizerDashboardResponse> getDashboard(
            @AuthenticationPrincipal UserPrincipal userPrincipal) {

        OrganizerDashboardResponse dashboard = statisticsService.getOrganizerDashboardStats(userPrincipal.getId());
        return ResponseEntity.ok(dashboard);
    }

    @GetMapping("/events")
    public ResponseEntity<List<EventResponse>> getOrganizerEvents(
            @AuthenticationPrincipal UserPrincipal userPrincipal) {

        List<EventResponse> events = eventService.getOrganizerEvents(userPrincipal.getId());
        return ResponseEntity.ok(events);
    }

    @GetMapping("/events/{id}/statistics")
    public ResponseEntity<EventStatisticsResponse> getEventStatistics(
            @PathVariable Long id,
            @AuthenticationPrincipal UserPrincipal userPrincipal) {

        EventStatisticsResponse statistics = statisticsService.getEventStatistics(id, userPrincipal.getId());
        return ResponseEntity.ok(statistics);
    }
}
