package org.example.controller;

import org.example.model.Rating;
import org.example.service.RatingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/tickets/{ticketId}/ratings")
@CrossOrigin
public class RatingController {

    @Autowired
    private RatingService ratingService;

    @PostMapping
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<Rating> submitRating(
            @PathVariable Long ticketId,
            @RequestBody Map<String, Object> ratingRequest,
            Authentication authentication) {
        Integer score = (Integer) ratingRequest.get("score");
        String feedback = (String) ratingRequest.get("feedback");
        Rating rating = ratingService.submitRating(ticketId, authentication.getName(), score, feedback);
        return ResponseEntity.ok(rating);
    }

    @GetMapping
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN') or hasRole('SUPPORT_AGENT')")
    public ResponseEntity<Rating> getRating(@PathVariable Long ticketId) {
        return ratingService.getRatingByTicketId(ticketId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
}