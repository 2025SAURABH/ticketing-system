package org.example.service;

import org.example.model.Ticket;
import org.example.model.User;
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

class TicketServiceTest {

    @Mock
    private TicketRepository ticketRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private EmailService emailService;

    @InjectMocks
    private TicketService ticketService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void createTicket() {
        User owner = new User();
        owner.setId(1L);
        owner.setUsername("owneruser");
        Ticket ticket = new Ticket();
        ticket.setSubject("Test Subject");
        ticket.setDescription("Test Description");

        when(userRepository.findByUsername("owneruser")).thenReturn(Optional.of(owner));
        when(ticketRepository.save(any(Ticket.class))).thenReturn(ticket);
        doNothing().when(emailService).sendSimpleEmail(anyString(), anyString(), anyString());

        Ticket createdTicket = ticketService.createTicket(ticket, "owneruser");

        assertNotNull(createdTicket);
        assertEquals("Test Subject", createdTicket.getSubject());
        assertEquals("Open", createdTicket.getStatus());
        assertEquals(owner, createdTicket.getOwner());
        verify(userRepository, times(1)).findByUsername("owneruser");
        verify(ticketRepository, times(1)).save(ticket);
        verify(emailService, times(1)).sendSimpleEmail(anyString(), anyString(), anyString());
    }

    @Test
    void getAllTickets() {
        Ticket ticket1 = new Ticket();
        ticket1.setId(1L);
        ticket1.setSubject("Ticket 1");
        Ticket ticket2 = new Ticket();
        ticket2.setId(2L);
        ticket2.setSubject("Ticket 2");
        List<Ticket> tickets = Arrays.asList(ticket1, ticket2);

        when(ticketRepository.findAll()).thenReturn(tickets);

        List<Ticket> result = ticketService.getAllTickets();

        assertEquals(2, result.size());
        assertEquals("Ticket 1", result.get(0).getSubject());
        verify(ticketRepository, times(1)).findAll();
    }

    @Test
    void getTicketsByOwner() {
        User owner = new User();
        owner.setId(1L);
        owner.setUsername("owneruser");
        Ticket ticket1 = new Ticket();
        ticket1.setId(1L);
        ticket1.setSubject("Ticket 1");
        List<Ticket> tickets = Arrays.asList(ticket1);

        when(userRepository.findByUsername("owneruser")).thenReturn(Optional.of(owner));
        when(ticketRepository.findByOwnerId(1L)).thenReturn(tickets);

        List<Ticket> result = ticketService.getTicketsByOwner("owneruser");

        assertEquals(1, result.size());
        assertEquals("Ticket 1", result.get(0).getSubject());
        verify(userRepository, times(1)).findByUsername("owneruser");
        verify(ticketRepository, times(1)).findByOwnerId(1L);
    }

    @Test
    void getTicketById() {
        Ticket ticket = new Ticket();
        ticket.setId(1L);
        ticket.setSubject("Test Ticket");

        when(ticketRepository.findById(1L)).thenReturn(Optional.of(ticket));

        Ticket result = ticketService.getTicketById(1L);

        assertNotNull(result);
        assertEquals("Test Ticket", result.getSubject());
        verify(ticketRepository, times(1)).findById(1L);
    }

    @Test
    void getTicketByIdAndOwner() {
        User owner = new User();
        owner.setId(1L);
        owner.setUsername("owneruser");
        Ticket ticket = new Ticket();
        ticket.setId(1L);
        ticket.setSubject("Test Ticket");
        ticket.setOwner(owner);

        when(userRepository.findByUsername("owneruser")).thenReturn(Optional.of(owner));
        when(ticketRepository.findById(1L)).thenReturn(Optional.of(ticket));

        Ticket result = ticketService.getTicketByIdAndOwner(1L, "owneruser");

        assertNotNull(result);
        assertEquals("Test Ticket", result.getSubject());
        verify(userRepository, times(1)).findByUsername("owneruser");
        verify(ticketRepository, times(1)).findById(1L);
    }

    @Test
    void getTicketByIdAndOwner_accessDenied() {
        User owner1 = new User();
        owner1.setId(1L);
        owner1.setUsername("owneruser1");
        User owner2 = new User();
        owner2.setId(2L);
        owner2.setUsername("owneruser2");
        Ticket ticket = new Ticket();
        ticket.setId(1L);
        ticket.setSubject("Test Ticket");
        ticket.setOwner(owner1);

        when(userRepository.findByUsername("owneruser2")).thenReturn(Optional.of(owner2));
        when(ticketRepository.findById(1L)).thenReturn(Optional.of(ticket));

        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            ticketService.getTicketByIdAndOwner(1L, "owneruser2");
        });

        assertEquals("Access Denied: You do not own this ticket.", exception.getMessage());
        verify(userRepository, times(1)).findByUsername("owneruser2");
        verify(ticketRepository, times(1)).findById(1L);
    }

    @Test
    void updateTicketStatus() {
        Ticket ticket = new Ticket();
        ticket.setId(1L);
        ticket.setStatus("Open");
        ticket.setOwner(new User());
        ticket.setAssignee(new User());

        when(ticketRepository.findById(1L)).thenReturn(Optional.of(ticket));
        when(ticketRepository.save(any(Ticket.class))).thenReturn(ticket);
        doNothing().when(emailService).sendSimpleEmail(anyString(), anyString(), anyString());

        Ticket updatedTicket = ticketService.updateTicketStatus(1L, "In Progress");

        assertNotNull(updatedTicket);
        assertEquals("In Progress", updatedTicket.getStatus());
        verify(ticketRepository, times(1)).findById(1L);
        verify(ticketRepository, times(1)).save(ticket);
        verify(emailService, times(2)).sendSimpleEmail(anyString(), anyString(), anyString());
    }

    @Test
    void updateTicketPriority() {
        Ticket ticket = new Ticket();
        ticket.setId(1L);
        ticket.setPriority("LOW");

        when(ticketRepository.findById(1L)).thenReturn(Optional.of(ticket));
        when(ticketRepository.save(any(Ticket.class))).thenReturn(ticket);

        Ticket updatedTicket = ticketService.updateTicketPriority(1L, "HIGH");

        assertNotNull(updatedTicket);
        assertEquals("HIGH", updatedTicket.getPriority());
        verify(ticketRepository, times(1)).findById(1L);
        verify(ticketRepository, times(1)).save(ticket);
    }

    @Test
    void assignTicket() {
        User assignee = new User();
        assignee.setId(2L);
        assignee.setUsername("assigneeuser");
        Ticket ticket = new Ticket();
        ticket.setId(1L);
        ticket.setStatus("Open");
        ticket.setOwner(new User());

        when(ticketRepository.findById(1L)).thenReturn(Optional.of(ticket));
        when(userRepository.findById(2L)).thenReturn(Optional.of(assignee));
        when(ticketRepository.save(any(Ticket.class))).thenReturn(ticket);
        doNothing().when(emailService).sendSimpleEmail(anyString(), anyString(), anyString());

        Ticket assignedTicket = ticketService.assignTicket(1L, 2L);

        assertNotNull(assignedTicket);
        assertEquals("In Progress", assignedTicket.getStatus());
        assertEquals(assignee, assignedTicket.getAssignee());
        verify(ticketRepository, times(1)).findById(1L);
        verify(userRepository, times(1)).findById(2L);
        verify(ticketRepository, times(1)).save(ticket);
        verify(emailService, times(2)).sendSimpleEmail(anyString(), anyString(), anyString());
    }

    @Test
    void searchTickets() {
        Ticket ticket1 = new Ticket();
        ticket1.setId(1L);
        ticket1.setSubject("Bug in Login");
        ticket1.setDescription("Login is broken");
        Ticket ticket2 = new Ticket();
        ticket2.setId(2L);
        ticket2.setSubject("Feature Request");
        ticket2.setDescription("Add new feature");
        List<Ticket> tickets = Arrays.asList(ticket1);

        when(ticketRepository.findBySubjectContainingIgnoreCaseOrDescriptionContainingIgnoreCase("login", "login")).thenReturn(tickets);

        List<Ticket> result = ticketService.searchTickets("login");

        assertEquals(1, result.size());
        assertEquals("Bug in Login", result.get(0).getSubject());
        verify(ticketRepository, times(1)).findBySubjectContainingIgnoreCaseOrDescriptionContainingIgnoreCase("login", "login");
    }

    @Test
    void filterTickets_byStatus() {
        Ticket ticket1 = new Ticket();
        ticket1.setId(1L);
        ticket1.setStatus("Open");
        List<Ticket> tickets = Arrays.asList(ticket1);

        when(ticketRepository.findByStatus("Open")).thenReturn(tickets);

        List<Ticket> result = ticketService.filterTickets("Open", null, null);

        assertEquals(1, result.size());
        assertEquals("Open", result.get(0).getStatus());
        verify(ticketRepository, times(1)).findByStatus("Open");
    }

    @Test
    void filterTickets_byAssignee() {
        Ticket ticket1 = new Ticket();
        ticket1.setId(1L);
        ticket1.setAssignee(new User());
        ticket1.getAssignee().setId(1L);
        List<Ticket> tickets = Arrays.asList(ticket1);

        when(ticketRepository.findByAssigneeId(1L)).thenReturn(tickets);

        List<Ticket> result = ticketService.filterTickets(null, 1L, null);

        assertEquals(1, result.size());
        assertEquals(1L, result.get(0).getAssignee().getId());
        verify(ticketRepository, times(1)).findByAssigneeId(1L);
    }

    @Test
    void filterTickets_byPriority() {
        Ticket ticket1 = new Ticket();
        ticket1.setId(1L);
        ticket1.setPriority("HIGH");
        List<Ticket> tickets = Arrays.asList(ticket1);

        when(ticketRepository.findByPriority("HIGH")).thenReturn(tickets);

        List<Ticket> result = ticketService.filterTickets(null, null, "HIGH");

        assertEquals(1, result.size());
        assertEquals("HIGH", result.get(0).getPriority());
        verify(ticketRepository, times(1)).findByPriority("HIGH");
    }

    @Test
    void filterTickets_byStatusAndAssignee() {
        Ticket ticket1 = new Ticket();
        ticket1.setId(1L);
        ticket1.setStatus("In Progress");
        ticket1.setAssignee(new User());
        ticket1.getAssignee().setId(1L);
        List<Ticket> tickets = Arrays.asList(ticket1);

        when(ticketRepository.findByStatusAndAssigneeId("In Progress", 1L)).thenReturn(tickets);

        List<Ticket> result = ticketService.filterTickets("In Progress", 1L, null);

        assertEquals(1, result.size());
        assertEquals("In Progress", result.get(0).getStatus());
        assertEquals(1L, result.get(0).getAssignee().getId());
        verify(ticketRepository, times(1)).findByStatusAndAssigneeId("In Progress", 1L);
    }

    @Test
    void filterTickets_noFilters() {
        Ticket ticket1 = new Ticket();
        ticket1.setId(1L);
        Ticket ticket2 = new Ticket();
        ticket2.setId(2L);
        List<Ticket> tickets = Arrays.asList(ticket1, ticket2);

        when(ticketRepository.findAll()).thenReturn(tickets);

        List<Ticket> result = ticketService.filterTickets(null, null, null);

        assertEquals(2, result.size());
        verify(ticketRepository, times(1)).findAll();
    }
}