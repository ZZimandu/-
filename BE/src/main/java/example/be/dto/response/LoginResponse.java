package example.be.dto.response;


import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class LoginResponse {
    private String accessToken;
    private Long memberId;
    private String email;
}
// accessToken과 회원 id, 이메일을 돌려준다.
