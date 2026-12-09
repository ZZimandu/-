package example.be.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

@Configuration
public class SecurityConfig {

    // 프론트 주소 (개발: http://localhost:3000). 여러 개면 쉼표로 구분
    @Value("${cors.allowed-origins}")
    private List<String> allowedOrigins;

    // 비밀번호 암호화에 사용 (AuthService에서 주입받음)
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                // 세션 로그인. 로그인은 AuthController가 직접 처리하므로 폼 로그인, 기본 로그인 창은 끈다.
                // CSRF는 우선 끄고, SameSite 쿠키로 다른 사이트의 요청을 막는다.
                .csrf(csrf -> csrf.disable())
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))
                .formLogin(form -> form.disable())
                .httpBasic(basic -> basic.disable())
                // 필요할 때(로그인할 때)만 세션을 만든다. 로그인 정보는 세션(JSESSIONID)에 저장된다.
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.IF_REQUIRED))

                // 회원가입, 로그인, 로그아웃은 로그인 없이 호출 가능. 나머지(내 정보 포함)는 로그인 필요.
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/api/auth/signup", "/api/auth/login", "/api/auth/logout").permitAll()
                        // 에러 응답 경로. 막아두면 404, 500 같은 에러도 전부 401로 보인다.
                        .requestMatchers("/error").permitAll()
                        // 업로드한 이미지는 <img> 태그로 불러오므로 로그인 없이 허용
                        .requestMatchers("/images/**").permitAll()
                        // Swagger 문서 화면
                        .requestMatchers("/swagger-ui/**", "/swagger-ui.html", "/v3/api-docs/**").permitAll()
                        .anyRequest().authenticated()
                )

                // 로그인하지 않았거나 세션이 만료됐을 때 401과 명세의 에러 형식으로 응답
                .exceptionHandling(ex -> ex
                        .authenticationEntryPoint((request, response, authException) -> {
                            response.setStatus(401);
                            response.setContentType("application/json;charset=UTF-8");
                            response.getWriter().write("{\"message\":\"인증이 필요합니다.\"}");
                        })
                );

        return http.build();
    }

    // 프론트(다른 포트)에서 API를 호출할 수 있게 허용
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOrigins(allowedOrigins);
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        config.setAllowedHeaders(List.of("Content-Type"));
        // 다른 출처(프론트)에서 쿠키(JSESSIONID)를 주고받으려면 필요. 프론트도 withCredentials: true 로 요청해야 한다.
        config.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/api/**", config);
        return source;
    }
}
