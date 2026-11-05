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

    // 승인 처리
    @Transactional
    public void approveRental(Long rentalId) {

    }

    // 기존 신청서 내용 전달
    @Transactional(readOnly = true)
    public RentalRequestDto getRequestEdit(Long rentalId, String username) {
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
    public void updateRquestEdit(Long rentalId, RentalRequestDto request, String username) {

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


}
