package example.be.dto.response;

import example.be.domain.Place;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class MemoResponse {
    private Long id;
    private String memo;

    public static MemoResponse from(Place place) {
        return new MemoResponse(place.getId(), place.getMemo());
    }
}
// id와 memo를 반환한다.
