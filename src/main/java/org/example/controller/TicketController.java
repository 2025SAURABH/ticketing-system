package org.example.controller;

import org.example.model.Ticket;
import org.example.service.TicketService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import org.springframework.web.bind.annotation.RequestParam;

@RestController
@RequestMapping("/api/tickets")
@CrossOrigin
public class TicketController {

    @Autowired
    private TicketService ticketService;

    @PostMapping
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<Ticket> createTicket(@RequestBody Ticket ticket, Authentication authentication) {
        return ResponseEntity.ok(ticketService.createTicket(ticket, authentication.getName()));
    }

    @GetMapping
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<List<Ticket>> getTickets(Authentication authentication) {
        return ResponseEntity.ok(ticketService.getTicketsByOwner(authentication.getName()));
    }

    @GetMapping("/all")
    @PreAuthorize("hasRole('ADMIN') or hasRole('SUPPORT_AGENT')")
    public ResponseEntity<List<Ticket>> getAllTickets(
            @RequestParam(required = false) String query,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) Long assigneeId,
            @RequestParam(required = false) String priority) {
        if (query != null && !query.isEmpty()) {
            return ResponseEntity.ok(ticketService.searchTickets(query));
        } else if (status != null || assigneeId != null || priority != null) {
            return ResponseEntity.ok(ticketService.filterTickets(status, assigneeId, priority));
        }
        return ResponseEntity.ok(ticketService.getAllTickets());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Ticket> getTicket(@PathVariable Long id, Authentication authentication) {
        // Users can only view their own tickets
        // Admins and Support Agents can view any ticket (handled by PreAuthorize on /all)
        if (authentication.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN") || a.getAuthority().equals("ROLE_SUPPORT_AGENT"))) {
            return ResponseEntity.ok(ticketService.getTicketById(id));
        } else {
            return ResponseEntity.ok(ticketService.getTicketByIdAndOwner(id, authentication.getName()));
        }
    }

    @PutMapping("/{id}/status")
    @PreAuthorize("hasRole('ADMIN') or hasRole('SUPPORT_AGENT')")
    public ResponseEntity<Ticket> updateStatus(@PathVariable Long id, @RequestBody String status) {
        return ResponseEntity.ok(ticketService.updateTicketStatus(id, status));
    }

    @PutMapping("/{id}/priority")
    @PreAuthorize("hasRole('ADMIN') or hasRole('SUPPORT_AGENT')")
    public ResponseEntity<Ticket> updatePriority(@PathVariable Long id, @RequestBody String priority) {
        return ResponseEntity.ok(ticketService.updateTicketPriority(id, priority));
    }

    @PutMapping("/{id}/assign")
    @PreAuthorize("hasRole('ADMIN') or hasRole('SUPPORT_AGENT')")
    public ResponseEntity<Ticket> assignTicket(@PathVariable Long id, @RequestBody Long assigneeId) {
        return ResponseEntity.ok(ticketService.assignTicket(id, assigneeId));
    }
}
