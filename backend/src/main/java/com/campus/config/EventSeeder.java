package com.campus.config;

import com.campus.entity.Event;
import com.campus.repository.EventRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

import java.time.LocalDateTime;
import java.util.List;

@Configuration
@Profile("!prod")
public class EventSeeder {
    @Bean
    CommandLineRunner seedEvents(EventRepository events) {
        return args -> {
            // Demo data is inserted only into a completely empty event table.
            // Admin edits are never overwritten on subsequent application starts.
            if (events.count() > 0) {
                return;
            }

            events.saveAll(List.of(
                    Event.builder()
                            .title("AI & Emerging Technologies Workshop")
                            .description("A hands-on technical session covering practical AI tools, emerging technologies and project ideas for students.")
                            .eventDate(LocalDateTime.of(2027, 2, 20, 10, 0))
                            .venue("Seminar Hall")
                            .organizer("Technical Club")
                            .build(),
                    Event.builder()
                            .title("CodeSprint Mini Challenge")
                            .description("A short technical coding challenge for students. Test your problem-solving skills and compete with your peers.")
                            .eventDate(LocalDateTime.of(2027, 2, 25, 10, 0))
                            .venue("Computer Lab 1")
                            .organizer("Technical Club")
                            .build()
            ));
        };
    }
}
