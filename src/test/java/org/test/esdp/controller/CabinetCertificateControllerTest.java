package org.test.esdp.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.ui.ExtendedModelMap;
import org.springframework.web.server.ResponseStatusException;
import org.test.esdp.dto.PendingCertificateView;
import org.test.esdp.model.ContentLanguage;
import org.test.esdp.model.User;
import org.test.esdp.service.CabinetCertificateService;
import org.test.esdp.service.UserService;

import java.util.List;
import java.util.Locale;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CabinetCertificateControllerTest {

    @Mock
    UserService userService;

    @Mock
    CabinetCertificateService certificateService;

    @InjectMocks
    CabinetCertificateController controller;

    private User user;
    private Authentication authentication;

    @BeforeEach
    void setUp() {

        user = new User();
        user.setId(7L);
        user.setEmail("student@example.com");

        authentication = new UsernamePasswordAuthenticationToken(
                user.getEmail(),
                "password"
        );
    }

    @Test
    void certificatesPageShowsOnlyCurrentUserQuery() {

        when(userService.getByEmail(user.getEmail()))
                .thenReturn(user);

        when(certificateService.getStudentCertificates(
                user,
                ContentLanguage.RU
        )).thenReturn(List.of());

        ExtendedModelMap model = new ExtendedModelMap();

        assertEquals(
                "cabinet/certificates",
                controller.certificates(
                        authentication,
                        Locale.forLanguageTag("ru"),
                        model
                )
        );

        assertEquals(
                List.of(),
                model.get("certificates")
        );

        verify(certificateService)
                .getStudentCertificates(
                        user,
                        ContentLanguage.RU
                );
    }

    @Test
    void cannotDownloadUnownedCertificate() {

        when(userService.getByEmail(user.getEmail()))
                .thenReturn(user);

        when(certificateService.findOwnedById(10L, 7L))
                .thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> controller.download(
                        10L,
                        authentication
                )
        );

        assertEquals(
                HttpStatus.NOT_FOUND,
                exception.getStatusCode()
        );

        verify(certificateService, never())
                .getPdfPath(any());
    }

    @Test
    void certificatesPageShowsPendingCourses() {

        when(userService.getByEmail(user.getEmail()))
                .thenReturn(user);

        List<PendingCertificateView> pending = List.of(
                new PendingCertificateView(12L, "Тестовый курс", 1, 4, 25)
        );

        when(certificateService.getPendingCertificates(
                user,
                ContentLanguage.RU
        )).thenReturn(pending);

        ExtendedModelMap model = new ExtendedModelMap();

        controller.certificates(
                authentication,
                Locale.forLanguageTag("ru"),
                model
        );

        assertEquals(pending, model.get("pending"));
    }
}
