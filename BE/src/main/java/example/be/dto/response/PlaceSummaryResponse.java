package example.be.dto.response;

import example.be.domain.Place;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

// 장소 목록 응답 (메인 리스트, 지도 마커). 메모는 넣지 않는다.
@Getter
@Builder
@AllArgsConstructor
public class PlaceSummaryResponse {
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
    private LocalDateTime createdAt;

    public static PlaceSummaryResponse from(Place place) {
        return PlaceSummaryResponse.builder()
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
                .createdAt(place.getCreatedAt())
                .build();
    }
}
