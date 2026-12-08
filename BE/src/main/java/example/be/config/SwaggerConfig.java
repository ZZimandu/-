package example.be.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

// Swagger 문서 설정
// 서버 실행 후 http://localhost:8080/swagger-ui/index.html 에서 확인
@Configuration
public class SwaggerConfig {

    private static final String JWT_SCHEME = "JWT";

    @Bean
    public OpenAPI openAPI() {
        // 화면 오른쪽 위 Authorize 버튼에 토큰을 넣으면 모든 요청에 Authorization: Bearer {토큰} 이 붙는다.
        SecurityScheme jwtScheme = new SecurityScheme()
                .type(SecurityScheme.Type.HTTP)
                .scheme("bearer")
                .bearerFormat("JWT");

        return new OpenAPI()
                .info(new Info()
                        .title("찜만두 API")
                        .description("가고 싶은 장소를 찜하고 방문 여부를 관리하는 서비스의 API 문서")
                        .version("v1"))
                .components(new Components().addSecuritySchemes(JWT_SCHEME, jwtScheme))
                .addSecurityItem(new SecurityRequirement().addList(JWT_SCHEME));
    }
}
