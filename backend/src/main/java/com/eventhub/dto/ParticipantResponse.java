package com.eventhub.dto;

import com.eventhub.entity.RegStatus;
import java.time.LocalDateTime;

public class ParticipantResponse {
    private Long registrationId;
    private Long participantId;
    private String name;
    private String email;
    private RegStatus status;
    private Integer waitlistPosition;
    private LocalDateTime registeredAt;

    public ParticipantResponse() {}

    public ParticipantResponse(Long registrationId, Long participantId, String name, String email, RegStatus status, Integer waitlistPosition, LocalDateTime registeredAt) {
        this.registrationId = registrationId;
        this.participantId = participantId;
        this.name = name;
        this.email = email;
        this.status = status;
        this.waitlistPosition = waitlistPosition;
        this.registeredAt = registeredAt;
    }

    public Long getRegistrationId() {
        return registrationId;
    }

    public void setRegistrationId(Long registrationId) {
        this.registrationId = registrationId;
    }

    public Long getParticipantId() {
        return participantId;
    }

    public void setParticipantId(Long participantId) {
        this.participantId = participantId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public RegStatus getStatus() {
        return status;
    }

    public void setStatus(RegStatus status) {
        this.status = status;
    }

    public Integer getWaitlistPosition() {
        return waitlistPosition;
    }

    public void setWaitlistPosition(Integer waitlistPosition) {
        this.waitlistPosition = waitlistPosition;
    }

    public LocalDateTime getRegisteredAt() {
        return registeredAt;
    }

    public void setRegisteredAt(LocalDateTime registeredAt) {
        this.registeredAt = registeredAt;
    }
}
