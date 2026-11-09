package com.example.project.rental.service;

import com.example.project.item.entity.ItemEntity;
import com.example.project.item.repository.ItemRepository;
import com.example.project.member.entity.MemberEntity;
import com.example.project.member.repository.MemberRepository;
import com.example.project.rental.dto.RentalRequestDto;
import com.example.project.rental.entity.RentalEntity;
import com.example.project.rental.repository.RentalRepository;
import lombok.RequiredArgsConstructor;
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

    private final RentalValidator rentalValidator;

    // 대여 신청 내역 저장
    @Transactional
    /* @@Transactional:
     * 해당 메서드의 데이터베이스 작업을 하나의 트랜잭션으로 묶는 Spring 기능
     * 메서드가 잘 끝나면 DB 내용을 바꿔줌
     * 중간에 오류가 나면 그 메서드에서 한 DB변경을 취소함
     */
    public void saveRentalRequest(RentalRequestDto request, String username) {
        // 1. 로그인 ID로 회원 조회
        MemberEntity member=memberRepository.findByUsername(username)
                .orElseThrow(()->new IllegalArgumentException("회원을 찾을 수 없습니다."));

        // 2. 등록된 물건 조회
        Long itemId=request.getItemId();
        ItemEntity item=itemRepository.findById(itemId)
                .orElseThrow(()->new IllegalArgumentException("해당 상품이 없습니다."));

        // 3. 본인이 등록한 물건인지 확인 (본인 물건 대여불가)
        if(item.getMember().getId().equals(member.getId())){
            throw new IllegalArgumentException("본인이 등록한 상품은 대여할 수 없습니다.");
        }

        // 대여 신청 시 대여기간 설정 관련 검증
        // itemId=request.getItemId();
        rentalValidator.validatorRentalPeriod(itemId,request);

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

        // 대여신청서 수정/취소 관련 검증
        RentalEntity rental = rentalValidator.validateRentalMember(rentalId,username);

        // 4. 대기 상태인지 확인
        if (!"대기".equals(rental.getRentalStatus())) {
            throw new IllegalArgumentException("대기 중인 신청만 수정/취소할 수 있습니다.");
        }

        return new RentalRequestDto(rental);
    }

    // 대여 신청서 수정
    @Transactional
    public void updateRequestEdit(Long rentalId, RentalRequestDto request, String username) {

        // 대여신청서 수정/취소 관련 검증
        RentalEntity rental = rentalValidator.validateRentalMember(rentalId,username);

        // 4. 대기 상태인지 확인
        if (!"대기".equals(rental.getRentalStatus())) {
            throw new IllegalArgumentException("대기 중인 신청만 수정/취소할 수 있습니다.");
        }

        // 대여 신청 시 대여기간 설정 관련 검증
        Long itemId = rental.getItem().getId();
        rentalValidator.validatorRentalPeriod(itemId,request);

        rental.updateRequest(
                request.getRentalStartDate(),
                request.getRentalEndDate(),
                request.getRequestContent()
        );
    }

    // 대여하는 회원이 대여 신청 후 승인 상태일 때 신청 취소 시 상태변경
    @Transactional
    public void cancelRequest(Long rentalId,String username){

        // 대여신청서 수정/취소 관련 검증
        RentalEntity rental = rentalValidator.validateRentalMember(rentalId,username);

        // 4. 승인,대여 시작 상태인지 확인
        if (!"승인".equals(rental.getRentalStatus()) && !"대여시작".equals(rental.getRentalStatus())) {
            throw new IllegalArgumentException("승인/대여시작 상태인 신청만 취소할 수 있습니다.");
        }

        // 5. 취소 처리
        rental.updateRentalStatus("취소");

    }

    // 대여하는 회원이 대여 신청 후 대기 상태일 때 신청 취소 시 기록 삭제
    @Transactional
    public void deleteRequest(Long rentalId,String username){

        // 대여신청서 수정/취소 관련 검증
        RentalEntity rental = rentalValidator.validateRentalMember(rentalId,username);

        // 4. 대기 상태인지 확인
        if (!"대기".equals(rental.getRentalStatus())) {
            throw new IllegalArgumentException("대기 상태인 신청만 취소(삭제)할 수 있습니다.");
        }

        // 5. 삭제 처리
        rentalRepository.deleteById(rentalId);

    }
}
