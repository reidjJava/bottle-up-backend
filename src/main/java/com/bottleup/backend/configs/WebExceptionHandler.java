package com.bottleup.backend.configs;

import com.bottleup.backend.dto.ErrorDto;
import com.bottleup.backend.exception.WebAppException;
import org.springframework.dao.InvalidDataAccessApiUsageException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.server.ServerWebInputException;
import reactor.core.publisher.Mono;

@ControllerAdvice
public class WebExceptionHandler {

    @ExceptionHandler(value = { WebAppException.class })
    @ResponseBody
    public Mono<ResponseEntity<ErrorDto>> handleWebAppException(WebAppException exception) {
        ErrorDto errorDto = new ErrorDto(exception.getMessage());
        return Mono.just(ResponseEntity.status(exception.getStatus()).body(errorDto));
    }

    @ExceptionHandler(value = { ServerWebInputException.class })
    public Mono<ResponseEntity<ErrorDto>> handleServerWebInputException(ServerWebInputException exception) {
        ErrorDto errorDto = new ErrorDto(exception.getReason());
        return Mono.just(ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorDto));
    }

    @ExceptionHandler(value = { InvalidDataAccessApiUsageException.class })
    public Mono<ResponseEntity<ErrorDto>> handleInvalidDataAccessApiUsageException(InvalidDataAccessApiUsageException exception) {
        ErrorDto errorDto = new ErrorDto(exception.getMessage());
        return Mono.just(ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorDto));
    }

    @ExceptionHandler(value = { Exception.class })
    @ResponseBody
    public Mono<ResponseEntity<ErrorDto>> handleOtherExceptions(Exception exception) {
        ErrorDto errorDto = new ErrorDto(exception.getMessage());
        return Mono.just(ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorDto));
    }
}
