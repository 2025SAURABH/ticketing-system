package org.example.service;

import org.example.model.Attachment;
import org.example.model.Ticket;
import org.example.model.User;
import org.example.repository.AttachmentRepository;
import org.example.repository.TicketRepository;
import org.example.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.mock.web.MockMultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AttachmentServiceTest {

    @Mock
    private AttachmentRepository attachmentRepository;

    @Mock
    private TicketRepository ticketRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private AttachmentService attachmentService;

    @TempDir
    Path tempDir;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        // Set the UPLOAD_DIR to a temporary directory for testing
        try {
            java.lang.reflect.Field field = AttachmentService.class.getDeclaredField("UPLOAD_DIR");
            field.setAccessible(true);
            field.set(attachmentService, tempDir.toString() + "/");
        } catch (NoSuchFieldException | IllegalAccessException e) {
            e.printStackTrace();
        }
    }

    @Test
    void uploadAttachment() throws IOException {
        User user = new User();
        user.setId(1L);
        user.setUsername("testuser");
        Ticket ticket = new Ticket();
        ticket.setId(1L);
        ticket.setSubject("Test Ticket");

        MockMultipartFile file = new MockMultipartFile(
                "file",
                "test.txt",
                "text/plain",
                "Hello, World!".getBytes()
        );

        when(ticketRepository.findById(1L)).thenReturn(Optional.of(ticket));
        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(user));
        when(attachmentRepository.save(any(Attachment.class))).thenAnswer(invocation -> {
            Attachment attachment = invocation.getArgument(0);
            attachment.setId(1L);
            return attachment;
        });

        Attachment uploadedAttachment = attachmentService.uploadAttachment(1L, "testuser", file);

        assertNotNull(uploadedAttachment);
        assertEquals("test.txt", uploadedAttachment.getFilename());
        assertTrue(Files.exists(Paths.get(uploadedAttachment.getFilePath())));
        verify(ticketRepository, times(1)).findById(1L);
        verify(userRepository, times(1)).findByUsername("testuser");
        verify(attachmentRepository, times(1)).save(any(Attachment.class));
    }

    @Test
    void getAttachmentsByTicketId() {
        Ticket ticket = new Ticket();
        ticket.setId(1L);
        Attachment attachment1 = new Attachment();
        attachment1.setId(1L);
        attachment1.setFilename("file1.txt");
        attachment1.setTicket(ticket);
        Attachment attachment2 = new Attachment();
        attachment2.setId(2L);
        attachment2.setFilename("file2.txt");
        attachment2.setTicket(ticket);
        List<Attachment> attachments = Arrays.asList(attachment1, attachment2);

        when(attachmentRepository.findByTicketId(1L)).thenReturn(attachments);

        List<Attachment> result = attachmentService.getAttachmentsByTicketId(1L);

        assertEquals(2, result.size());
        assertEquals("file1.txt", result.get(0).getFilename());
        verify(attachmentRepository, times(1)).findByTicketId(1L);
    }

    @Test
    void getAttachmentById() {
        Attachment attachment = new Attachment();
        attachment.setId(1L);
        attachment.setFilename("test.txt");

        when(attachmentRepository.findById(1L)).thenReturn(Optional.of(attachment));

        Attachment result = attachmentService.getAttachmentById(1L);

        assertNotNull(result);
        assertEquals("test.txt", result.getFilename());
        verify(attachmentRepository, times(1)).findById(1L);
    }

    @Test
    void downloadAttachment() throws IOException {
        Path testFilePath = tempDir.resolve("download_test.txt");
        Files.write(testFilePath, "Download Content".getBytes());

        Attachment attachment = new Attachment();
        attachment.setId(1L);
        attachment.setFilename("download_test.txt");
        attachment.setFilePath(testFilePath.toString());

        when(attachmentRepository.findById(1L)).thenReturn(Optional.of(attachment));

        byte[] data = attachmentService.downloadAttachment(1L);

        assertNotNull(data);
        assertEquals("Download Content", new String(data));
        verify(attachmentRepository, times(1)).findById(1L);
    }
}