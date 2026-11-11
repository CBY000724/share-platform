package com.example.project.member.repository;

import com.example.project.member.entity.MemberEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface MemberRepository extends JpaRepository<MemberEntity, Long> {
    // 회원이 없을 수도 있으므로 Optional로 결과를 받습니다.
    Optional<MemberEntity> findByUsername(String username);

    // 동일한 아이디가 있으면 true를 반환합니다.
    boolean existsByUsername(String username);
}
