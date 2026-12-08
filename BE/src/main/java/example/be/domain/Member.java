package example.be.domain;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@EntityListeners(AuditingEntityListener.class)
public class Member {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String email;

    // BCrypt로 암호화된 값을 저장한다. (원래 비밀번호는 저장하지 않음)
    @Column(nullable = false)
    private String password;

    @CreatedDate
    private LocalDateTime createdAt;

    // mappedBy에는 Place 엔티티의 "필드 이름"을 적는다. (Place의 member 필드)
    @OneToMany(mappedBy = "member", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Place> places = new ArrayList<>();

    public Member(String email, String password) {
        this.email = email;
        this.password = password;
    }
}
