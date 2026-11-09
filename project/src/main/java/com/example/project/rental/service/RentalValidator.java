package com.example.project.rental.service;

import com.example.project.member.entity.MemberEntity;
import com.example.project.member.repository.MemberRepository;
import com.example.project.rental.entity.RentalEntity;
import com.example.project.rental.repository.RentalRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
public class RentalValidator {
    // 검증 관련 로직 임시 클래스
    private final MemberRepository memberRepository;
    private final RentalRepository rentalRepository;

    // 대여신청서 수정 관련 검증
    @Transactional
    public RentalEntity rentalRequestValidator(Long rentalId,String username){
        // 1. 로그인 ID로 회원 조회
        MemberEntity member = memberRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("회원을 찾을 수 없습니다."));

        // 2. 대여 신청 내역 조회
        RentalEntity rental = rentalRepository.findById(rentalId)
                .orElseThrow(() -> new IllegalArgumentException("대여 신청 내역을 찾을 수 없습니다."));

        // 3. 본인의 신청인지 확인
        if (!rental.getMember().getId().equals(member.getId())) {
            throw new IllegalArgumentException("본인의 대여 신청만 수정/취소할 수 있습니다.");
        }

        return rental;
    }
}
