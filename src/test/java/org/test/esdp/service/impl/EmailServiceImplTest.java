package org.test.esdp.service.impl;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mail.MailSendException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

@ExtendWith({MockitoExtension.class, OutputCaptureExtension.class})
class EmailServiceImplTest {

    @Mock
    private JavaMailSender mailSender;

    @InjectMocks
    private EmailServiceImpl emailService;

    @Test
    void sendWhenConsoleModeIsTrueDoesNotCallMailSender() {
        ReflectionTestUtils.setField(emailService, "console", true);
        ReflectionTestUtils.setField(emailService, "from", "no-reply@brainecology.local");

        emailService.send("user@test.local", "Тема", "Текст сообщения");

        verify(mailSender, never()).send(any(SimpleMailMessage.class));
    }

    @Test
    void consoleModeDoesNotLogEmailOrResetToken(CapturedOutput output) {
        ReflectionTestUtils.setField(emailService, "console", true);
        ReflectionTestUtils.setField(emailService, "from", "no-reply@brainecology.local");
        String token = "secret-reset-token-123456";

        emailService.send("student@test.local", "Confirm", "http://localhost/reset-password?token=" + token);

        assertTrue(output.getOut().contains("s***@test.local"));
        assertFalse(output.getOut().contains("student@test.local"));
        assertFalse(output.getOut().contains(token));
    }

    @Test
    void sendWhenConsoleModeIsFalseSendsMessageViaMailSender() {
        ReflectionTestUtils.setField(emailService, "console", false);
        ReflectionTestUtils.setField(emailService, "from", "no-reply@brainecology.local");

        emailService.send("user@test.local", "Тема", "Текст сообщения");

        ArgumentCaptor<SimpleMailMessage> captor = ArgumentCaptor.forClass(SimpleMailMessage.class);
        verify(mailSender).send(captor.capture());

        SimpleMailMessage message = captor.getValue();
        assertEquals("no-reply@brainecology.local", message.getFrom());
        assertArrayEquals(new String[]{"user@test.local"}, message.getTo());
        assertEquals("Тема", message.getSubject());
        assertEquals("Текст сообщения", message.getText());
    }

    @Test
    void sendRethrowsMailExceptionWhenSendingFails() {
        ReflectionTestUtils.setField(emailService, "console", false);
        ReflectionTestUtils.setField(emailService, "from", "no-reply@brainecology.local");

        doThrow(new MailSendException("SMTP error")).when(mailSender).send(any(SimpleMailMessage.class));

        assertThrows(MailSendException.class, () ->
                emailService.send("user@test.local", "Тема", "Текст"));
    }
}