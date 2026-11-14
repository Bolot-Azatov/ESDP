package org.test.esdp.controller;

import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.io.IOException;

@ControllerAdvice
public class NotFoundAdvice {

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public void typeMismatch(MethodArgumentTypeMismatchException ex, HttpServletResponse response) throws IOException {
        boolean pathVariable = ex.getParameter().hasParameterAnnotation(PathVariable.class);
        HttpStatus status = pathVariable ? HttpStatus.NOT_FOUND : HttpStatus.BAD_REQUEST;
        response.sendError(status.value());
    }
}
