package example.be.repository;

import example.be.domain.Member;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface MemberRepository extends JpaRepository<Member, Long> {

    // 회원가입: 이미 가입된 이메일인지 확인
    boolean existsByEmail(String email);

    // 로그인: 이메일로 회원 찾기
    Optional<Member> findByEmail(String email);
}
