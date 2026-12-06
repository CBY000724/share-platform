package com.example.project.rental.service;

import com.example.project.item.entity.ItemEntity;
import com.example.project.item.repository.ItemRepository;
import com.example.project.member.entity.MemberEntity;
import com.example.project.member.repository.MemberRepository;
import com.example.project.payment.repository.RentalPaymentRepository;
import com.example.project.rental.dto.RentalRequestDto;
import com.example.project.rental.entity.RentalEntity;
import com.example.project.rental.repository.RentalRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;


// (신청 서비스) 대여 신청 저장/수정/취소 관련 서비스
@Service
// 의존성 주입 방식 통일화 Autowired -> RequiredArgsConstructor (생성자를 통해 주입)
@RequiredArgsConstructor
public class RentalRequestService {

    private final ItemRepository itemRepository;
    private final RentalRepository rentalRepository;
    private final MemberRepository memberRepository;
    // 취소 전에 PG 인증 정보가 저장됐는지 확인합니다. 인증 후 승인 결과를 기다리는 신청은 취소를 보류합니다.
    private final RentalPaymentRepository paymentRepository;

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

        // DB 저장 및 금액 계산을 위해 LocalDate → LocalDateTime 변환
        LocalDateTime startDateTime = request.getRentalStartDate().atStartOfDay();
        LocalDateTime endDateTime = request.getRentalEndDate().atTime(23, 59);

        // [추가] 신청 저장 전에 "1일 대여료 × 대여 일수"가 결제 가능한 금액(int) 범위 안인지 미리 검사합니다.
        // 만약 비정상적으로 긴 기간과 높은 금액이 곱해져 범위를 넘으면, 승인 시점이 아니라 신청 시점에 바로 안내합니다.
        RentalEntity.calculateTotalAmount(
                item.getPrice(),
                startDateTime,
                endDateTime
        );

        RentalEntity rentalEntity=new RentalEntity(
                member,
                item,
                startDateTime,
                endDateTime,
                request.getRequestContent()
        );

        rentalRepository.save(rentalEntity);
    }

    // 대여 신청서 수정을 위한 기존 신청서 내용 전달
    @Transactional(readOnly = true)
    public RentalRequestDto requestEditForm(Long rentalId, String username) {

        // 대여신청서 수정/취소 관련 검증
        RentalEntity rental = rentalValidator.validateRentalRequest(rentalId,username);

        // 4. 대기 상태인지 확인
        if (!"대기".equals(rental.getRentalStatus())) {
            throw new IllegalArgumentException("대기 중인 신청만 수정/취소할 수 있습니다.");
        }

        return new RentalRequestDto(rental);
    }

    // 대여 신청서 수정
    @Transactional
    public void updateRequestEdit(Long rentalId, RentalRequestDto request, String username) {

        // 이전 코드: RentalEntity rental = rentalValidator.validateRentalRequest(rentalId, username);
        // 승인과 수정이 겹치면 이미 승인된 일정이 바뀔 수 있어, 수정 전에 대여 행을 잠근 뒤 대기 상태를 검사합니다.
        RentalEntity rental = rentalValidator.validateRentalRequestForUpdate(rentalId, username);

        // 4. 대기 상태인지 확인
        if (!"대기".equals(rental.getRentalStatus())) {
            throw new IllegalArgumentException("대기 중인 신청만 수정/취소할 수 있습니다.");
        }

        // 대여 신청 시 대여기간 설정 관련 검증
        Long itemId = rental.getItem().getId();
        rentalValidator.validatorRentalPeriod(itemId,request);

        // DB 수정 및 금액 계산을 위해 LocalDate → LocalDateTime 변환
        LocalDateTime startDateTime = request.getRentalStartDate().atStartOfDay();
        LocalDateTime endDateTime = request.getRentalEndDate().atTime(23, 59);

        // [추가] 수정된 대여 기간으로도 "1일 대여료 × 대여 일수"가 결제 가능한 금액 범위 안인지 미리 검사합니다.
        RentalEntity.calculateTotalAmount(
                rental.getItem().getPrice(),
                startDateTime,
                endDateTime
        );

        rental.updateRequest(
                startDateTime,
                endDateTime,
                request.getRequestContent()
        );
    }

    // 대여자는 승인된 신청을 결제 확인이 시작되기 전까지 취소할 수 있습니다.
    @Transactional
    public void cancelRequest(Long rentalId,String username){

        // 이전 코드: RentalEntity rental = rentalValidator.validateRentalRequest(rentalId, username);
        // 결제 서비스와 같은 행을 잠가 취소와 결제 확인이 동시에 상태를 바꾸는 상황을 막습니다.
        RentalEntity rental = rentalValidator.validateRentalRequestForUpdate(rentalId, username);

        // 승인 상태만 취소 대상으로 봅니다. 결제가 확인되면 대여중으로 넘어갑니다.
        if (!"승인".equals(rental.getRentalStatus())) {
            throw new IllegalArgumentException("승인 상태인 신청만 취소할 수 있습니다.");
        }
        // 이전에는 승인 상태만 확인하고 바로 취소했습니다. 인증 키가 있으면 PG 승인이 진행 중이거나
        // 승인 응답을 기다리는 상황일 수 있어 결제 결과를 먼저 확인하도록 안내합니다.
        if (paymentRepository.existsByRentalIdAndPaymentKeyIsNotNull(rentalId)) {
            throw new IllegalArgumentException("결제 결과를 먼저 확인해 주세요.");
        }

        // 5. 취소 처리
        rental.updateRentalStatus("취소");

    }

    // 대여하는 회원이 대여 신청 후 대기 상태일 때 신청 취소 시 기록 삭제
    @Transactional
    public void deleteRequest(Long rentalId,String username){

        // 이전 코드: RentalEntity rental = rentalValidator.validateRentalRequest(rentalId, username);
        // 승인과 삭제가 겹칠 때 승인된 신청이 삭제되지 않도록, 잠근 행의 상태를 다시 확인합니다.
        RentalEntity rental = rentalValidator.validateRentalRequestForUpdate(rentalId, username);

        // 4. 대기 상태인지 확인
        if (!"대기".equals(rental.getRentalStatus())) {
            throw new IllegalArgumentException("대기 상태인 신청만 취소(삭제)할 수 있습니다.");
        }

        // 5. 삭제 처리
        rentalRepository.deleteById(rentalId);

    }
}
