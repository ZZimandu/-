package example.be.dto.request;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

// 장소 목록·검색 조건 (쿼리 파라미터). 모두 선택이고, 없으면 그 조건은 무시한다.
@Getter
@Setter
@NoArgsConstructor
public class PlaceSearchCondition {
    private String keyword;           // 장소 이름 검색
    private String region;            // 지역 검색
    private String tag;               // 태그 검색
    private Boolean visited;          // true 방문함, false 안 함, null이면 전체
    private String sort = "latest";   // latest(기본), oldest, name
}
