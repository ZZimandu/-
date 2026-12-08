package example.be.jwt;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

// 요청마다 한 번씩 실행되어 Authorization 헤더의 토큰을 확인한다.
// 토큰이 올바르면 "로그인한 회원"으로 등록하고, 아니면 그냥 넘긴다. (막는 건 SecurityConfig가 함)
@RequiredArgsConstructor
public class JwtFilter extends OncePerRequestFilter {

    private final JwtProvider jwtProvider;

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {

        String header = request.getHeader("Authorization");

        if (header != null && header.startsWith("Bearer ")) {
            String token = header.substring(7); // "Bearer " 뒤의 토큰만 자르기

            if (jwtProvider.validateToken(token)) {
                Long memberId = jwtProvider.getMemberId(token);

                // principal 자리에 회원 id를 넣는다.
                // 컨트롤러에서 @AuthenticationPrincipal Long memberId 로 꺼낼 수 있다.
                UsernamePasswordAuthenticationToken authentication =
                        new UsernamePasswordAuthenticationToken(memberId, null, List.of());
                SecurityContextHolder.getContext().setAuthentication(authentication);
            }
        }

        filterChain.doFilter(request, response);
    }
}
