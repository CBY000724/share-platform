package com.example.project.rental.service;

import com.example.project.member.entity.MemberEntity;
import com.example.project.member.repository.MemberRepository;
import com.example.project.rental.dto.RentalBorrowerResponseDto;
import com.example.project.rental.dto.RentalLenderResponseDto;
import com.example.project.rental.entity.RentalEntity;
import com.example.project.rental.repository.RentalRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

// (조회 서비스) 대여 목록 조회 관련 서비스
@Service
// 의존성 주입 방식 통일화 Autowired -> RequiredArgsConstructor (생성자를 통해 주입)
@RequiredArgsConstructor
public class RentalSelectService {

    private final RentalRepository rentalRepository;
    private final MemberRepository memberRepository;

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
        List<RentalEntity> rentalEntityList = rentalRepository.findByMember_IdAndRentalStatus(memberId,"대기");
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
        List<RentalEntity> rentalEntityList = rentalRepository
                .findByMember_IdAndRentalStatusIn(memberId,
                        List.of("승인", "대여중", "반납", "대여불가", "취소"));
        List<RentalBorrowerResponseDto> rentalBorrowerResponseDtoList=new ArrayList<>();
        for(RentalEntity rental:rentalEntityList){
            rentalBorrowerResponseDtoList.add(new RentalBorrowerResponseDto(rental));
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

        return Optional.of(new RentalBorrowerResponseDto(rental));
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

        return Optional.of(new RentalLenderResponseDto(rental));
    }

    @Transactional(readOnly = true)
    public List<RentalEntity> reversedPeriods(Long itemId){
      return rentalRepository.findByItem_IdAndRentalStatusIn(itemId,List.of("승인", "대여중"));
    }
}
