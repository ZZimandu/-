package example.be.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.List;

// 장소 등록 요청 (multipart/form-data)
// 프론트가 카카오맵 키워드 검색으로 고른 장소의 값을 그대로 보낸다.
@Getter
@Setter
@NoArgsConstructor
public class PlaceCreateRequest {

    @NotBlank(message = "카카오 장소 id는 필수입니다.")
    private String kakaoPlaceId;

    @NotBlank(message = "장소 이름은 필수입니다.")
    @Size(max = 100, message = "장소 이름은 100자 이하여야 합니다.")
    private String name;

    @NotBlank(message = "지역은 필수입니다.")
    @Size(max = 50, message = "지역은 50자 이하여야 합니다.")
    private String region;

    private String address;

    @NotNull(message = "위도는 필수입니다.")
    private Double latitude;

    @NotNull(message = "경도는 필수입니다.")
    private Double longitude;

    @Size(max = 2, message = "태그는 최대 2개까지 등록할 수 있습니다.")
    private List<String> tags = new ArrayList<>();

    // 선택. 없으면 imageUrl은 null
    private MultipartFile image;
}
