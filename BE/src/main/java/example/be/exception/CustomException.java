package example.be.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

// 서비스에서 상태 코드와 메시지를 함께 던질 때 사용하는 예외
@Getter
public class CustomException extends RuntimeException {

    private final HttpStatus status;

    public CustomException(HttpStatus status, String message) {
        super(message);
        this.status = status;
    }
}
