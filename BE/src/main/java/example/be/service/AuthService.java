package example.be.service;

import example.be.domain.Member;
import example.be.dto.request.LoginRequest;
import example.be.dto.request.SignupRequest;
import example.be.dto.response.LoginResponse;
import example.be.dto.response.SignupResponse;
import example.be.exception.CustomException;
import example.be.jwt.JwtProvider;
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
    private final JwtProvider jwtProvider;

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

    // 로그인
    public LoginResponse login(LoginRequest request) {
        // 1. 이메일로 회원 찾기. 없으면 401
        Member member = memberRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new CustomException(HttpStatus.UNAUTHORIZED, "이메일 또는 비밀번호가 일치하지 않습니다."));

        // 2. 입력한 비밀번호와 저장된 암호화 값 비교. 다르면 401
        if (!passwordEncoder.matches(request.getPassword(), member.getPassword())) {
            throw new CustomException(HttpStatus.UNAUTHORIZED, "이메일 또는 비밀번호가 일치하지 않습니다.");
        }

        // 3. 토큰 발급
        String token = jwtProvider.createToken(member.getId());
        return new LoginResponse(token, member.getId(), member.getEmail());
    }
}
