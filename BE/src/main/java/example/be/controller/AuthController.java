package example.be.controller;

import example.be.domain.Member;
import example.be.dto.request.LoginRequest;
import example.be.dto.request.SignupRequest;
import example.be.dto.response.LoginResponse;
import example.be.dto.response.MeResponse;
import example.be.dto.response.SignupResponse;
import example.be.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Tag(name = "인증", description = "회원가입, 로그인, 로그아웃, 내 정보")
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    // 로그인 정보를 세션에 저장/조회하는 저장소. SecurityConfig와 같은 방식(HttpSession)을 쓴다.
    private final SecurityContextRepository securityContextRepository = new HttpSessionSecurityContextRepository();

    // POST /api/auth/signup -> 201 Created
    @Operation(summary = "회원가입")
    @PostMapping("/signup")
    public ResponseEntity<SignupResponse> signup(@Valid @RequestBody SignupRequest request) {
        SignupResponse response = authService.signup(request); // authService에 있는 signup 함수를 호출
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // POST /api/auth/login -> 200 OK + Set-Cookie: JSESSIONID
    @Operation(summary = "로그인 (세션 생성, JSESSIONID 쿠키 발급)")
    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest request,
                                               HttpServletRequest httpRequest,
                                               HttpServletResponse httpResponse) {
        // 1. 이메일·비밀번호 확인. 틀리면 401
        Member member = authService.login(request);

        // 2. 세션 생성. 이미 세션이 있었다면 ID를 새로 바꾼다 (세션 고정 공격 방지)
        httpRequest.getSession();
        httpRequest.changeSessionId();

        // 3. "이 세션은 member.getId() 회원이 로그인했다"를 세션에 저장
        //    이후 요청은 JSESSIONID 쿠키로 이 정보를 찾고, 컨트롤러에서 @AuthenticationPrincipal Long memberId 로 꺼낸다.
        UsernamePasswordAuthenticationToken authentication =
                new UsernamePasswordAuthenticationToken(member.getId(), null, List.of());
        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(authentication);
        SecurityContextHolder.setContext(context);
        securityContextRepository.saveContext(context, httpRequest, httpResponse);

        return ResponseEntity.ok(new LoginResponse(member.getId(), member.getEmail()));
    }

    // POST /api/auth/logout -> 204 No Content
    @Operation(summary = "로그아웃 (세션 삭제)")
    @PostMapping("/logout")
    public ResponseEntity<Void> logout(HttpServletRequest httpRequest) {
        HttpSession session = httpRequest.getSession(false); // 세션이 없으면 새로 만들지 않는다
        if (session != null) {
            session.invalidate();
        }
        SecurityContextHolder.clearContext();
        return ResponseEntity.noContent().build();
    }

    // GET /api/auth/me -> 200 OK (로그인 안 했으면 401)
    @Operation(summary = "내 정보 조회 (id, email)")
    @GetMapping("/me")
    public ResponseEntity<MeResponse> me(@AuthenticationPrincipal Long memberId) {
        return ResponseEntity.ok(authService.me(memberId));
    }
}
