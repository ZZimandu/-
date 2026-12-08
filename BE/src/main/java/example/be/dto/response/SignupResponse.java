package example.be.dto.response;

import example.be.domain.Member;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
@AllArgsConstructor
public class SignupResponse {
    private Long id;
    private String email;

    public static SignupResponse from(Member member) {
        return SignupResponse.builder()
                .id(member.getId())
                .email(member.getEmail())
                .build();
    }
}
// 회원가입 후 id와 email 반환