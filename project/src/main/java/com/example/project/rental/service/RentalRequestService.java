package com.example.project.rental.service;

import com.example.project.item.entity.ItemEntity;
import com.example.project.item.repository.ItemRepository;
import com.example.project.member.entity.MemberEntity;
import com.example.project.member.repository.MemberRepository;
import com.example.project.rental.dto.RentalRequestDto;
import com.example.project.rental.entity.RentalEntity;
import com.example.project.rental.repository.RentalRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

// (신청 서비스) 대여 신청 저장/수정/취소 관련 서비스
@Service
// 의존성 주입 방식 통일화 Autowired -> RequiredArgsConstructor (생성자를 통해 주입)
@RequiredArgsConstructor
public class RentalRequestService {

    private final ItemRepository itemRepository;
    private final RentalRepository rentalRepository;
    private final MemberRepository memberRepository;

    // 대여 신청 내역 저장
    @Transactional
    /* @@Transactional:
     * 해당 메서드의 데이터베이스 작업을 하나의 트랜잭션으로 묶는 Spring 기능
     * 메서드가 잘 끝나면 DB 내용을 바꿔줌
     * 중간에 오류가 나면 그 메서드에서 한 DB변경을 취소함
     */
    public void saveRentalRequest(RentalRequestDto request, String username) {

        MemberEntity member=memberRepository.findByUsername(username)
                .orElseThrow(()->new IllegalArgumentException("회원을 찾을 수 없습니다."));

        Long itemId=request.getItemId();
        ItemEntity item=itemRepository.findById(itemId)
                .orElseThrow(()->new IllegalArgumentException("해당 물건이 없습니다."));

        // 본인이 등록한 물건인지 확인
        if(item.getMember().getId().equals(member.getId())){
            throw new IllegalArgumentException("본인이 등록한 물품은 대여할 수 없습니다.");
        }

        // 대여 시작일과 종료일이 올바른지 확인
        LocalDateTime startDate = request.getRentalStartDate();
        LocalDateTime endDate = request.getRentalEndDate();

        // 대여기간이 누락될 수 없음
        if (startDate == null || endDate == null){
            throw new IllegalArgumentException("대여 시작일과 종료일을 입력해 주세요.");
        }

        // 시작일과 종료일 순서가 섞이지 않고 같지 않도록 함
        if (endDate.toLocalDate().isBefore(startDate.toLocalDate())
                || endDate.toLocalDate().isEqual(startDate.toLocalDate())) {
            throw new IllegalArgumentException("대여 종료일은 시작일과 같거나 빠를 수 없습니다.");
        }

        // 신청 당일과 이전 날짜를 막음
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

        // 이미 승인,대여중인 기간과 겹치지않게 함
        List<RentalEntity> overlappingRentals= rentalRepository.findOverlappingRentals(
                itemId,
                List.of("승인","대여시작","대여중"),
                startDate,
                endDate
        );
        if (!overlappingRentals.isEmpty()){
            throw new IllegalArgumentException("선택한 기간은 이미 대여가 예약되어 있습니다.");
        }

        RentalEntity rentalEntity=new RentalEntity(
                member,
                item,
                request.getRentalStartDate(),
                request.getRentalEndDate(),
                request.getRequestContent()
        );
        rentalRepository.save(rentalEntity);
    }

    // 대여 신청서 수정을 위한 기존 신청서 내용 전달
    @Transactional(readOnly = true)
    public RentalRequestDto requestEditForm(Long rentalId, String username) {
        // 1. 로그인 ID로 회원 조회
        MemberEntity member = memberRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("회원을 찾을 수 없습니다."));

        // 2. 수정할 대여 신청 조회
        RentalEntity rental = rentalRepository.findById(rentalId)
                .orElseThrow(() -> new IllegalArgumentException("대여 신청을 찾을 수 없습니다."));

        // 3. 본인의 신청인지 확인
        if (!rental.getMember().getId().equals(member.getId())) {
            throw new IllegalArgumentException("본인의 대여 신청만 수정할 수 있습니다.");
        }

        // 4. 대기 상태인지 확인
        if (!"대기".equals(rental.getRentalStatus())) {
            throw new IllegalArgumentException("대기 중인 신청만 수정할 수 있습니다.");
        }

        return new RentalRequestDto(rental);
    }

    // 대여 신청서 수정
    @Transactional
    public void updateRequestEdit(Long rentalId, RentalRequestDto request, String username) {

        // 로그인 ID로 회원 조회
        MemberEntity member = memberRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("회원을 찾을 수 없습니다."));

        RentalEntity rental = rentalRepository.findById(rentalId)
                .orElseThrow(() -> new IllegalArgumentException("대여 신청을 찾을 수 없습니다."));

        if (!rental.getMember().getId().equals(member.getId())){
            throw new IllegalArgumentException("본인의 대여 신청만 수정할 수 있습니다.");
        }
        if(!"대기".equals(rental.getRentalStatus())) {
            throw new IllegalArgumentException("대기 중인 신청만 수정할 수 있습니다.");
        }

        // 대여 시작일과 종료일이 올바른지 확인
        LocalDateTime startDate = request.getRentalStartDate();
        LocalDateTime endDate = request.getRentalEndDate();

        // 대여기간이 누락될 수 없음
        if (startDate == null || endDate == null){
            throw new IllegalArgumentException("대여 시작일과 종료일을 입력해 주세요.");
        }

        // 시작일과 종료일 순서가 섞이지 않고 같지 않도록 함
        if (endDate.toLocalDate().isBefore(startDate.toLocalDate())
                || endDate.toLocalDate().isEqual(startDate.toLocalDate())) {
            throw new IllegalArgumentException("대여 종료일은 시작일과 같거나 빠를 수 없습니다.");
        }

        // 신청 당일과 이전 날짜를 막음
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

        // 이미 승인,대여중인 기간과 겹치지않게 함
        Long itemId = rental.getItem().getId();
        List<RentalEntity> overlappingRentals= rentalRepository.findOverlappingRentals(
                itemId,
                List.of("승인","대여시작","대여중"),
                startDate,
                endDate
        );
        if (!overlappingRentals.isEmpty()){
            throw new IllegalArgumentException("선택한 기간은 이미 대여가 예약되어 있습니다.");
        }

        rental.updateRequest(
                request.getRentalStartDate(),
                request.getRentalEndDate(),
                request.getRequestContent()
        );
    }

    // 대여하는 회원이 대여 신청 후 승인 상태일 때 신청 취소 시 상태변경
    @Transactional
    public void cancelRequest(Long rentalId,String username){

        // 1. 로그인한 회원 조회
        MemberEntity member = memberRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("회원을 찾을 수 없습니다."));

        // 2. 대여 신청 내역 조회
        RentalEntity rental = rentalRepository.findById(rentalId)
                .orElseThrow(() -> new IllegalArgumentException("대여 신청 내역이 없습니다."));

        // 3. 로그인 회원과 신청자 비교
        if (!rental.getMember().getId().equals(member.getId())) {
            throw new IllegalArgumentException("본인의 대여 신청만 취소할 수 있습니다.");
        }

        // 4. 승인,대여 시작 상태인지 확인
        String status = rental.getRentalStatus();

        if (!"승인".equals(status) && !"대여시작".equals(status)) {
            throw new IllegalArgumentException("대여시작 상태의 신청만 취소로 변경할 수 있습니다.");
        }

        // 5. 취소 처리
        rental.updateRentalStatus("취소");

    }

    // 대여하는 회원이 대여 신청 후 대기 상태일 때 신청 취소 시 기록 삭제
    @Transactional
    public void deleteRequest(Long rentalId,String username){

        // 1. 로그인한 회원 조회
        MemberEntity member = memberRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("회원을 찾을 수 없습니다."));

        // 2. 대여 신청 내역 조회
        RentalEntity rental = rentalRepository.findById(rentalId)
                .orElseThrow(() -> new IllegalArgumentException("대여 신청 내역이 없습니다."));

        // 3. 로그인 회원과 신청자 비교
        if (!rental.getMember().getId().equals(member.getId())) {
            throw new IllegalArgumentException("본인의 대여 신청만 취소할 수 있습니다.");
        }

        // 4. 대기 상태인지 확인
        if (!"대기".equals(rental.getRentalStatus())) {
            throw new IllegalArgumentException("대기 상태인 신청만 취소할 수 있습니다.");
        }

        // 5. 취소 처리
        rentalRepository.deleteById(rentalId);

    }
}
