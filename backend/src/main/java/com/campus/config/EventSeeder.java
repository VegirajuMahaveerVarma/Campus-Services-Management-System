package com.campus.config;

import com.campus.entity.Event;
import com.campus.repository.EventRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import java.time.LocalDateTime;

@Configuration
public class EventSeeder {
    @Bean
    CommandLineRunner seedTechnicalEvent(EventRepository events) {
        return args -> {
            Event event = events.findByTitle("CodeSprint Mini Challenge")
                    .orElseGet(() -> Event.builder().title("CodeSprint Mini Challenge").build());
            event.setDescription("A short technical coding challenge for students. Test your problem-solving skills and compete with your peers.");
            event.setEventDate(LocalDateTime.of(2027, 2, 25, 10, 0));
            event.setVenue("Computer Lab 1");
            event.setOrganizer("Technical Club");
            events.save(event);
        };
    }
}
