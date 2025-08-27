package org.example.service;

import org.example.model.Rating;
import org.example.model.Ticket;
import org.example.model.User;
import org.example.repository.RatingRepository;
import org.example.repository.TicketRepository;
import org.example.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Optional;

@Service
public class RatingService {

    @Autowired
    private RatingRepository ratingRepository;

    @Autowired
    private TicketRepository ticketRepository;

    @Autowired
    private UserRepository userRepository;

    public Rating submitRating(Long ticketId, String username, Integer score, String feedback) {
        Ticket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new RuntimeException("Ticket not found"));
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // Check if a rating already exists for this ticket
        Optional<Rating> existingRating = ratingRepository.findByTicketId(ticketId);
        if (existingRating.isPresent()) {
            throw new RuntimeException("Ticket already rated.");
        }

        Rating rating = new Rating();
        rating.setScore(score);
        rating.setFeedback(feedback);
        rating.setCreatedAt(LocalDateTime.now());
        rating.setTicket(ticket);
        rating.setUser(user);

        return ratingRepository.save(rating);
    }

    public Optional<Rating> getRatingByTicketId(Long ticketId) {
        return ratingRepository.findByTicketId(ticketId);
    }
}