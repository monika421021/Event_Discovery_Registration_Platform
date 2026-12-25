package com.eventhub.config;

import com.eventhub.entity.*;
import com.eventhub.repository.EventRepository;
import com.eventhub.repository.RegistrationRepository;
import com.eventhub.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalTime;

@Component
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final EventRepository eventRepository;
    private final RegistrationRepository registrationRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(UserRepository userRepository,
                           EventRepository eventRepository,
                           RegistrationRepository registrationRepository,
                           PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.eventRepository = eventRepository;
        this.registrationRepository = registrationRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (userRepository.count() > 0) {
            return; // Data already initialized
        }

        // 1. Create Users
        String encodedPassword = passwordEncoder.encode("password123");

        User organizer1 = userRepository.save(new User("Alex Organizer", "organizer@example.com", encodedPassword, Role.ORGANIZER));
        User organizer2 = userRepository.save(new User("Sarah Tech", "sarah.organizer@example.com", encodedPassword, Role.ORGANIZER));

        User participant1 = userRepository.save(new User("John Doe", "participant1@example.com", encodedPassword, Role.PARTICIPANT));
        User participant2 = userRepository.save(new User("Jane Smith", "participant2@example.com", encodedPassword, Role.PARTICIPANT));
        User participant3 = userRepository.save(new User("Robert Johnson", "participant3@example.com", encodedPassword, Role.PARTICIPANT));

        // 2. Create Events
        LocalDate today = LocalDate.now();

        // Event 1: Tech Conference (Open, Upcoming)
        Event event1 = new Event();
        event1.setName("Global AI & Full-Stack Summit 2026");
        event1.setDescription("Join industry leaders, software engineers, and AI researchers for a deep dive into modern architectures, cloud native scaling, and generative AI patterns.");
        event1.setCategory("Technology");
        event1.setDate(today.plusDays(15));
        event1.setStartTime(LocalTime.of(9, 0));
        event1.setEndTime(LocalTime.of(17, 0));
        event1.setLocation("Convention Center Hall A & Online Stream");
        event1.setOrganizer(organizer1);
        event1.setRegistrationCapacity(50);
        event1.setRegistrationStatus(RegistrationStatus.OPEN);
        event1.setStatus(EventStatus.UPCOMING);
        event1 = eventRepository.save(event1);

        // Event 2: Small Workshop (Capacity 2 - almost full/full demo)
        Event event2 = new Event();
        event2.setName("Exclusive React & Spring Masterclass");
        event2.setDescription("Hands-on interactive masterclass for senior developers looking to master enterprise React + Spring Boot integrations.");
        event2.setCategory("Workshop");
        event2.setDate(today.plusDays(7));
        event2.setStartTime(LocalTime.of(14, 0));
        event2.setEndTime(LocalTime.of(18, 0));
        event2.setLocation("TechHub Room 302");
        event2.setOrganizer(organizer1);
        event2.setRegistrationCapacity(2);
        event2.setRegistrationStatus(RegistrationStatus.OPEN);
        event2.setStatus(EventStatus.UPCOMING);
        event2 = eventRepository.save(event2);

        // Event 3: Music Festival
        Event event3 = new Event();
        event3.setName("Indie Acoustics & Jazz Night");
        event3.setDescription("An evening of soul-stirring live acoustic sets and jazz ensembles featuring regional artists.");
        event3.setCategory("Music");
        event3.setDate(today.plusDays(30));
        event3.setStartTime(LocalTime.of(19, 30));
        event3.setEndTime(LocalTime.of(23, 0));
        event3.setLocation("Skyline Amphitheater");
        event3.setOrganizer(organizer2);
        event3.setRegistrationCapacity(100);
        event3.setRegistrationStatus(RegistrationStatus.OPEN);
        event3.setStatus(EventStatus.UPCOMING);
        event3 = eventRepository.save(event3);

        // Event 4: Cancelled Event
        Event event4 = new Event();
        event4.setName("UI/UX Design Systems Sprint");
        event4.setDescription("Interactive workshop on building design tokens and scalable component libraries.");
        event4.setCategory("Design");
        event4.setDate(today.plusDays(5));
        event4.setStartTime(LocalTime.of(10, 0));
        event4.setEndTime(LocalTime.of(13, 0));
        event4.setLocation("Online - Zoom");
        event4.setOrganizer(organizer1);
        event4.setRegistrationCapacity(20);
        event4.setRegistrationStatus(RegistrationStatus.CLOSED);
        event4.setStatus(EventStatus.CANCELLED);
        event4 = eventRepository.save(event4);

        // 3. Create Seed Registrations
        registrationRepository.save(new Registration(event1, participant1));
        registrationRepository.save(new Registration(event1, participant2));

        // Fill event2 partially (1 out of 2 seats filled)
        registrationRepository.save(new Registration(event2, participant1));
    }
}
