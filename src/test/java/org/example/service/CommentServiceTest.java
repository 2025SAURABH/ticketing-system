package org.example.service;

import org.example.model.Comment;
import org.example.model.Ticket;
import org.example.model.User;
import org.example.repository.CommentRepository;
import org.example.repository.TicketRepository;
import org.example.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class CommentServiceTest {

    @Mock
    private CommentRepository commentRepository;

    @Mock
    private TicketRepository ticketRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private EmailService emailService;

    @InjectMocks
    private CommentService commentService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void addCommentToTicket() {
        User user = new User();
        user.setId(1L);
        user.setUsername("commenter");
        Ticket ticket = new Ticket();
        ticket.setId(1L);
        ticket.setSubject("Test Ticket");
        ticket.setOwner(user); // Commenter is also the owner
        ticket.setAssignee(new User());
        ticket.getAssignee().setId(2L);
        ticket.getAssignee().setUsername("assignee");

        Comment comment = new Comment();
        comment.setContent("Test Comment");

        when(ticketRepository.findById(1L)).thenReturn(Optional.of(ticket));
        when(userRepository.findByUsername("commenter")).thenReturn(Optional.of(user));
        when(commentRepository.save(any(Comment.class))).thenReturn(comment);
        doNothing().when(emailService).sendSimpleEmail(anyString(), anyString(), anyString());

        Comment createdComment = commentService.addCommentToTicket(1L, "commenter", "Test Comment");

        assertNotNull(createdComment);
        assertEquals("Test Comment", createdComment.getContent());
        assertEquals(user, createdComment.getUser());
        assertEquals(ticket, createdComment.getTicket());
        verify(ticketRepository, times(1)).findById(1L);
        verify(userRepository, times(1)).findByUsername("commenter");
        verify(commentRepository, times(1)).save(any(Comment.class));
        verify(emailService, times(2)).sendSimpleEmail(anyString(), anyString(), anyString()); // To owner and assignee
    }

    @Test
    void getCommentsByTicketId() {
        Ticket ticket = new Ticket();
        ticket.setId(1L);
        Comment comment1 = new Comment();
        comment1.setId(1L);
        comment1.setContent("Comment 1");
        comment1.setTicket(ticket);
        Comment comment2 = new Comment();
        comment2.setId(2L);
        comment2.setContent("Comment 2");
        comment2.setTicket(ticket);
        List<Comment> comments = Arrays.asList(comment1, comment2);

        when(commentRepository.findByTicketId(1L)).thenReturn(comments);

        List<Comment> result = commentService.getCommentsByTicketId(1L);

        assertEquals(2, result.size());
        assertEquals("Comment 1", result.get(0).getContent());
        verify(commentRepository, times(1)).findByTicketId(1L);
    }
}