package org.example.repository;

import org.example.model.Ticket;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TicketRepository extends JpaRepository<Ticket, Long> {
    List<Ticket> findByOwnerId(Long ownerId);
    List<Ticket> findByAssigneeId(Long assigneeId);
    List<Ticket> findByStatus(String status);
    List<Ticket> findBySubjectContainingIgnoreCaseOrDescriptionContainingIgnoreCase(String subject, String description);
    List<Ticket> findByStatusAndAssigneeId(String status, Long assigneeId);
    List<Ticket> findByPriority(String priority);
}

