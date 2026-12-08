package example.be.domain;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@EntityListeners(AuditingEntityListener.class)
// 같은 회원이 같은 카카오 장소를 두 번 저장하지 못하게 막는다.
@Table(uniqueConstraints = @UniqueConstraint(columnNames = {"member_id", "kakao_place_id"}))
public class Place {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // 이 장소를 저장한 회원
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "member_id", nullable = false)
    private Member member;

    // 카카오맵 검색 결과의 장소 id
    @Column(nullable = false)
    private String kakaoPlaceId;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(nullable = false, length = 50)
    private String region;

    private String address;

    @Column(nullable = false)
    private Double latitude;   // 위도 (카카오 응답의 y)

    @Column(nullable = false)
    private Double longitude;  // 경도 (카카오 응답의 x)

    private String imageUrl;

    @Builder.Default
    private boolean visited = false;

    @Column(length = 500)
    private String memo;

    @CreatedDate
    private LocalDateTime createdAt;

    // 태그는 place_tag 테이블에 한 줄씩 저장된다.
    @ElementCollection
    @CollectionTable(name = "place_tag", joinColumns = @JoinColumn(name = "place_id"))
    @Column(name = "name", length = 20, nullable = false)
    @Builder.Default
    private List<String> tags = new ArrayList<>();

    // 방문 여부 변경
    public void changeVisited(boolean visited) {
        this.visited = visited;
    }

    // 메모 변경 (빈 문자열이면 메모 삭제)
    public void changeMemo(String memo) {
        if (memo == null || memo.isBlank()) {
            this.memo = null;
        } else {
            this.memo = memo;
        }
    }
}
