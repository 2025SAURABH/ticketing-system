package org.example.service;

import org.example.model.Ticket;
import org.example.model.User;
import org.example.repository.TicketRepository;
import org.example.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class TicketService {

    @Autowired
    private TicketRepository ticketRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private EmailService emailService;

    public Ticket createTicket(Ticket ticket, String username) {
        User owner = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));
        ticket.setOwner(owner);
        ticket.setStatus("Open");
        ticket.setCreatedAt(LocalDateTime.now());
        // Set default priority if not provided
        if (ticket.getPriority() == null || ticket.getPriority().isEmpty()) {
            ticket.setPriority("LOW");
        }
        Ticket savedTicket = ticketRepository.save(ticket);
        // Send email notification to owner
        emailService.sendSimpleEmail(owner.getUsername(), "Ticket Created: " + ticket.getSubject(),
                "Your ticket #" + savedTicket.getId() + " has been created with status: " + savedTicket.getStatus());
        return savedTicket;
    }

    public List<Ticket> getAllTickets() {
        return ticketRepository.findAll();
    }

    public List<Ticket> getTicketsByOwner(String username) {
        User owner = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));
        return ticketRepository.findByOwnerId(owner.getId());
    }

    public Ticket getTicketById(Long id) {
        return ticketRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Ticket not found"));
    }

    public Ticket getTicketByIdAndOwner(Long id, String username) {
        User owner = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));
        Ticket ticket = ticketRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Ticket not found"));
        if (!ticket.getOwner().getId().equals(owner.getId())) {
            throw new RuntimeException("Access Denied: You do not own this ticket.");
            throw new RuntimeException("Access Denied: You do not own this ticket.");
        }
        return ticket;
    }

    public List<Ticket> searchTickets(String query) {
        return ticketRepository.findBySubjectContainingIgnoreCaseOrDescriptionContainingIgnoreCase(query, query);
    }

    public List<Ticket> filterTickets(String status, Long assigneeId, String priority) {
        if (status != null && assigneeId != null) {
            return ticketRepository.findByStatusAndAssigneeId(status, assigneeId);
        } else if (status != null) {
            return ticketRepository.findByStatus(status);
        } else if (assigneeId != null) {
            return ticketRepository.findByAssigneeId(assigneeId);
        } else if (priority != null) {
            return ticketRepository.findByPriority(priority);
        }
        return ticketRepository.findAll();
    }

    public Ticket updateTicketStatus(Long id, String status) {
        Ticket ticket = getTicketById(id);
        ticket.setStatus(status);
        ticket.setUpdatedAt(LocalDateTime.now());
        Ticket updatedTicket = ticketRepository.save(ticket);
        // Send email notification
        if (updatedTicket.getOwner() != null) {
            emailService.sendSimpleEmail(updatedTicket.getOwner().getUsername(), "Ticket Status Updated: " + updatedTicket.getSubject(),
                    "Your ticket #" + updatedTicket.getId() + " status has been updated to: " + updatedTicket.getStatus());
        }
        if (updatedTicket.getAssignee() != null) {
            emailService.sendSimpleEmail(updatedTicket.getAssignee().getUsername(), "Ticket Status Updated: " + updatedTicket.getSubject(),
                    "Ticket #" + updatedTicket.getId() + " status has been updated to: " + updatedTicket.getStatus());
        }
        return updatedTicket;
    }

    public Ticket updateTicketPriority(Long id, String priority) {
        Ticket ticket = getTicketById(id);
        ticket.setPriority(priority);
        ticket.setUpdatedAt(LocalDateTime.now());
        Ticket assignedTicket = ticketRepository.save(ticket);
        // Send email notification
        if (assignedTicket.getOwner() != null) {
            emailService.sendSimpleEmail(assignedTicket.getOwner().getUsername(), "Ticket Assigned: " + assignedTicket.getSubject(),
                    "Your ticket #" + assignedTicket.getId() + " has been assigned to: " + assignedTicket.getAssignee().getUsername());
        }
        if (assignedTicket.getAssignee() != null) {
            emailService.sendSimpleEmail(assignedTicket.getAssignee().getUsername(), "Ticket Assigned to You: " + assignedTicket.getSubject(),
                    "Ticket #" + assignedTicket.getId() + " has been assigned to you.");
        }
        return assignedTicket;
    }

    public Ticket assignTicket(Long ticketId, Long assigneeId) {
        Ticket ticket = getTicketById(ticketId);
        User assignee = userRepository.findById(assigneeId)
                .orElseThrow(() -> new RuntimeException("Assignee not found"));
        ticket.setAssignee(assignee);
        ticket.setStatus("In Progress");
        ticket.setUpdatedAt(LocalDateTime.now());
        return ticketRepository.save(ticket);
    }
}

