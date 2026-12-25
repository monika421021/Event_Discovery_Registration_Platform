package com.eventhub.repository;

import com.eventhub.entity.Event;
import com.eventhub.entity.EventStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface EventRepository extends JpaRepository<Event, Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT e FROM Event e WHERE e.id = :id")
    Optional<Event> findByIdWithLock(@Param("id") Long id);

    List<Event> findByOrganizerIdOrderByIdDesc(Long organizerId);

    @Query("SELECT e FROM Event e WHERE " +
           "(CAST(:keyword AS string) IS NULL OR LOWER(e.name) LIKE LOWER(CONCAT('%', CAST(:keyword AS string), '%')) OR LOWER(e.description) LIKE LOWER(CONCAT('%', CAST(:keyword AS string), '%')) OR LOWER(e.location) LIKE LOWER(CONCAT('%', CAST(:keyword AS string), '%'))) AND " +
           "(CAST(:category AS string) IS NULL OR LOWER(e.category) = LOWER(CAST(:category AS string))) AND " +
           "(CAST(:date AS java.time.LocalDate) IS NULL OR e.date = :date) " +
           "ORDER BY CASE WHEN e.status = 'UPCOMING' THEN 0 ELSE 1 END, e.date ASC, e.startTime ASC")
    List<Event> searchAndFilter(
            @Param("keyword") String keyword,
            @Param("category") String category,
            @Param("date") LocalDate date
    );

    long countByOrganizerId(Long organizerId);
    long countByOrganizerIdAndStatus(Long organizerId, EventStatus status);
}
