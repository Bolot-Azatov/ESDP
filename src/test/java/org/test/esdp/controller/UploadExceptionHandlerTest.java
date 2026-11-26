package org.test.esdp.controller;

import org.junit.jupiter.api.Test;
import org.springframework.context.MessageSource;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.multipart.MaxUploadSizeExceededException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class UploadExceptionHandlerTest {

    @Test
    void tooLargeFileReturns413WithMessage() {
        MessageSource messageSource = mock(MessageSource.class);
        when(messageSource.getMessage(eq("admin.upload.tooLarge"), isNull(), any())).thenReturn("Файл слишком большой");
        UploadExceptionHandler handler = new UploadExceptionHandler(messageSource);

        ResponseEntity<String> response = handler.oversized(new MaxUploadSizeExceededException(5_000_000));

        assertEquals(HttpStatus.PAYLOAD_TOO_LARGE, response.getStatusCode());
        assertEquals("Файл слишком большой", response.getBody());
    }
}
