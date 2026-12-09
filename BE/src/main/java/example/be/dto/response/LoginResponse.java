package example.be.dto.response;


import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class LoginResponse {
    private Long memberId;
    private String email;
}
// 로그인한 회원 id와 이메일을 돌려준다. (세션 ID는 JSESSIONID 쿠키로 전달)
