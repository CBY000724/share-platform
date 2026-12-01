package com.example.project.rental.service;

import com.example.project.member.entity.MemberEntity;
import com.example.project.item.repository.ItemRepository;
import com.example.project.member.repository.MemberRepository;
import com.example.project.rental.dto.RentalRequestDto;
import com.example.project.rental.entity.RentalEntity;
import com.example.project.rental.repository.RentalRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class RentalValidator {
    // 검증 관련 로직 클래스 (코드 간소화)
    private final MemberRepository memberRepository;
    private final RentalRepository rentalRepository;
    private final ItemRepository itemRepository;

    // 대여신청서 수정 관련 검증
    @Transactional(readOnly = true)
    public RentalEntity validateRentalRequest(Long rentalId,String username){
        log.info("대여 신청자 검증 시작: rentalId={}", rentalId);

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

        log.info("대여 신청자 검증 통과: rentalId={}", rentalId);

        return rental;
    }

    // 수정·취소·삭제는 기존 읽기용 validateRentalRequest 대신 이 메서드를 사용합니다.
    // 호출 서비스의 쓰기 트랜잭션 안에서 대여 행을 잠그고 로그인 아이디로 신청자 본인인지 확인합니다.
    // 수정 양식 조회는 기존 읽기용 검증을 계속 사용하므로 조회 화면에서 잠금을 잡지 않습니다.
    public RentalEntity validateRentalRequestForUpdate(Long rentalId, String username) {
        RentalEntity rental = rentalRepository.findByIdForUpdate(rentalId)
                .orElseThrow(() -> new IllegalArgumentException("대여 신청 내역을 찾을 수 없습니다."));
        if (!rental.getMember().getUsername().equals(username)) {
            throw new IllegalArgumentException("본인의 대여 신청만 수정/취소할 수 있습니다.");
        }
        return rental;
    }

    // 대여 신청 및 수정 시 대여기간 설정 관련 검증
    @Transactional(readOnly = true)
    public void validatorRentalPeriod(Long itemId, RentalRequestDto request){
        log.info("대여 기간 검증 시작: itemId={}", itemId);

        LocalDateTime startDate = request.getRentalStartDate();
        LocalDateTime endDate = request.getRentalEndDate();

        // 1. 대여기간이 누락될 수 없음
        if (startDate == null || endDate == null){
            throw new IllegalArgumentException("대여 시작일과 종료일을 입력해 주세요.");
        }

        // 2. 시작일과 종료일 순서가 섞이지 않고 같지 않도록 함
        if (endDate.toLocalDate().isBefore(startDate.toLocalDate())
                || endDate.toLocalDate().isEqual(startDate.toLocalDate())) {
            throw new IllegalArgumentException("대여 종료일은 시작일과 같거나 빠를 수 없습니다.");
        }

        // 3. 신청 당일과 이전 날짜를 막음
        if (!startDate.toLocalDate().isAfter(LocalDate.now())){
            // 시작일이 오늘 이후가 아니면 선택할 수 없다
            /*
             * startDate.toLocalDate() → 시작 날짜의 날짜 부분만 꺼냄
             * .isAfter(LocalDate.now()) → 그 날짜가 오늘보다 뒤인지 확인
             * 앞의 ! → 확인 결과를 반대로 바꿈
             * 시작 날짜의 날짜부분만 꺼내서 그 날짜가 오늘보다 뒤인지 확인
             */
            throw new IllegalArgumentException("대여 시작일은 신청일 이후여야 합니다.");
        }

        // 소유자가 정한 대여 가능 범위도 검사합니다. 기존 기간 미설정 물품은 제한하지 않습니다.
        itemRepository.findById(itemId)
                .orElseThrow(() -> new IllegalArgumentException("물품을 찾을 수 없습니다."))
                .validateAvailability(startDate.toLocalDate(), endDate.toLocalDate());

        // 4. 이미 승인,대여중인 기간과 겹치지않게 함
        List<RentalEntity> overlappingRentals= rentalRepository.findOverlappingRentals(
                itemId,
                List.of("승인", "대여중"),
                startDate,
                endDate
        );
        if (!overlappingRentals.isEmpty()){
            throw new IllegalArgumentException("선택한 기간은 이미 대여가 예약되어 있습니다.");
        }

        log.info("대여 기간 검증 통과: itemId={}", itemId);
    }

    // 물품 소유자가 대여 신청서 상태 변경 관련 검증
    // 이전에는 @Transactional(readOnly = true)로 일반 조회만 했습니다. 상태 변경에 사용할 행을
    // 쓰기 잠금으로 읽을 수 있도록 쓰기 트랜잭션에 참여합니다.
    @Transactional
    public RentalEntity validateRentalOwner(Long rentalId,String username){
        log.info("물품 소유자 검증 시작: username={}", username);

        // 1. 로그인한 회원 조회
        MemberEntity member = memberRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("회원을 찾을 수 없습니다."));

        // 이전 코드: RentalEntity rental = rentalRepository.findById(rentalId)
        // 저장할 때까지 같은 신청에 들어온 다른 상태 변경이 먼저 반영되지 않도록 행을 잠급니다.
        RentalEntity rental = rentalRepository.findByIdForUpdate(rentalId)
                .orElseThrow(() -> new IllegalArgumentException("대여 신청 내역이 없습니다."));

        // 3. 물품 소유자와 로그인 회원 비교
        // 물품 소유자의 고유번호
        Long lenderId=rental.getItem().getMember().getId();
        // 로그인 회원의 고유번호와 비교
        if(!member.getId().equals(lenderId)){
            throw new IllegalArgumentException("본인의 물품에 들어온 신청만 상태를 변경할 수 있습니다.");
        }

        log.info("물품 소유자 검증 통과: username={}", username);

        return rental;
    }
}
