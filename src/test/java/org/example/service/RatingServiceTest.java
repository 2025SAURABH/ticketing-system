package org.example.service;

import org.example.model.Rating;
import org.example.model.Ticket;
import org.example.model.User;
import org.example.repository.RatingRepository;
import org.example.repository.TicketRepository;
import org.example.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class RatingServiceTest {

    @Mock
    private RatingRepository ratingRepository;

    @Mock
    private TicketRepository ticketRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private RatingService ratingService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void submitRating() {
        User user = new User();
        user.setId(1L);
        user.setUsername("testuser");
        Ticket ticket = new Ticket();
        ticket.setId(1L);
        ticket.setSubject("Test Ticket");

        Rating rating = new Rating();
        rating.setScore(5);
        rating.setFeedback("Great service!");

        when(ticketRepository.findById(1L)).thenReturn(Optional.of(ticket));
        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(user));
        when(ratingRepository.findByTicketId(1L)).thenReturn(Optional.empty());
        when(ratingRepository.save(any(Rating.class))).thenAnswer(invocation -> {
            Rating savedRating = invocation.getArgument(0);
            savedRating.setId(1L);
            return savedRating;
        });

        Rating submittedRating = ratingService.submitRating(1L, "testuser", 5, "Great service!");

        assertNotNull(submittedRating);
        assertEquals(5, submittedRating.getScore());
        assertEquals("Great service!", submittedRating.getFeedback());
        assertEquals(ticket, submittedRating.getTicket());
        assertEquals(user, submittedRating.getUser());
        verify(ticketRepository, times(1)).findById(1L);
        verify(userRepository, times(1)).findByUsername("testuser");
        verify(ratingRepository, times(1)).findByTicketId(1L);
        verify(ratingRepository, times(1)).save(any(Rating.class));
    }

    @Test
    void submitRating_ticketNotFound() {
        when(ticketRepository.findById(1L)).thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            ratingService.submitRating(1L, "testuser", 5, "Great service!");
        });

        assertEquals("Ticket not found", exception.getMessage());
        verify(ticketRepository, times(1)).findById(1L);
        verify(userRepository, times(0)).findByUsername(anyString());
        verify(ratingRepository, times(0)).findByTicketId(anyLong());
        verify(ratingRepository, times(0)).save(any(Rating.class));
    }

    @Test
    void submitRating_userNotFound() {
        Ticket ticket = new Ticket();
        ticket.setId(1L);
        when(ticketRepository.findById(1L)).thenReturn(Optional.of(ticket));
        when(userRepository.findByUsername("testuser")).thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            ratingService.submitRating(1L, "testuser", 5, "Great service!");
        });

        assertEquals("User not found", exception.getMessage());
        verify(ticketRepository, times(1)).findById(1L);
        verify(userRepository, times(1)).findByUsername("testuser");
        verify(ratingRepository, times(0)).findByTicketId(anyLong());
        verify(ratingRepository, times(0)).save(any(Rating.class));
    }

    @Test
    void submitRating_alreadyRated() {
        User user = new User();
        user.setId(1L);
        user.setUsername("testuser");
        Ticket ticket = new Ticket();
        ticket.setId(1L);
        Rating existingRating = new Rating();
        existingRating.setId(1L);

        when(ticketRepository.findById(1L)).thenReturn(Optional.of(ticket));
        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(user));
        when(ratingRepository.findByTicketId(1L)).thenReturn(Optional.of(existingRating));

        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            ratingService.submitRating(1L, "testuser", 5, "Great service!");
        });

        assertEquals("Ticket already rated.", exception.getMessage());
        verify(ticketRepository, times(1)).findById(1L);
        verify(userRepository, times(1)).findByUsername("testuser");
        verify(ratingRepository, times(1)).findByTicketId(1L);
        verify(ratingRepository, times(0)).save(any(Rating.class));
    }

    @Test
    void getRatingByTicketId() {
        Rating rating = new Rating();
        rating.setId(1L);
        rating.setScore(4);

        when(ratingRepository.findByTicketId(1L)).thenReturn(Optional.of(rating));

        Optional<Rating> result = ratingService.getRatingByTicketId(1L);

        assertTrue(result.isPresent());
        assertEquals(4, result.get().getScore());
        verify(ratingRepository, times(1)).findByTicketId(1L);
    }

    @Test
    void getRatingByTicketId_notFound() {
        when(ratingRepository.findByTicketId(1L)).thenReturn(Optional.empty());

        Optional<Rating> result = ratingService.getRatingByTicketId(1L);

        assertFalse(result.isPresent());
        verify(ratingRepository, times(1)).findByTicketId(1L);
    }
}