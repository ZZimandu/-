package example.be.controller;

import example.be.dto.request.MemoUpdateRequest;
import example.be.dto.request.PlaceCreateRequest;
import example.be.dto.request.PlaceSearchCondition;
import example.be.dto.request.VisitedUpdateRequest;
import example.be.dto.response.MemoResponse;
import example.be.dto.response.PlaceDetailResponse;
import example.be.dto.response.PlaceSummaryResponse;
import example.be.dto.response.VisitedResponse;
import example.be.service.PlaceService;
import io.swagger.v3.oas.annotations.Operation;
import org.springdoc.core.annotations.ParameterObject;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

// @AuthenticationPrincipal Long memberId : JwtFilter가 토큰에서 꺼내 넣어 둔 로그인 회원 id
@Tag(name = "장소", description = "장소 찜하기, 조회, 방문 여부, 메모")
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/places")
public class PlaceController {

    private final PlaceService placeService;

    // 장소 등록 (multipart/form-data) -> 201
    @Operation(summary = "장소 등록")
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<PlaceDetailResponse> create(@AuthenticationPrincipal Long memberId,
                                                      @Valid @ModelAttribute PlaceCreateRequest request) {
        PlaceDetailResponse response = placeService.create(memberId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // 장소 목록·검색 -> 200
    // 예: /api/places?keyword=카페&visited=false&sort=name
    @Operation(summary = "장소 목록·검색")
    @GetMapping
    public ResponseEntity<List<PlaceSummaryResponse>> search(@AuthenticationPrincipal Long memberId,
                                                             @ParameterObject @ModelAttribute PlaceSearchCondition condition) {
        return ResponseEntity.ok(placeService.search(memberId, condition));
    }

    // 장소 상세 -> 200
    @Operation(summary = "장소 상세")
    @GetMapping("/{id}")
    public ResponseEntity<PlaceDetailResponse> getDetail(@AuthenticationPrincipal Long memberId,
                                                         @PathVariable Long id) {
        return ResponseEntity.ok(placeService.getDetail(memberId, id));
    }

    // 방문 상태 변경 -> 200
    @Operation(summary = "방문 여부 변경")
    @PatchMapping("/{id}/visited")
    public ResponseEntity<VisitedResponse> updateVisited(@AuthenticationPrincipal Long memberId,
                                                         @PathVariable Long id,
                                                         @Valid @RequestBody VisitedUpdateRequest request) {
        return ResponseEntity.ok(placeService.updateVisited(memberId, id, request));
    }

    // 메모 작성·수정 -> 200
    @Operation(summary = "메모 작성·수정 (빈 문자열이면 삭제)")
    @PutMapping("/{id}/memo")
    public ResponseEntity<MemoResponse> updateMemo(@AuthenticationPrincipal Long memberId,
                                                   @PathVariable Long id,
                                                   @Valid @RequestBody MemoUpdateRequest request) {
        return ResponseEntity.ok(placeService.updateMemo(memberId, id, request));
    }

    // 장소 삭제 -> 204
    @Operation(summary = "장소 삭제")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@AuthenticationPrincipal Long memberId,
                                       @PathVariable Long id) {
        placeService.delete(memberId, id);
        return ResponseEntity.noContent().build();
    }
}
