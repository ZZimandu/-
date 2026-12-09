package example.be.service;

import example.be.domain.Member;
import example.be.dto.request.LoginRequest;
import example.be.dto.request.SignupRequest;
import example.be.dto.response.MeResponse;
import example.be.dto.response.SignupResponse;
import example.be.exception.CustomException;
import example.be.repository.MemberRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AuthService {

    private final MemberRepository memberRepository;
    private final PasswordEncoder passwordEncoder;

    // 회원가입
    @Transactional
    public SignupResponse signup(SignupRequest request) {
        // 1. 이미 가입된 이메일이면 409
        if (memberRepository.existsByEmail(request.getEmail())) {
            throw new CustomException(HttpStatus.CONFLICT, "이미 가입된 이메일입니다.");
        }

        // 2. 비밀번호를 암호화해서 저장
        String encodedPassword = passwordEncoder.encode(request.getPassword());
        Member member = new Member(request.getEmail(), encodedPassword);
        Member savedMember = memberRepository.save(member);

        // 3. id와 email만 돌려준다 (비밀번호는 응답에 넣지 않음)
        return SignupResponse.from(savedMember);
    }

    // 로그인. 이메일·비밀번호가 맞으면 회원을 돌려준다. 세션 저장은 컨트롤러에서 한다.
    public Member login(LoginRequest request) {
        // 1. 이메일로 회원 찾기. 없으면 401
        Member member = memberRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new CustomException(HttpStatus.UNAUTHORIZED, "이메일 또는 비밀번호가 일치하지 않습니다."));

        // 2. 입력한 비밀번호와 저장된 암호화 값 비교. 다르면 401
        if (!passwordEncoder.matches(request.getPassword(), member.getPassword())) {
            throw new CustomException(HttpStatus.UNAUTHORIZED, "이메일 또는 비밀번호가 일치하지 않습니다.");
        }

        return member;
    }

    // 내 정보 조회. 세션의 회원 id로 DB를 다시 조회한다 (탈퇴한 회원이면 401)
    public MeResponse me(Long memberId) {
        Member member = memberRepository.findById(memberId)
                .orElseThrow(() -> new CustomException(HttpStatus.UNAUTHORIZED, "인증이 필요합니다."));
        return new MeResponse(member.getId(), member.getEmail());
    }
}
