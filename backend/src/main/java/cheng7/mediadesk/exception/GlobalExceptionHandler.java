package cheng7.mediadesk.exception;

import cheng7.mediadesk.auth.ApiError;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.UUID;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private ResponseEntity<ApiError> error(
        int status,
        String code,
        String message
    ) {
        return ResponseEntity.status(status).body(
            new ApiError(
                code,
                message,
                UUID.randomUUID().toString()
            )
        );
    }

    @ExceptionHandler({
        InvalidBodyException.class,
        HttpMessageNotReadableException.class
    })
    public ResponseEntity<ApiError> handleInvalidBody(
        Exception exception
    ) {
        return error(
            400,
            "INVALID_BODY",
            "请求参数不合法"
        );
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ApiError> handleDataIntegrityViolation(
        DataIntegrityViolationException exception
    ) {
        return error(
            500,
            "INTERNAL_ERROR",
            "服务器内部错误"
        );
    }

    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<ApiError> handleIllegalState(
        IllegalStateException exception
    ) {
        return error(
            500,
            "INTERNAL_ERROR",
            "服务器内部错误"
        );
    }

}
