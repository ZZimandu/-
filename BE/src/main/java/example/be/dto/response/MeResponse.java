package example.be.dto.response;

import lombok.AllArgsConstructor;
import lombok.Getter;

// 로그인한 회원 정보 (GET /api/auth/me)
@Getter
@AllArgsConstructor
public class MeResponse {
    private Long memberId;
    private String email;
}
