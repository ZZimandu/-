package example.be.exception;

import example.be.dto.response.ErrorResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.BindException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.multipart.MaxUploadSizeExceededException;

// 모든 컨트롤러에서 발생한 예외를 { "message": "..." } 형태로 바꿔서 응답한다.
@RestControllerAdvice
public class GlobalExceptionHandler {

    // 서비스에서 직접 던진 예외 (401, 404, 409 등)
    @ExceptionHandler(CustomException.class)
    public ResponseEntity<ErrorResponse> handleCustom(CustomException e) {
        return ResponseEntity.status(e.getStatus())
                .body(new ErrorResponse(e.getMessage()));
    }

    // @Valid 검증 실패 (이메일 형식 오류, 비밀번호 길이 등) -> 400
    // MethodArgumentNotValidException 도 BindException 을 상속하므로 함께 처리된다.
    @ExceptionHandler(BindException.class)
    public ResponseEntity<ErrorResponse> handleValidation(BindException e) {
        FieldError error = e.getBindingResult().getFieldErrors().get(0);

        // 타입이 안 맞아서 값을 넣지 못한 경우 (예: image에 파일 대신 빈 문자열, latitude에 "abc")
        // 스프링 내부 메시지 대신 알아보기 쉬운 문장으로 바꾼다.
        String message = error.getDefaultMessage();
        if (error.isBindingFailure()) {
            message = error.getField() + " 값이 올바르지 않습니다.";
        }

        return ResponseEntity.badRequest()
                .body(new ErrorResponse(message));
    }

    // JSON 형식이 잘못됐을 때 (예: visited에 "abc") -> 400
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse> handleNotReadable(HttpMessageNotReadableException e) {
        return ResponseEntity.badRequest()
                .body(new ErrorResponse("요청 형식이 올바르지 않습니다."));
    }

    // 주소의 값 타입이 틀렸을 때 (예: /api/places/abc) -> 400
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErrorResponse> handleTypeMismatch(MethodArgumentTypeMismatchException e) {
        return ResponseEntity.badRequest()
                .body(new ErrorResponse(e.getName() + " 값이 올바르지 않습니다."));
    }

    // 이미지 용량 초과 -> 400
    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<ErrorResponse> handleFileSize(MaxUploadSizeExceededException e) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(new ErrorResponse("이미지는 5MB 이하만 올릴 수 있습니다."));
    }
}
