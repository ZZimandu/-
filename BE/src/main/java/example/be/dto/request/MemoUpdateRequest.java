package example.be.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class MemoUpdateRequest {
    @NotNull
    @Size(max = 500)
    private String memo;
}
// 메모를 생성, 수정한다. 최대 500글자이다.
