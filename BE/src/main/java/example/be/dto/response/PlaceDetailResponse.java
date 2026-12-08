package example.be.dto.response;

import example.be.domain.Place;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

// 장소 상세 응답 (상세 조회, 장소 등록 응답). 목록 필드 + 메모
@Getter
@Builder
@AllArgsConstructor
public class PlaceDetailResponse {
    private Long id;
    private String kakaoPlaceId;
    private String name;
    private String region;
    private String address;
    private Double latitude;
    private Double longitude;
    private String imageUrl;
    private List<String> tags;
    private boolean visited;
    private String memo;
    private LocalDateTime createdAt;

    public static PlaceDetailResponse from(Place place) {
        return PlaceDetailResponse.builder()
                .id(place.getId())
                .kakaoPlaceId(place.getKakaoPlaceId())
                .name(place.getName())
                .region(place.getRegion())
                .address(place.getAddress())
                .latitude(place.getLatitude())
                .longitude(place.getLongitude())
                .imageUrl(place.getImageUrl())
                .tags(new ArrayList<>(place.getTags()))
                .visited(place.isVisited())
                .memo(place.getMemo())
                .createdAt(place.getCreatedAt())
                .build();
    }
}
