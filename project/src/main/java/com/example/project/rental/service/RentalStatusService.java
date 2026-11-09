package com.example.project.rental.service;

import com.example.project.item.repository.ItemRepository;
import com.example.project.member.entity.MemberEntity;
import com.example.project.member.repository.MemberRepository;
import com.example.project.rental.entity.RentalEntity;
import com.example.project.rental.repository.RentalRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

// (대여 상태 서비스) 승인/거절/대여 시작/반납 중복처리 관련 서비스
@Service
// 의존성 주입 방식 통일화 Autowired -> RequiredArgsConstructor (생성자를 통해 주입)
@RequiredArgsConstructor
public class RentalStatusService {

    private final ItemRepository itemRepository;
    private final RentalRepository rentalRepository;
    private final MemberRepository memberRepository;

    // 승인 처리
    @Transactional
    public void approveRental(Long rentalId,String username) {

        // 1. 로그인한 회원 조회
        MemberEntity member = memberRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("회원을 찾을 수 없습니다."));

        // 2. 대여 신청 내역 조회
        RentalEntity rental = rentalRepository.findById(rentalId)
                .orElseThrow(() -> new IllegalArgumentException("대여 신청 내역이 없습니다."));

        // 3. 물품 소유자와 로그인 회원 비교
        // 물품 소유자의 고유번호
        Long lenderId=rental.getItem().getMember().getId();
        // 로그인 회원의 고유번호와 비교
        if(!member.getId().equals(lenderId)){
            throw new IllegalArgumentException("본인의 물품에 들어온 신청만 승인할 수 있습니다.");
        }

        // 4. 대기 상태인지 확인
        if(!"대기".equals(rental.getRentalStatus())){
            throw new IllegalArgumentException("대기 상태인 신청만 승인할 수 있습니다.");
        }

        // 5. 중복되는 기간 조회 및 승인처리 및 대여불가 처리
        List<RentalEntity> sameItemRequests = rentalRepository.findByItem_IdAndRentalStatus(
                rental.getItem().getId(), "대기");
        // 들어온 신청서 끼리 중복된 기간 비교
        for (RentalEntity otherRequest : sameItemRequests) {
            // 지금 승인하려는 신청은 비교에서 건너뛰기(본인과 본인 비교를 건너뜀)
            if (otherRequest.getId().equals(rental.getId())) {
                continue;
            }
            // 대여기간이 겹치는지 중복기간 검사(시간이 안겹치고 날짜만 겹쳐도 중복으로 봄)
            // `!isAfter(...)`: “뒤가 아니다” → 같거나 앞이다
            // `!isBefore(...)`: “앞이 아니다” → 같거나 뒤다
            // `&&`: 두 조건을 모두 만족해야 한다
            boolean isRentalPeriodOverlapping =
                    !otherRequest.getRentalStartDate().toLocalDate()
                            .isAfter(rental.getRentalEndDate().toLocalDate())
                            && !otherRequest.getRentalEndDate().toLocalDate()
                            .isBefore(rental.getRentalStartDate().toLocalDate());
            // 기간이 겹칠 시 대여불가 상태로 변경
            if (isRentalPeriodOverlapping) {
                otherRequest.updateRentalStatus("대여불가");
            }
        }
        // 6.중복 확인 후 승인 처리
        rental.updateRentalStatus("승인");
    }
    // 거절 처리
    @Transactional
    public void rejectRental(Long rentalId, String username) {
        // 1. 로그인한 회원 조회
        MemberEntity member = memberRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("회원을 찾을 수 없습니다."));

        // 2. 대여 신청 내역 조회
        RentalEntity rental = rentalRepository.findById(rentalId)
                .orElseThrow(() -> new IllegalArgumentException("대여 신청 내역이 없습니다."));

        // 3. 물품 소유자와 로그인 회원 비교
        // 물품 소유자의 고유번호
        Long lenderId=rental.getItem().getMember().getId();
        // 로그인 회원의 고유번호와 비교
        if(!member.getId().equals(lenderId)){
            throw new IllegalArgumentException("본인의 물품에 들어온 신청만 거절할 수 있습니다.");
        }

        // 4. 대기 상태인지 확인
        if(!"대기".equals(rental.getRentalStatus())){
            throw new IllegalArgumentException("대기 상태인 신청만 거절할 수 있습니다.");
        }

        // 5. 거절 처리
        rental.updateRentalStatus("대여불가");
    }

    // 승인 후 대여시작 처리 (대여 신청자 대여신청 취소 가능)
    @Transactional
    public void startRental(Long rentalId,String username){
        // 1. 로그인한 회원 조회
        MemberEntity member = memberRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("회원을 찾을 수 없습니다."));

        // 2. 대여 신청 내역 조회
        RentalEntity rental = rentalRepository.findById(rentalId)
                .orElseThrow(() -> new IllegalArgumentException("대여 신청 내역이 없습니다."));

        // 3. 물품 소유자와 로그인 회원 비교
        // 물품 소유자의 고유번호
        Long lenderId=rental.getItem().getMember().getId();
        // 로그인 회원의 고유번호와 비교
        if(!member.getId().equals(lenderId)){
            throw new IllegalArgumentException("본인의 물품에 들어온 신청만 변경할 수 있습니다.");
        }

        // 4. 승인 상태인지 확인
        if(!"승인".equals(rental.getRentalStatus())){
            throw new IllegalArgumentException("승인 상태인 신청만 변경할 수 있습니다.");
        }

        // 5. 대여시작 처리
        rental.updateRentalStatus("대여시작");
    }
    // 승인 후 대여중 처리 (대여 신청자 대여신청 취소 불가능)
    @Transactional
    public void renting(Long rentalId,String username){
        // 1. 로그인한 회원 조회
        MemberEntity member = memberRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("회원을 찾을 수 없습니다."));

        // 2. 대여 신청 내역 조회
        RentalEntity rental = rentalRepository.findById(rentalId)
                .orElseThrow(() -> new IllegalArgumentException("대여 신청 내역이 없습니다."));

        // 3. 물품 소유자와 로그인 회원 비교
        // 물품 소유자의 고유번호
        Long lenderId=rental.getItem().getMember().getId();
        // 로그인 회원의 고유번호와 비교
        if(!member.getId().equals(lenderId)){
            throw new IllegalArgumentException("본인의 물품에 들어온 신청만 변경할 수 있습니다.");
        }

        // 4. 승인 상태인지 확인
        if(!"대여시작".equals(rental.getRentalStatus())){
            throw new IllegalArgumentException("대여시작 상태인 신청만 변경할 수 있습니다.");
        }

        // 5. 대여중 처리
        rental.updateRentalStatus("대여중");
    }
    // 승인/대여 반납 처리
    @Transactional
    public void returnRental(Long rentalId,String username){
        // 1. 로그인한 회원 조회
        MemberEntity member = memberRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("회원을 찾을 수 없습니다."));

        // 2. 대여 신청 내역 조회
        RentalEntity rental = rentalRepository.findById(rentalId)
                .orElseThrow(() -> new IllegalArgumentException("대여 신청 내역이 없습니다."));

        // 3. 물품 소유자와 로그인 회원 비교
        // 물품 소유자의 고유번호
        Long lenderId=rental.getItem().getMember().getId();
        // 로그인 회원의 고유번호와 비교
        if(!member.getId().equals(lenderId)){
            throw new IllegalArgumentException("본인의 물품에 들어온 신청만 변경할 수 있습니다.");
        }

        // 4. 대여중 상태인지 확인
        if(!"대여중".equals(rental.getRentalStatus())){
            throw new IllegalArgumentException("대여중 상태인 신청만 변경할 수 있습니다.");
        }

        // 5. 반납 처리
        rental.updateRentalStatus("반납");
    }
}
