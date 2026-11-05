package com.example.project.rental.service;

import com.example.project.item.entity.ItemEntity;
import com.example.project.item.repository.ItemRepository;
import com.example.project.member.entity.MemberEntity;
import com.example.project.member.repository.MemberRepository;
import com.example.project.rental.dto.RentalBorrowerResponseDto;
import com.example.project.rental.dto.RentalRequestDto;
import com.example.project.rental.entity.RentalEntity;
import com.example.project.rental.repository.RentalRepository;
import org.jspecify.annotations.Nullable;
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
    public void saveRentalRequest(RentalRequestDto request, String userName) {
        MemberEntity member=memberRepository.findByUsername(userName).orElseThrow(()->new IllegalArgumentException("회원을 찾을 수 없습니다."));

        Long itemId=request.getItemId();
        ItemEntity item=itemRepository.findById(itemId)
                        .orElseThrow(()->new IllegalArgumentException("해당 물건이 없습니다."));

        RentalEntity rentalEntity=new RentalEntity(
                member,
                item,
                request.getRentalStartDate(),
                request.getRentalEndDate(),
                request.getRequestContent()
        );
        rentalRepository.save(rentalEntity);
    }

    // 미로그인상태 save
//    public void saveRentalRequest(RentalRequestDto request) {
//
//        Long itemId=request.getItemId();
//        ItemEntity item=itemRepository.findById(itemId)
//                .orElseThrow(()->new IllegalArgumentException("해당 물건이 없습니다."));
//
//        RentalEntity rentalEntity=new RentalEntity(
//                item,
//                request.getRentalStartDate(),
//                request.getRentalEndDate(),
//                request.getRequestContent()
//        );
//        rentalRepository.save(rentalEntity);
//    }

    // 승인 전 대여신청 목록
//    @Transactional(readOnly = true)
//    public List<RentalBorrowerResponseDto> getAllRequestList(Long memberId) {
//
//        List<RentalEntity> rentalEntityList= rentalRepository.findByMemberIdAndRentalStatus(memberId,"대기");
//
//        List<RentalBorrowerResponseDto> rentalBorrowerResponseDtoList=new ArrayList<>();
//
//        for(RentalEntity rental:rentalEntityList){
//            rentalBorrowerResponseDtoList.add(new RentalBorrowerResponseDto(rental));
//        }
//
//        return rentalBorrowerResponseDtoList;
//    }
//    // 승인 후 대여신청 목록
//    @Transactional(readOnly = true)
//    public List<RentalBorrowerResponseDto> getAllRentalList(Long memberId) {
//
//        List<RentalEntity> rentalEntityList= rentalRepository.findByMemberIdAndRentalStatusIn(memberId,List.of("승인","대여중","반납","대여불가","취소"));
//
//        List<RentalBorrowerResponseDto> rentalBorrowerResponseDtoList=new ArrayList<>();
//
//        for(RentalEntity rental:rentalEntityList){
//            rentalBorrowerResponseDtoList.add(new RentalBorrowerResponseDto(rental));
//        }
//
//        return rentalBorrowerResponseDtoList;
//    }

    // 승인 전 대여신청 목록
    @Transactional(readOnly = true)
    public List<RentalBorrowerResponseDto> getAllRequestList(String username) {
        // 로그인 ID로 회원 조회
        MemberEntity member = memberRepository.findByUsername(username)
                .orElseThrow(()->new IllegalArgumentException("회원을 찾을 수 없습니다."));
        // 회원 고유 ID 가져오기
        Long memberId=member.getId();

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

        List<RentalEntity> rentalEntityList = rentalRepository.findByMemberIdAndRentalStatusIn(memberId,List.of("승인","대여중","반납","대여불가","취소"));
        List<RentalBorrowerResponseDto> rentalBorrowerResponseDtoList=new ArrayList<>();
        for(RentalEntity rental:rentalEntityList){
            rentalBorrowerResponseDtoList.add(new RentalBorrowerResponseDto(rental));
        }

        return rentalBorrowerResponseDtoList;
    }
}
