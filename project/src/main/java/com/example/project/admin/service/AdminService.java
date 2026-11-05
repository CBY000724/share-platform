package com.example.project.admin.service;

import com.example.project.admin.dto.AdminMemberDto;
import com.example.project.admin.dto.AdminRentalDto;
import com.example.project.member.entity.MemberEntity;
import com.example.project.member.repository.MemberRepository;
import com.example.project.rental.entity.RentalEntity;
import com.example.project.rental.repository.RentalRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

@Service
@Transactional(readOnly = true)
public class AdminService {
    private final MemberRepository memberRepository;
    private final RentalRepository rentalRepository;

    public AdminService(MemberRepository memberRepository, RentalRepository rentalRepository) {
        this.memberRepository = memberRepository;
        this.rentalRepository = rentalRepository;
    }

    public long countMembers() {
        return memberRepository.count();
    }

    public long countRentals() {
        return rentalRepository.count();
    }

    public List<AdminMemberDto> findMembers(String keyword) {
        // 임시 화면은 기본 findAll과 반복문으로 검색합니다. 데이터가 많아지면 DB 검색·페이징으로 확장합니다.
        List<MemberEntity> members = memberRepository.findAll(Sort.by(Sort.Direction.DESC, "id"));
        List<AdminMemberDto> result = new ArrayList<>();
        String search = keyword.trim().toLowerCase(Locale.ROOT);
        for (MemberEntity member : members) {
            boolean matchedUsername = member.getUsername().toLowerCase(Locale.ROOT).contains(search);
            boolean matchedName = member.getName().toLowerCase(Locale.ROOT).contains(search);
            if (matchedUsername || matchedName) {
                AdminMemberDto dto = new AdminMemberDto(member.getId(), member.getUsername(), member.getName(),
                        member.getEmail(), member.getRole(), member.getJoinedAt());
                result.add(dto);
            }
        }
        return result;
    }

    public List<AdminRentalDto> findRentals() {
        List<RentalEntity> rentals = rentalRepository.findAllForAdmin();
        List<AdminRentalDto> result = new ArrayList<>();
        for (RentalEntity rental : rentals) {
            AdminRentalDto dto = new AdminRentalDto(rental.getId(), rental.getMember().getUsername(),
                    rental.getMember().getName(), rental.getItem().getId(), rental.getItem().getTitle(),
                    rental.getRentalStartDate(), rental.getRentalEndDate(), rental.getRentalStatus());
            result.add(dto);
        }
        return result;
    }
}
