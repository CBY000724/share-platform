package com.example.project.rental.service;

import com.example.project.item.entity.ItemEntity;
import com.example.project.item.repository.ItemRepository;
import com.example.project.member.entity.MemberEntity;
import com.example.project.member.repository.MemberRepository;
import com.example.project.rental.dto.RentalBorrowerResponseDto;
import com.example.project.rental.dto.RentalLenderResponseDto;
import com.example.project.rental.dto.RentalRequestDto;
import com.example.project.rental.entity.RentalEntity;
import com.example.project.rental.repository.RentalRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class RentalService {

    @Autowired
    private RentalRepository rentalRepository;
    @Autowired
    private MemberRepository memberRepository;
    @Autowired
    private ItemRepository itemRepository;

    // 로그인상태 save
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

        if (endDate.isBefore(startDate)) {
            throw new IllegalArgumentException("대여 종료일은 시작일보다 빠를 수 없습니다.");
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

    // (물건을 대여하는 사람)
    // 승인 전 대여신청 목록
    @Transactional(readOnly = true)
    public List<RentalBorrowerResponseDto> getAllRequestList(String username) {
        // 로그인 ID로 회원 조회
        MemberEntity member = memberRepository.findByUsername(username)
                .orElseThrow(()->new IllegalArgumentException("회원을 찾을 수 없습니다."));
        // 회원 고유 ID 가져오기
        Long memberId=member.getId();

        // Entity → DTO 변환
        List<RentalEntity> rentalEntityList = rentalRepository.findByMemberIdAndRentalStatus(memberId,"대기");
        List<RentalBorrowerResponseDto> rentalBorrowerResponseDtoList=new ArrayList<>();
        for(RentalEntity rental:rentalEntityList){
            rentalBorrowerResponseDtoList.add(new RentalBorrowerResponseDto(rental));
        }

        return rentalBorrowerResponseDtoList;
    }
    // 승인 후 대여신청 목록
    @Transactional(readOnly = true)
    public List<RentalBorrowerResponseDto> getAllRentalList(String username) {
        // 로그인 ID로 회원 조회
        MemberEntity member = memberRepository.findByUsername(username)
                .orElseThrow(()->new IllegalArgumentException("회원을 찾을 수 없습니다."));
        // 회원 고유 ID 가져오기
        Long memberId=member.getId();

        // Entity → DTO 변환
        List<RentalEntity> rentalEntityList = rentalRepository.findByMemberIdAndRentalStatusIn(memberId,List.of("승인","대여중","반납","대여불가","취소"));
        List<RentalBorrowerResponseDto> rentalBorrowerResponseDtoList=new ArrayList<>();
        for(RentalEntity rental:rentalEntityList){
            rentalBorrowerResponseDtoList.add(new RentalBorrowerResponseDto(rental));
        }

        return rentalBorrowerResponseDtoList;
    }

    // (물건을 빌려주는 사람)
    // 승인 전 대여신청 목록
    @Transactional(readOnly = true)
    public List<RentalLenderResponseDto> getAllLenderRequestList(String username) {

        // 로그인 ID로 회원 조회
        MemberEntity member = memberRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("회원을 찾을 수 없습니다."));

        // 회원 고유 ID
        Long memberId = member.getId();

        // 해당 회원이 등록한 물품의 대기 신청 조회
        List<RentalEntity> rentalEntityList =
                rentalRepository.findByItem_Member_IdAndRentalStatus(memberId, "대기");

        // Entity → DTO 변환
        List<RentalLenderResponseDto> rentalLenderResponseDtoList = new ArrayList<>();
        for (RentalEntity rental : rentalEntityList) {
            rentalLenderResponseDtoList.add(new RentalLenderResponseDto(rental));
        }

        return rentalLenderResponseDtoList;
    }
    // 승인 후 대여신청 목록
    @Transactional(readOnly = true)
    public List<RentalLenderResponseDto> getAllLenderRentalList(String username) {

        // 로그인 ID로 회원 조회
        MemberEntity member = memberRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("회원을 찾을 수 없습니다."));

        // 회원 고유 ID
        Long memberId = member.getId();

        // 해당 회원이 등록한 물품의 승인 후 대여 기록 조회
        List<RentalEntity> rentalEntityList =
                rentalRepository.findByItem_Member_IdAndRentalStatusIn(
                        memberId,
                        List.of("승인", "대여중", "반납", "대여불가", "취소")
                );

        // Entity → DTO 변환
        List<RentalLenderResponseDto> rentalLenderResponseDtoList = new ArrayList<>();

        for (RentalEntity rental : rentalEntityList) {
            rentalLenderResponseDtoList.add(new RentalLenderResponseDto(rental));
        }

        return rentalLenderResponseDtoList;
    }

    // rentalId로 Entity조회
    public RentalEntity findByRentalId(Long rentalId) {
        return rentalRepository.findById(rentalId)
                .orElseThrow(()-> new IllegalArgumentException("대여신청 내역이 없습니다."));
    }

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

    // 승인 후 대여중 처리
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

    // 기존 신청서 내용 전달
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

        rental.updateRequest(
                request.getRentalStartDate(),
                request.getRentalEndDate(),
                request.getRequestContent()
        );
    }

    // 대여하는 회원이 대여 신청 후 대기 상태일 때 신청 취소 시 기록 삭제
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

        // 4. 대기 상태인지 확인
        if (!"대기".equals(rental.getRentalStatus())) {
            throw new IllegalArgumentException("대기 상태인 신청만 취소할 수 있습니다.");
        }

        // 5. 취소 처리
        rental.updateRentalStatus("취소");

    }

}
