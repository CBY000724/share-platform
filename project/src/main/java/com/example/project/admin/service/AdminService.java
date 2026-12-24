package com.example.project.admin.service;

import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;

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
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AdminService {
    private final MemberRepository memberRepository;
    private final RentalRepository rentalRepository;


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
                        member.getEmail(), member.getRole(), member.getJoinedAt(), member.isSuspended(),
                        member.isPermanentlySuspended(), member.getSuspendedUntil(), member.getSuspensionReason());
                result.add(dto);
            }
        }
        return result;
    }

    @Transactional
    public void suspendMember(Long id, int days, String reason, String adminUsername) {
        checkAdmin(adminUsername);
        if (days != 0 && days != 3 && days != 7) {
            throw new IllegalArgumentException("정지 기간은 3일, 7일, 영구 정지만 가능합니다.");
        }
        if (reason == null || reason.isBlank() || reason.trim().length() > 500) {
            throw new IllegalArgumentException("정지 사유를 1~500자로 입력하세요.");
        }
        MemberEntity member = findTarget(id);
        member.suspend(reason.trim(), days, adminUsername);
    }

    @Transactional
    public void releaseSuspension(Long id, String adminUsername) {
        checkAdmin(adminUsername);
        findTarget(id).releaseSuspension();
    }

    private void checkAdmin(String username) {
        MemberEntity admin = memberRepository.findByUsername(username).orElse(null);
        if (admin == null || !"ADMIN".equals(admin.getRole()) || admin.isSuspended()) {
            throw new AccessDeniedException("관리자만 처리할 수 있습니다.");
        }
    }

    private MemberEntity findTarget(Long id) {
        MemberEntity member = memberRepository.findById(id).orElse(null);
        if (member == null) throw new IllegalArgumentException("회원을 찾을 수 없습니다.");
        if ("ADMIN".equals(member.getRole())) {
            throw new IllegalArgumentException("관리자 계정은 정지·해제 대상에서 제외됩니다.");
        }
        return member;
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
