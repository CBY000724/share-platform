package com.example.project.rental.service;

import com.example.project.item.repository.ItemRepository;
import com.example.project.payment.entity.RentalPayment;
import com.example.project.payment.repository.RentalPaymentRepository;
import com.example.project.rental.entity.RentalEntity;
import com.example.project.rental.repository.RentalRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalTime;
import java.util.List;

// 소유자의 승인, 거절, 반납 처리. 대여 시작은 결제 완료를 확인하는 서비스에서 처리합니다.
@Service
// 의존성 주입 방식 통일화 Autowired -> RequiredArgsConstructor (생성자를 통해 주입)
@RequiredArgsConstructor
public class RentalStatusService {

    private final RentalRepository rentalRepository;
    // 물품 행 잠금으로 같은 물품의 승인 요청을 순서대로 처리하고, 승인 시점의 가격을 읽습니다.
    private final ItemRepository itemRepository;
    // 승인과 결제 주문 저장은 같은 트랜잭션에서 처리합니다.
    private final RentalPaymentRepository paymentRepository;

    private final RentalValidator rentalValidator;

    // 승인 처리
    @Transactional
    public void approveRental(Long rentalId,String username) {
        // 이전에는 대상 신청만 일반 조회했습니다. 물품 행을 먼저 잠그면 서로 다른 신청이라도
        // 같은 물품에 대한 승인 및 기간 검사가 동시에 통과하는 것을 막을 수 있습니다.
        Long itemId = rentalRepository.findItemIdByRentalId(rentalId)
                .orElseThrow(() -> new IllegalArgumentException("대여 신청 내역이 없습니다."));
        var item = itemRepository.findByIdForUpdate(itemId)
                .orElseThrow(() -> new IllegalArgumentException("물품을 찾을 수 없습니다."));

        // 물품을 잠근 뒤 대여 행을 잠가, 기존 소유자 검증과 상태 변경을 같은 트랜잭션에서 처리합니다.
        RentalEntity rental = rentalValidator.validateRentalOwner(rentalId,username);

        // 4. 대기 상태인지 확인
        if(!"대기".equals(rental.getRentalStatus())){
            throw new IllegalArgumentException("대기 상태인 신청만 승인할 수 있습니다.");
        }

        // 신청 후 소유자가 가능 기간을 수정했을 수 있으므로 승인할 때 다시 검사합니다.
        item.validateAvailability(rental.getRentalStartDate().toLocalDate(), rental.getRentalEndDate().toLocalDate());

        // 이전 승인 처리에는 결제 금액 검사가 없었습니다. 현재는 등록 가격을 건당 결제 금액으로 사용하며,
        // 카드 결제 최소 금액을 충족하는지 먼저 검사합니다.
        Integer amount = item.getPrice();
        if (amount == null || amount < RentalPayment.MIN_CARD_AMOUNT) {
            throw new IllegalArgumentException("카드 결제는 100원 이상 가능합니다. 물품 가격을 확인해 주세요.");
        }
        // 이전에는 다른 대기 신청만 비교했습니다. 승인 또는 대여중 건도 다시 확인해 이미 잡힌 기간을
        // 재승인하지 않게 합니다. 시작일과 종료일 전체를 비교하는 것은 기존 날짜 단위 중복 기준을 따릅니다.
        var reserved = rentalRepository.findOverlappingRentals(itemId, List.of("승인", "대여중"),
                rental.getRentalStartDate().toLocalDate().atStartOfDay(),
                rental.getRentalEndDate().toLocalDate().atTime(LocalTime.MAX));
        if (!reserved.isEmpty()) {
            throw new IllegalArgumentException("선택한 기간은 이미 대여가 예약되어 있습니다.");
        }

        // 5. 중복되는 기간 조회 및 승인처리 및 대여불가 처리
        List<RentalEntity> sameItemRequests = rentalRepository.findByItem_IdAndRentalStatus(
                rental.getItem().getId(), "대기");
        // 들어온 신청서 간 중복된 기간 비교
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
        // 이전 코드: rental.updateRentalStatus("승인");
        // 이전에는 상태만 저장했습니다. 이제 승인 시각과 결제 주문을 함께 저장해
        // 대여자가 나중에 결제할 때도 승인 당시 금액으로 진행하게 합니다.
        rental.approve();
        paymentRepository.save(new RentalPayment(rental, amount));
    }
    // 거절 처리
    @Transactional
    public void rejectRental(Long rentalId, String username) {

        // 소유자 검증
        RentalEntity rental = rentalValidator.validateRentalOwner(rentalId,username);

        // 4. 대기 상태인지 확인
        if(!"대기".equals(rental.getRentalStatus())){
            throw new IllegalArgumentException("대기 상태인 신청만 거절할 수 있습니다.");
        }

        // 5. 거절 처리
        rental.updateRentalStatus("대여불가");
    }

    /*
     * 삭제한 수동 대여 시작 메서드
     * @Transactional
     * public void startRental(Long rentalId, String username) {
     *     RentalEntity rental = rentalValidator.validateRentalOwner(rentalId, username);
     *     if (!"승인".equals(rental.getRentalStatus())) {
     *         throw new IllegalArgumentException("승인 상태인 신청만 변경할 수 있습니다.");
     *     }
     *     rental.updateRentalStatus("대여중");
     * }
     * 이 메서드는 소유자와 승인 상태만 확인해 대여를 시작했습니다. 결제 기능이 추가된 뒤에는
     * 결제 서비스가 주문번호, 금액, PG의 완료 상태를 확인하고 결제 내역과 대여 상태를 함께 저장합니다.
     */
    // 결제 완료로 대여중이 된 신청의 반납을 처리합니다.
    @Transactional
    public void returnRental(Long rentalId,String username){

        // 소유자 검증
        RentalEntity rental = rentalValidator.validateRentalOwner(rentalId,username);

        // 4. 대여중 상태인지 확인
        if(!"대여중".equals(rental.getRentalStatus())){
            throw new IllegalArgumentException("대여중 상태인 신청만 변경할 수 있습니다.");
        }

        // 이전 코드: rental.updateRentalStatus("반납");
        // 상태와 실제 반납 시각을 함께 갱신하도록 엔티티의 반납 메서드를 사용합니다.
        rental.returnItem();
    }
}
