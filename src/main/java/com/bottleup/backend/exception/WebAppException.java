package com.bottleup.backend.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public class WebAppException extends RuntimeException {

    private final HttpStatus status;

    public WebAppException(final String message, final HttpStatus status) {
        super(message);
        this.status = status;
    }
}
