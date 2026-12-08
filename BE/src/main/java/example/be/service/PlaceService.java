package example.be.service;

import example.be.domain.Member;
import example.be.domain.Place;
import example.be.dto.request.MemoUpdateRequest;
import example.be.dto.request.PlaceCreateRequest;
import example.be.dto.request.PlaceSearchCondition;
import example.be.dto.request.VisitedUpdateRequest;
import example.be.dto.response.MemoResponse;
import example.be.dto.response.PlaceDetailResponse;
import example.be.dto.response.PlaceSummaryResponse;
import example.be.dto.response.VisitedResponse;
import example.be.exception.CustomException;
import example.be.repository.MemberRepository;
import example.be.repository.PlaceRepository;
import example.be.storage.ImageStorage;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)   // 기본은 읽기 전용, 데이터를 바꾸는 메서드에만 @Transactional
public class PlaceService {

    private final PlaceRepository placeRepository;
    private final MemberRepository memberRepository;
    private final ImageStorage imageStorage;

    // 장소 등록
    @Transactional
    public PlaceDetailResponse create(Long memberId, PlaceCreateRequest request) {
        // 1. 이미 찜한 장소면 409
        if (placeRepository.existsByMemberIdAndKakaoPlaceId(memberId, request.getKakaoPlaceId())) {
            throw new CustomException(HttpStatus.CONFLICT, "이미 찜한 장소입니다.");
        }

        Member member = memberRepository.findById(memberId)
                .orElseThrow(() -> new CustomException(HttpStatus.UNAUTHORIZED, "회원 정보를 찾을 수 없습니다."));

        // 2. 이미지가 있으면 저장하고 URL 받기
        String imageUrl = null;
        if (request.getImage() != null && !request.getImage().isEmpty()) {
            imageUrl = imageStorage.save(request.getImage());
        }

        // 3. 태그가 안 오면 빈 리스트
        List<String> tags = new ArrayList<>();
        if (request.getTags() != null) {
            tags.addAll(request.getTags());
        }

        Place place = Place.builder()
                .member(member)
                .kakaoPlaceId(request.getKakaoPlaceId())
                .name(request.getName())
                .region(request.getRegion())
                .address(request.getAddress())
                .latitude(request.getLatitude())
                .longitude(request.getLongitude())
                .imageUrl(imageUrl)
                .tags(tags)
                .build();

        Place savedPlace = placeRepository.save(place);
        return PlaceDetailResponse.from(savedPlace);
    }

    // 장소 목록·검색 (조건이 없으면 전체, 결과가 없으면 빈 리스트)
    public List<PlaceSummaryResponse> search(Long memberId, PlaceSearchCondition condition) {
        List<Place> places = placeRepository.search(
                memberId,
                emptyToNull(condition.getKeyword()),
                emptyToNull(condition.getRegion()),
                emptyToNull(condition.getTag()),
                condition.getVisited(),
                toSort(condition.getSort())
        );

        return places.stream()
                .map(PlaceSummaryResponse::from)
                .toList();
    }

    // 장소 상세
    public PlaceDetailResponse getDetail(Long memberId, Long placeId) {
        Place place = findMyPlace(memberId, placeId);
        return PlaceDetailResponse.from(place);
    }

    // 방문 상태 변경
    @Transactional
    public VisitedResponse updateVisited(Long memberId, Long placeId, VisitedUpdateRequest request) {
        Place place = findMyPlace(memberId, placeId);
        place.changeVisited(request.getVisited());
        // save()를 부르지 않아도 트랜잭션이 끝날 때 변경 내용이 DB에 반영된다. (변경 감지)
        return VisitedResponse.from(place);
    }

    // 메모 작성·수정 (빈 문자열이면 삭제)
    @Transactional
    public MemoResponse updateMemo(Long memberId, Long placeId, MemoUpdateRequest request) {
        Place place = findMyPlace(memberId, placeId);
        place.changeMemo(request.getMemo());
        return MemoResponse.from(place);
    }

    // 장소 삭제 (태그는 JPA가 같이 지워준다)
    @Transactional
    public void delete(Long memberId, Long placeId) {
        Place place = findMyPlace(memberId, placeId);
        placeRepository.delete(place);
        imageStorage.delete(place.getImageUrl());
    }

    // 내 장소 찾기. 없거나 남의 장소면 404
    private Place findMyPlace(Long memberId, Long placeId) {
        return placeRepository.findByIdAndMemberId(placeId, memberId)
                .orElseThrow(() -> new CustomException(HttpStatus.NOT_FOUND, "장소를 찾을 수 없습니다."));
    }

    // sort 값을 정렬 조건으로 바꾼다.
    private Sort toSort(String sort) {
        if (sort == null || sort.equals("latest")) {
            return Sort.by(Sort.Direction.DESC, "createdAt").and(Sort.by(Sort.Direction.DESC, "id"));
        }
        if (sort.equals("oldest")) {
            return Sort.by(Sort.Direction.ASC, "createdAt").and(Sort.by(Sort.Direction.ASC, "id"));
        }
        if (sort.equals("name")) {
            return Sort.by(Sort.Direction.ASC, "name").and(Sort.by(Sort.Direction.ASC, "id"));
        }
        throw new CustomException(HttpStatus.BAD_REQUEST, "sort는 latest, oldest, name 중 하나여야 합니다.");
    }

    // 검색창이 비어 있으면 조건을 무시하도록 null로 바꾼다.
    private String emptyToNull(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }
}
