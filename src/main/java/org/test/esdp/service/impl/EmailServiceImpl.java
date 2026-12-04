package org.test.esdp.service.impl;

import org.test.esdp.util.LogMasks;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import org.test.esdp.service.EmailService;

@Service
@RequiredArgsConstructor
@Slf4j
public class EmailServiceImpl implements EmailService {

    private final JavaMailSender mailSender;

    @Value("${app.mail.from}")
    private String from;

    @Value("${app.mail.console}")
    private boolean console;

    public void send(String to, String subject, String text) {
        if (console) {
            log.info("MAIL console mode: получатель {}, письмо не отправлено (содержимое и ссылки не логируются)", LogMasks.maskEmail(to));
            return;
        }

        log.info("Отправка письма получателю {}", LogMasks.maskEmail(to));

        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(from);
        message.setTo(to);
        message.setSubject(subject);
        message.setText(text);

        try {
            mailSender.send(message);
            log.info("Письмо успешно отправлено получателю {}", LogMasks.maskEmail(to));
        } catch (MailException e) {
            log.error("Ошибка при отправке письма получателю {} (тип ошибки: {})",
                    LogMasks.maskEmail(to), e.getClass().getSimpleName());
            throw e;
        }
    }
}