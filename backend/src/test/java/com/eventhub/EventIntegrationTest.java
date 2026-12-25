package com.eventhub;

import com.eventhub.dto.EventCreateRequest;
import com.eventhub.dto.EventUpdateRequest;
import com.eventhub.entity.Role;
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
public class EventIntegrationTest {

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
    private String participantToken;
    private User organizer1;
    private User organizer2;
    private User participant;

    @BeforeEach
    public void setup() {
        organizer1 = userRepository.findByEmail("organizer@example.com").orElseThrow();
        organizer2 = userRepository.findByEmail("sarah.organizer@example.com").orElseThrow();
        participant = userRepository.findByEmail("participant1@example.com").orElseThrow();

        organizerToken = "Bearer " + tokenProvider.generateToken(UserPrincipal.create(organizer1));
        secondOrganizerToken = "Bearer " + tokenProvider.generateToken(UserPrincipal.create(organizer2));
        participantToken = "Bearer " + tokenProvider.generateToken(UserPrincipal.create(participant));
    }

    @Test
    public void testOrganizerCanCreateEvent() throws Exception {
        EventCreateRequest createRequest = new EventCreateRequest();
        createRequest.setName("New Innovation Hackathon");
        createRequest.setDescription("24 hour coding hackathon for developers");
        createRequest.setCategory("Technology");
        createRequest.setDate(LocalDate.now().plusDays(20));
        createRequest.setStartTime(LocalTime.of(10, 0));
        createRequest.setEndTime(LocalTime.of(18, 0));
        createRequest.setLocation("Building 5 Main Hall");
        createRequest.setRegistrationCapacity(30);

        mockMvc.perform(post("/api/events")
                .header("Authorization", organizerToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(createRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("New Innovation Hackathon"))
                .andExpect(jsonPath("$.registrationCapacity").value(30));
    }

    @Test
    public void testParticipantCannotCreateEventReturns403() throws Exception {
        EventCreateRequest createRequest = new EventCreateRequest();
        createRequest.setName("Unauthorized Event");
        createRequest.setCategory("General");
        createRequest.setDate(LocalDate.now().plusDays(10));
        createRequest.setStartTime(LocalTime.of(9, 0));
        createRequest.setEndTime(LocalTime.of(10, 0));
        createRequest.setLocation("Virtual");
        createRequest.setRegistrationCapacity(10);

        mockMvc.perform(post("/api/events")
                .header("Authorization", participantToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(createRequest)))
                .andExpect(status().isForbidden());
    }

    @Test
    public void testOrganizerCannotEditOtherOrganizersEventReturns403() throws Exception {
        // Organizer 1 creates an event
        EventCreateRequest createRequest = new EventCreateRequest();
        createRequest.setName("Organizer 1 Event");
        createRequest.setCategory("Technology");
        createRequest.setDate(LocalDate.now().plusDays(10));
        createRequest.setStartTime(LocalTime.of(9, 0));
        createRequest.setEndTime(LocalTime.of(12, 0));
        createRequest.setLocation("Room 1");
        createRequest.setRegistrationCapacity(15);

        String responseStr = mockMvc.perform(post("/api/events")
                .header("Authorization", organizerToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(createRequest)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();

        Long createdEventId = objectMapper.readTree(responseStr).get("id").asLong();

        // Organizer 2 attempts to edit Organizer 1's event
        EventUpdateRequest updateRequest = new EventUpdateRequest();
        updateRequest.setName("Hacked Event Name");
        updateRequest.setCategory("Technology");
        updateRequest.setDate(LocalDate.now().plusDays(10));
        updateRequest.setStartTime(LocalTime.of(9, 0));
        updateRequest.setEndTime(LocalTime.of(12, 0));
        updateRequest.setLocation("Room 1");
        updateRequest.setRegistrationCapacity(20);

        mockMvc.perform(put("/api/events/" + createdEventId)
                .header("Authorization", secondOrganizerToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(updateRequest)))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.errorCode").value("FORBIDDEN"));
    }

    @Test
    public void testPublicEventSearchAndFilter() throws Exception {
        mockMvc.perform(get("/api/events")
                .param("search", "AI")
                .param("category", "Technology"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
    }
}
