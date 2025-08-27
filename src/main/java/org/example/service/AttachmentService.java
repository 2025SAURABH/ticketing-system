package org.example.service;

import org.example.model.Attachment;
import org.example.model.Ticket;
import org.example.model.User;
import org.example.repository.AttachmentRepository;
import org.example.repository.TicketRepository;
import org.example.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class AttachmentService {

    private final String UPLOAD_DIR = "uploads/"; // Define your upload directory

    @Autowired
    private AttachmentRepository attachmentRepository;

    @Autowired
    private TicketRepository ticketRepository;

    @Autowired
    private UserRepository userRepository;

    public Attachment uploadAttachment(Long ticketId, String username, MultipartFile file) throws IOException {
        Ticket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new RuntimeException("Ticket not found"));
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // Create upload directory if it doesn't exist
        Path uploadPath = Paths.get(UPLOAD_DIR);
        if (!Files.exists(uploadPath)) {
            Files.createDirectories(uploadPath);
        }

        String originalFilename = file.getOriginalFilename();
        String uniqueFilename = UUID.randomUUID().toString() + "_" + originalFilename;
        Path filePath = uploadPath.resolve(uniqueFilename);
        Files.copy(file.getInputStream(), filePath);

        Attachment attachment = new Attachment();
        attachment.setFilename(originalFilename);
        attachment.setFileType(file.getContentType());
        attachment.setFilePath(filePath.toString());
        attachment.setUploadedAt(LocalDateTime.now());
        attachment.setTicket(ticket);
        attachment.setUser(user);

        return attachmentRepository.save(attachment);
    }

    public List<Attachment> getAttachmentsByTicketId(Long ticketId) {
        return attachmentRepository.findByTicketId(ticketId);
    }

    public Attachment getAttachmentById(Long id) {
        return attachmentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Attachment not found"));
    }

    public byte[] downloadAttachment(Long id) throws IOException {
        Attachment attachment = getAttachmentById(id);
        Path filePath = Paths.get(attachment.getFilePath());
        return Files.readAllBytes(filePath);
    }
}