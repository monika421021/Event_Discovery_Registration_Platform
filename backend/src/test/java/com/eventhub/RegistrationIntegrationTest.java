package com.eventhub;

import com.eventhub.dto.EventCreateRequest;
import com.eventhub.entity.User;
import com.eventhub.repository.UserRepository;
import com.eventhub.security.JwtTokenProvider;
import com.eventhub.security.UserPrincipal;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalTime;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
public class RegistrationIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private JwtTokenProvider tokenProvider;

    private String organizerToken;
    private String secondOrganizerToken;
    private String participant1Token;
    private String participant2Token;
    private String participant3Token;

    private User organizer1;
    private User organizer2;
    private User participant1;
    private User participant2;
    private User participant3;

    @BeforeEach
    public void setup() {
        organizer1 = userRepository.findByEmail("organizer@example.com").orElseThrow();
        organizer2 = userRepository.findByEmail("sarah.organizer@example.com").orElseThrow();
        participant1 = userRepository.findByEmail("participant1@example.com").orElseThrow();
        participant2 = userRepository.findByEmail("participant2@example.com").orElseThrow();
        participant3 = userRepository.findByEmail("participant3@example.com").orElseThrow();

        organizerToken = "Bearer " + tokenProvider.generateToken(UserPrincipal.create(organizer1));
        secondOrganizerToken = "Bearer " + tokenProvider.generateToken(UserPrincipal.create(organizer2));
        participant1Token = "Bearer " + tokenProvider.generateToken(UserPrincipal.create(participant1));
        participant2Token = "Bearer " + tokenProvider.generateToken(UserPrincipal.create(participant2));
        participant3Token = "Bearer " + tokenProvider.generateToken(UserPrincipal.create(participant3));
    }

    @Test
    public void testSuccessfulRegistrationAndDuplicatePrevention() throws Exception {
        EventCreateRequest createRequest = new EventCreateRequest();
        createRequest.setName("Spring Boot Deep Dive");
        createRequest.setCategory("Technology");
        createRequest.setDate(LocalDate.now().plusDays(12));
        createRequest.setStartTime(LocalTime.of(10, 0));
        createRequest.setEndTime(LocalTime.of(12, 0));
        createRequest.setLocation("Room A");
        createRequest.setRegistrationCapacity(10);

        String createRes = mockMvc.perform(post("/api/events")
                .header("Authorization", organizerToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(createRequest)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();

        Long eventId = objectMapper.readTree(createRes).get("id").asLong();

        // 1. Participant 1 registers -> Success 201
        mockMvc.perform(post("/api/registrations/events/" + eventId)
                .header("Authorization", participant1Token))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("REGISTERED"));

        // 2. Participant 1 attempts duplicate registration -> 409 Conflict
        mockMvc.perform(post("/api/registrations/events/" + eventId)
                .header("Authorization", participant1Token))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.errorCode").value("DUPLICATE_REGISTRATION"));
    }

    @Test
    public void testWaitlistAndAutomaticPromotion() throws Exception {
        // Organizer creates event with capacity 1
        EventCreateRequest createRequest = new EventCreateRequest();
        createRequest.setName("Exclusive VIP Briefing");
        createRequest.setCategory("Business");
        createRequest.setDate(LocalDate.now().plusDays(15));
        createRequest.setStartTime(LocalTime.of(14, 0));
        createRequest.setEndTime(LocalTime.of(15, 0));
        createRequest.setLocation("Suite 100");
        createRequest.setRegistrationCapacity(1);

        String createRes = mockMvc.perform(post("/api/events")
                .header("Authorization", organizerToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(createRequest)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();

        Long eventId = objectMapper.readTree(createRes).get("id").asLong();

        // Participant 1 registers (takes seat 1)
        String reg1Res = mockMvc.perform(post("/api/registrations/events/" + eventId)
                .header("Authorization", participant1Token))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("REGISTERED"))
                .andReturn().getResponse().getContentAsString();

        Long reg1Id = objectMapper.readTree(reg1Res).get("id").asLong();

        // Participant 2 attempts to register for full event -> Placed on WAITLIST Position #1
        mockMvc.perform(post("/api/registrations/events/" + eventId)
                .header("Authorization", participant2Token))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("WAITLISTED"))
                .andExpect(jsonPath("$.waitlistPosition").value(1));

        // Participant 3 attempts to register for full event -> Placed on WAITLIST Position #2
        mockMvc.perform(post("/api/registrations/events/" + eventId)
                .header("Authorization", participant3Token))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("WAITLISTED"))
                .andExpect(jsonPath("$.waitlistPosition").value(2));

        // Participant 1 cancels registration -> Participant 2 automatically promoted to REGISTERED!
        mockMvc.perform(delete("/api/registrations/" + reg1Id)
                .header("Authorization", participant1Token))
                .andExpect(status().isOk());

        // Check Participant 2's registration status -> Should now be REGISTERED!
        mockMvc.perform(get("/api/registrations/my")
                .header("Authorization", participant2Token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].status").value("REGISTERED"));
    }

    @Test
    public void testCancelledEventRegistrationRejection() throws Exception {
        mockMvc.perform(post("/api/registrations/events/4")
                .header("Authorization", participant1Token))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.errorCode").value("EVENT_NOT_UPCOMING"));
    }

    @Test
    public void testOrganizerParticipantListAuthorization() throws Exception {
        mockMvc.perform(get("/api/registrations/events/1/participants")
                .header("Authorization", organizerToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());

        mockMvc.perform(get("/api/registrations/events/1/participants")
                .header("Authorization", secondOrganizerToken))
                .andExpect(status().isForbidden());
    }
}
