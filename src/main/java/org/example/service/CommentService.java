package org.example.service;

import org.example.model.Comment;
import org.example.model.Ticket;
import org.example.model.User;
import org.example.repository.CommentRepository;
import org.example.repository.TicketRepository;
import org.example.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class CommentService {

    @Autowired
    private CommentRepository commentRepository;

    @Autowired
    private TicketRepository ticketRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private EmailService emailService;

    public Comment addCommentToTicket(Long ticketId, String username, String content) {
        Ticket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new RuntimeException("Ticket not found"));
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Comment comment = new Comment();
        comment.setContent(content);
        comment.setCreatedAt(LocalDateTime.now());
        comment.setUser(user);
        comment.setTicket(ticket);

        Comment savedComment = commentRepository.save(comment);
        // Send email notification to owner and assignee
        if (ticket.getOwner() != null) {
            emailService.sendSimpleEmail(ticket.getOwner().getUsername(), "New Comment on Your Ticket: " + ticket.getSubject(),
                    "A new comment has been added to your ticket #" + ticket.getId() + " by " + user.getUsername() + ": " + content);
        }
        if (ticket.getAssignee() != null && !ticket.getAssignee().getId().equals(user.getId())) { // Avoid sending to the commenter again
            emailService.sendSimpleEmail(ticket.getAssignee().getUsername(), "New Comment on Assigned Ticket: " + ticket.getSubject(),
                    "A new comment has been added to ticket #" + ticket.getId() + " (assigned to you) by " + user.getUsername() + ": " + content);
        }
        return savedComment;
    }

    public List<Comment> getCommentsByTicketId(Long ticketId) {
        return commentRepository.findByTicketId(ticketId);
    }
}