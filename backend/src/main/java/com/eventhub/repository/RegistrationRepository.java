package com.eventhub.repository;

import com.eventhub.entity.Registration;
import com.eventhub.entity.RegStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface RegistrationRepository extends JpaRepository<Registration, Long> {
    Optional<Registration> findByEventIdAndParticipantId(Long eventId, Long participantId);

    long countByEventIdAndStatus(Long eventId, RegStatus status);

    List<Registration> findByParticipantIdOrderByRegisteredAtDesc(Long participantId);

    List<Registration> findByEventIdOrderByRegisteredAtAsc(Long eventId);

    List<Registration> findByEventIdAndStatusOrderByRegisteredAtAsc(Long eventId, RegStatus status);

    boolean existsByEventIdAndParticipantIdAndStatus(Long eventId, Long participantId, RegStatus status);
}
