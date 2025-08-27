package org.example.controller;

import org.example.model.Attachment;
import org.example.service.AttachmentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api/tickets/{ticketId}/attachments")
@CrossOrigin
public class AttachmentController {

    @Autowired
    private AttachmentService attachmentService;

    @PostMapping
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN') or hasRole('SUPPORT_AGENT')")
    public ResponseEntity<Attachment> uploadAttachment(
            @PathVariable Long ticketId,
            @RequestParam("file") MultipartFile file,
            Authentication authentication) throws IOException {
        Attachment attachment = attachmentService.uploadAttachment(ticketId, authentication.getName(), file);
        return ResponseEntity.ok(attachment);
    }

    @GetMapping
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN') or hasRole('SUPPORT_AGENT')")
    public ResponseEntity<List<Attachment>> getAttachments(@PathVariable Long ticketId) {
        return ResponseEntity.ok(attachmentService.getAttachmentsByTicketId(ticketId));
    }

    @GetMapping("/{attachmentId}")
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN') or hasRole('SUPPORT_AGENT')")
    public ResponseEntity<ByteArrayResource> downloadAttachment(@PathVariable Long ticketId, @PathVariable Long attachmentId) throws IOException {
        Attachment attachment = attachmentService.getAttachmentById(attachmentId);
        byte[] data = attachmentService.downloadAttachment(attachmentId);

        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(attachment.getFileType()))
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + attachment.getFilename() + "\"")
                .body(new ByteArrayResource(data));
    }
}