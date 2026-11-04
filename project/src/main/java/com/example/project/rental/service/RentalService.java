package com.example.project.rental.service;

import com.example.project.item.entity.ItemEntity;
import com.example.project.item.repository.ItemRepository;
import com.example.project.member.entity.MemberEntity;
import com.example.project.member.repository.MemberRepository;
import com.example.project.rental.dto.RentalRequestDto;
import com.example.project.rental.entity.RentalEntity;
import com.example.project.rental.repository.RentalRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class RentalService {

    @Autowired
    private RentalRepository rentalRepository;
    @Autowired
    private MemberRepository memberRepository;
    @Autowired
    private ItemRepository itemRepository;

    // 로그인상태 save
//    public void saveRentalRequest(RentalRequestDto request, String userName) {
//        MemberEntity member=memberRepository.findByUsername(userName).orElseThrow(()->new IllegalArgumentException("회원을 찾을 수 없습니다."));
//
//        Long itemId=request.getItemId();
//        ItemEntity item=itemRepository.findById(itemId)
//                        .orElseThrow(()->new IllegalArgumentException("해당 물건이 없습니다."));
//
//        RentalEntity rentalEntity=new RentalEntity(
//                member,
//                item,
//                request.getRentalStartDate(),
//                request.getRentalEndDate(),
//                request.getRequestContent()
//        );
//        rentalRepository.save(rentalEntity);
//    }

    // 미로그인상태 save
    public void saveRentalRequest(RentalRequestDto request) {

        Long itemId=request.getItemId();
        ItemEntity item=itemRepository.findById(itemId)
                .orElseThrow(()->new IllegalArgumentException("해당 물건이 없습니다."));

        RentalEntity rentalEntity=new RentalEntity(
                item,
                request.getRentalStartDate(),
                request.getRentalEndDate(),
                request.getRequestContent()
        );
        rentalRepository.save(rentalEntity);
    }
}
