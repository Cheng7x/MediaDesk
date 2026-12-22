package cheng7.mediadesk.exception;

import cheng7.mediadesk.auth.ApiError;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.jdbc.CannotGetJdbcConnectionException;
import org.springframework.transaction.CannotCreateTransactionException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.net.ConnectException;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    private ResponseEntity<ApiError> error(
        int status,
        String code,
        String message
    ) {
        return ResponseEntity.status(status).body(
            new ApiError(
                code,
                message,
                MDC.get("requestId")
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
        log.error("数据库完整性异常，异常类型={}", exception.getClass().getSimpleName());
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
        log.error("非法状态，异常类型={}", exception.getClass().getSimpleName());
        return error(
            500,
            "INTERNAL_ERROR",
            "服务器内部错误"
        );
    }

    @ExceptionHandler(CannotCreateTransactionException.class)
    public ResponseEntity<ApiError> handleTransactionCreationFailure(
        CannotCreateTransactionException exception
    ) {
        if (exception.getMostSpecificCause() instanceof ConnectException) {
            log.error("数据库连接异常，异常类型={}", exception.getClass().getSimpleName());
            return error(
                503,
                "SERVICE_UNAVAILABLE",
                "服务暂时不可用"
            );
        }
        else {
            log.error("数据库创建业务异常，异常类型={}", exception.getClass().getSimpleName());
            return error(
                500,
                "INTERNAL_ERROR",
                "服务器创建业务异常"
            );
        }
    }

    @ExceptionHandler(InvalidQueryException.class)
    public ResponseEntity<ApiError> handleInvalidQuery(
        InvalidQueryException exception
    ) {
        log.error("查询参数不合法，异常类型={}", exception.getClass().getSimpleName());
        return error(
            400,
            "INVALID_QUERY",
            "查询参数不合法"
        );
    }

    @ExceptionHandler(CannotGetJdbcConnectionException.class)
    public ResponseEntity<ApiError> handleJdbcConnectionFailure(
        CannotGetJdbcConnectionException exception
    ) {
        if (exception.getMostSpecificCause() instanceof ConnectException) {
            log.error("连接失败，异常类型={}", exception.getClass().getSimpleName());
            return error(
                503,
                "SERVICE_UNAVAILABLE",
                "服务器暂时不可用"
            );
        } else {
            log.error("数据库异常，异常类型={}", exception.getClass().getSimpleName());
            return error(
                500,
                "INTERNAL_ERROR",
                "服务器暂时不可用"
            );
        }
    }

}
