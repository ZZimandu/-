package example.be.repository;

import example.be.domain.Place;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface PlaceRepository extends JpaRepository<Place, Long> {

    // 장소 등록: 이미 찜한 장소인지 확인
    boolean existsByMemberIdAndKakaoPlaceId(Long memberId, String kakaoPlaceId);

    // 상세·수정·삭제: 내 장소만 찾기 (남의 장소면 비어 있음 -> 404)
    Optional<Place> findByIdAndMemberId(Long id, Long memberId);

    // 목록·검색: 값이 null인 조건은 무시한다.
    // 정렬은 서비스에서 Sort로 넘겨준다.
    @Query("""
            SELECT p FROM Place p
            WHERE p.member.id = :memberId
              AND (:keyword IS NULL OR p.name LIKE CONCAT('%', :keyword, '%'))
              AND (:region IS NULL OR p.region LIKE CONCAT('%', :region, '%'))
              AND (:tag IS NULL OR :tag MEMBER OF p.tags)
              AND (:visited IS NULL OR p.visited = :visited)
            """)
    List<Place> search(@Param("memberId") Long memberId,
                       @Param("keyword") String keyword,
                       @Param("region") String region,
                       @Param("tag") String tag,
                       @Param("visited") Boolean visited,
                       Sort sort);
}
