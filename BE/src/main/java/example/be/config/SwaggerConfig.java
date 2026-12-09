package example.be.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

// Swagger 문서 설정
// 서버 실행 후 http://localhost:8080/swagger-ui/index.html 에서 확인
// 세션 로그인: Swagger에서 /api/auth/login 을 먼저 실행하면 브라우저에 JSESSIONID 쿠키가 저장되어 다른 API도 호출된다.
@Configuration
public class SwaggerConfig {

    @Bean
    public OpenAPI openAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("찜만두 API")
                        .description("가고 싶은 장소를 찜하고 방문 여부를 관리하는 서비스의 API 문서")
                        .version("v1"));
    }
}
