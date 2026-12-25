package com.eventhub.dto;

import com.eventhub.entity.EventStatus;
import com.eventhub.entity.RegistrationStatus;

public class EventStatisticsResponse {
    private Long eventId;
    private String eventName;
    private Integer registrationCapacity;
    private Long activeRegistrations;
    private Long waitlistCount;
    private Long cancelledRegistrations;
    private Integer availableSeats;
    private Double capacityFilledPercentage;
    private RegistrationStatus registrationStatus;
    private EventStatus status;

    public EventStatisticsResponse() {}

    public Long getEventId() {
        return eventId;
    }

    public void setEventId(Long eventId) {
        this.eventId = eventId;
    }

    public String getEventName() {
        return eventName;
    }

    public void setEventName(String eventName) {
        this.eventName = eventName;
    }

    public Integer getRegistrationCapacity() {
        return registrationCapacity;
    }

    public void setRegistrationCapacity(Integer registrationCapacity) {
        this.registrationCapacity = registrationCapacity;
    }

    public Long getActiveRegistrations() {
        return activeRegistrations;
    }

    public void setActiveRegistrations(Long activeRegistrations) {
        this.activeRegistrations = activeRegistrations;
    }

    public Long getWaitlistCount() {
        return waitlistCount;
    }

    public void setWaitlistCount(Long waitlistCount) {
        this.waitlistCount = waitlistCount;
    }

    public Long getCancelledRegistrations() {
        return cancelledRegistrations;
    }

    public void setCancelledRegistrations(Long cancelledRegistrations) {
        this.cancelledRegistrations = cancelledRegistrations;
    }

    public Integer getAvailableSeats() {
        return availableSeats;
    }

    public void setAvailableSeats(Integer availableSeats) {
        this.availableSeats = availableSeats;
    }

    public Double getCapacityFilledPercentage() {
        return capacityFilledPercentage;
    }

    public void setCapacityFilledPercentage(Double capacityFilledPercentage) {
        this.capacityFilledPercentage = capacityFilledPercentage;
    }

    public RegistrationStatus getRegistrationStatus() {
        return registrationStatus;
    }

    public void setRegistrationStatus(RegistrationStatus registrationStatus) {
        this.registrationStatus = registrationStatus;
    }

    public EventStatus getStatus() {
        return status;
    }

    public void setStatus(EventStatus status) {
        this.status = status;
    }
}
