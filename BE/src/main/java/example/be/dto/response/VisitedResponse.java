package example.be.dto.response;

import example.be.domain.Place;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

@Getter
@AllArgsConstructor
@Builder
public class VisitedResponse {
    private Long id;
    private boolean visited;

    public static VisitedResponse from(Place dto){
        return VisitedResponse.builder()
                .id(dto.getId())
                .visited(dto.isVisited())
                .build();
    }
}
// id와 방문 여부를 돌려준다.
