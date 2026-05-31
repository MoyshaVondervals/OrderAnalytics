package org.moysha.orderanalytics.exceptions;

import org.moysha.orderanalytics.domain.dto.ApiError;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class ApiExceptionHandler {

    @ExceptionHandler(ProjectNotImplementedException.class)
    @ResponseStatus(HttpStatus.NOT_IMPLEMENTED)
    public ApiError handleNotImplemented(ProjectNotImplementedException exception) {
        return new ApiError("Не реализованно", exception.getMessage());
    }
}
