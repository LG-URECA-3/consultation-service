package team.sangbu3jo.apimodule.support.error;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import team.sangbu3jo.apimodule.support.api.ApiError;
import team.sangbu3jo.apimodule.support.api.ApiResponse;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ApiException.class)
    public ResponseEntity<ApiResponse<Void>> handle(ApiException e) {

        ErrorCode ec = e.getErrorCode();

        ApiError error = new ApiError(
                ec.getCode(),
                ec.getMessage(),
                e.getDetails()
        );

        return ResponseEntity
                .status(ec.getHttpStatus())
                .body(ApiResponse.fail(error));
    }
}