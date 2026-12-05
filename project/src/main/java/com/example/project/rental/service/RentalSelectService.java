package com.example.project.rental.service;

import com.example.project.member.entity.MemberEntity;
import com.example.project.member.repository.MemberRepository;
import com.example.project.payment.entity.RentalPayment;
import com.example.project.payment.repository.RentalPaymentRepository;
import com.example.project.rental.dto.RentalBorrowerResponseDto;
import com.example.project.rental.dto.RentalLenderResponseDto;
import com.example.project.rental.entity.RentalEntity;
import com.example.project.rental.repository.RentalRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

// (조회 서비스) 대여 목록 조회 관련 서비스
@Service
// 의존성 주입 방식 통일화 Autowired -> RequiredArgsConstructor (생성자를 통해 주입)
@RequiredArgsConstructor
public class RentalSelectService {

    private final RentalRepository rentalRepository;
    private final MemberRepository memberRepository;
    // [추가] 대여 목록/상세 화면에서 승인 후 확정된 결제 금액과 결제 완료 여부를 함께 조회하기 위해 주입합니다.
    private final RentalPaymentRepository rentalPaymentRepository;

    // 제목의 숫자는 선택한 상태와 관계없이 전체 목록에 해당하는 건수를 표시합니다.
    @Transactional(readOnly = true)
    public long getBorrowerTotalCount(String username) {
        return rentalRepository.countByMember_UsernameAndRentalStatusIn(username,
                List.of("대기", "승인", "대여중", "반납", "대여불가", "취소"));
    }

    @Transactional(readOnly = true)
    public long getLenderTotalCount(String username) {
        return rentalRepository.countByItem_Member_UsernameAndRentalStatusIn(username,
                List.of("대기", "승인", "대여중", "반납", "대여불가", "취소"));
    }

    // (물건을 대여하는 사람)
    // 전체/상태별 대여 신청 목록
    @Transactional(readOnly = true)
    public List<RentalBorrowerResponseDto> getAllRentalList(String username, String status, LocalDate startDate, LocalDate endDate) {
        // 로그인 ID로 회원 조회
        MemberEntity member = memberRepository.findByUsername(username)
                .orElseThrow(()->new IllegalArgumentException("회원을 찾을 수 없습니다."));
        // 회원 고유 ID 가져오기
        Long memberId=member.getId();

        // Entity → DTO 변환, 목록 조회
        // DB IN :statuses 에 넘겨줄 문자열 리스트 변수 선언
        List<String> statuses;
        /*
         if: status가 null 이거나 빈 값으로 넘어오면 전체 보기
         else: 선택한 status만 보여줌
         */
        if(status == null || status.isBlank()){
            statuses = List.of("대기", "승인", "대여중", "반납", "대여불가", "취소");
        } else {
            statuses = List.of(status);
        }

        // HTML에선 date로 입력받고 있기 때문에 서버에 넘기기 전에 datetime으로 바꿔주어야 함
        // DB에 넘길 startDateTime/endDateTime 변수 선언,null로 만들어 둠
        // atStartOfDay(): 그 날의 시작 시각 (00시00분00초)을 붙여주는 메서드 >> 2026-11-01 (LocalDate) → 2026-11-01 00:00:00 (LocalDateTime)
        LocalDateTime startDateTime = null;
        if(startDate != null) {
            startDateTime = startDate.atStartOfDay();
        }
        LocalDateTime endDateTime = null;
        if(endDate != null) {
            endDateTime = endDate.plusDays(1).atStartOfDay();
        }

        List<RentalEntity> rentalEntityList = rentalRepository.findBorrowerRentals(memberId, statuses, startDateTime, endDateTime);

        // [추가] 조회된 대여 건들의 결제 정보(확정 금액, 결제 여부)를 DB에서 한 번에 모아서 조회합니다.
        // for문 안에서 매번 findById를 호출하면 대여 건수만큼 SQL이 나가는(N+1 문제) 비효율이 생기므로 일괄 조회합니다.
        Map<Long, RentalPayment> paymentMap = findPaymentsByRentals(rentalEntityList);

        List<RentalBorrowerResponseDto> rentalBorrowerResponseDtoList=new ArrayList<>();
        for(RentalEntity rental:rentalEntityList){
            // paymentMap에 결제 정보가 있으면 확정 금액을, 없으면(승인 전 등) DTO 내부에서 "1일 대여료 × 일수"로 계산합니다.
            RentalPayment payment = paymentMap.get(rental.getId());
            rentalBorrowerResponseDtoList.add(new RentalBorrowerResponseDto(rental, payment));
        }

        return rentalBorrowerResponseDtoList;
    }
    // (물건을 대여하는 사람)
    // 대여신청 상세 화면
    @Transactional(readOnly = true)
    public Optional<RentalBorrowerResponseDto> borrowerRequestSelectOne(Long rentalId, String username) {
        // 로그인 ID로 회원 조회
        MemberEntity member = memberRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("회원을 찾을 수 없습니다."));
        // 회원 고유 ID
        Long memberId = member.getId();
        // rentalId로 신청이 있는지 확인
        RentalEntity rental = rentalRepository.findById(rentalId).orElse(null);
        if (rental == null){
            return Optional.empty();
        }
        if (!rental.getMember().getId().equals(memberId)){
            throw new IllegalArgumentException("본인의 대여 신청만 조회할 수 있습니다.");
        }

        // [추가] 상세 1건의 결제 정보(확정 금액/결제 여부)를 함께 조회해서 DTO에 전달합니다.
        RentalPayment payment = rentalPaymentRepository.findById(rentalId).orElse(null);
        return Optional.of(new RentalBorrowerResponseDto(rental, payment));
    }

    // (물건을 빌려주는 사람)
    // 전체/상태별 대여 신청 목록
    @Transactional(readOnly = true)
    public List<RentalLenderResponseDto> getAllLenderRentalList(String username,String status, LocalDate startDate, LocalDate endDate) {
        // 로그인 ID로 회원 조회
        MemberEntity member = memberRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("회원을 찾을 수 없습니다."));
        // 회원 고유 ID
        Long memberId = member.getId();
        // 해당 회원이 등록한 물품의 전체/상태별 대여 기록 조회
        List<String> statuses;
        if(status==null || status.isBlank()){
            statuses = List.of("대기", "승인", "대여중", "반납", "대여불가", "취소");
        } else {
            statuses = List.of(status);
        }

        // HTML에선 date로 입력받고 있기 때문에 서버에 넘기기 전에 datetime으로 바꿔주어야 함
        LocalDateTime startDateTime = null;
        if(startDate != null) {
            startDateTime = startDate.atStartOfDay();
        }
        LocalDateTime endDateTime = null;
        if(endDate != null) {
            endDateTime = endDate.plusDays(1).atStartOfDay();
        }

        List<RentalEntity> rentalEntityList;
        rentalEntityList = rentalRepository.findLenderRentals(memberId, statuses, startDateTime, endDateTime);

        // [추가] 소유자 목록에서도 각 대여 건의 결제 정보를 한 번의 쿼리로 일괄 조회합니다.
        Map<Long, RentalPayment> paymentMap = findPaymentsByRentals(rentalEntityList);

        // Entity → DTO 변환, 목록 조회
        List<RentalLenderResponseDto> rentalLenderResponseDtoList = new ArrayList<>();

        for (RentalEntity rental : rentalEntityList) {
            RentalPayment payment = paymentMap.get(rental.getId());
            rentalLenderResponseDtoList.add(new RentalLenderResponseDto(rental, payment));
        }

        return rentalLenderResponseDtoList;
    }
    // (물건을 빌려주는 사람)
    // 대여신청 상세 화면
    @Transactional(readOnly = true)
    public Optional<RentalLenderResponseDto> lenderRequestSelectOne(Long rentalId, String username) {
        // 로그인 ID로 회원 조회
        MemberEntity member = memberRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("회원을 찾을 수 없습니다."));
        // 회원 고유 ID
        Long memberId = member.getId();
        // rentalId로 신청이 있는지 확인
        RentalEntity rental = rentalRepository.findById(rentalId).orElse(null);
        if (rental == null){
            return Optional.empty();
        }
        if (!rental.getItem().getMember().getId().equals(memberId)){
            throw new IllegalArgumentException("본인 물품의 대여 신청만 조회할 수 있습니다.");
        }

        // [추가] 소유자 상세 화면에서도 확정 금액과 대여자의 결제 완료 여부를 볼 수 있게 결제 정보를 함께 조회합니다.
        RentalPayment payment = rentalPaymentRepository.findById(rentalId).orElse(null);
        return Optional.of(new RentalLenderResponseDto(rental, payment));
    }

    @Transactional(readOnly = true)
    public List<RentalEntity> reversedPeriods(Long itemId){
      return rentalRepository.findByItem_IdAndRentalStatusIn(itemId,List.of("승인", "대여중"));
    }

    // [추가 헬퍼] 대여 목록에 포함된 모든 rentalId의 결제 정보(RentalPayment)를 한 번에 조회해 Map<rentalId, RentalPayment>으로 정리합니다.
    private Map<Long, RentalPayment> findPaymentsByRentals(List<RentalEntity> rentalEntityList) {
        Map<Long, RentalPayment> paymentMap = new HashMap<>();
        // 목록이 비어 있으면 불필요한 DB 조회를 하지 않습니다.
        if (rentalEntityList.isEmpty()) {
            return paymentMap;
        }
        // 목록에 들어있는 모든 대여 ID(PK)를 리스트로 모읍니다.
        List<Long> rentalIds = new ArrayList<>(rentalEntityList.size());
        for (RentalEntity rental : rentalEntityList) {
            rentalIds.add(rental.getId());
        }
        // RentalPayment의 기본 키(@Id)가 rental_id이므로 findAllById로 한 번에(IN 쿼리) 가져올 수 있습니다.
        for (RentalPayment payment : rentalPaymentRepository.findAllById(rentalIds)) {
            paymentMap.put(payment.getRentalId(), payment);
        }
        return paymentMap;
    }
}
