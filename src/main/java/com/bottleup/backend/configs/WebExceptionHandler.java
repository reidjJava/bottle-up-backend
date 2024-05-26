package com.bottleup.backend.configs;

import com.bottleup.backend.dto.ErrorDto;
import com.bottleup.backend.exception.WebAppException;
import org.springframework.dao.InvalidDataAccessApiUsageException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseBody;

@ControllerAdvice
public class WebExceptionHandler {

    @ExceptionHandler(value = { WebAppException.class })
    @ResponseBody
    public ResponseEntity<ErrorDto> handleWebAppException(WebAppException exception) {
        return ResponseEntity.status(exception.getStatus())
                .body(new ErrorDto(exception.getMessage()));
    }

    @ExceptionHandler(value = { MissingServletRequestParameterException.class })
    public ResponseEntity<ErrorDto> handleMissingRequiredParameters(MissingServletRequestParameterException exception) {
        return ResponseEntity.status(400)
                .body(new ErrorDto(exception.getMessage()));
    }

    @ExceptionHandler(value = { InvalidDataAccessApiUsageException.class })
    public ResponseEntity<ErrorDto> handleMissingRequiredParameters(InvalidDataAccessApiUsageException exception) {
        return ResponseEntity.status(400)
                .body(new ErrorDto(exception.getMessage()));
    }

    @ExceptionHandler(value = { Exception.class })
    @ResponseBody
    public ResponseEntity<ErrorDto> handleOtherExceptions(Exception exception) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new ErrorDto(exception.getMessage()));
    }
}
