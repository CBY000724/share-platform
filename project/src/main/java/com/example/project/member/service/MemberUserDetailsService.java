package com.example.project.member.service;

import com.example.project.member.entity.MemberEntity;
import com.example.project.member.repository.MemberRepository;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class MemberUserDetailsService implements UserDetailsService {
    private final MemberRepository repository;

    public MemberUserDetailsService(MemberRepository repository) {
        this.repository = repository;
    }

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        // Security가 로그인할 때 이 메서드를 호출하여 DB의 회원을 가져갑니다.
        Optional<MemberEntity> result = repository.findByUsername(username);
        if (result.isEmpty()) {
            throw new UsernameNotFoundException("회원을 찾을 수 없습니다.");
        }
        MemberEntity member = result.get();

        // 역할 구분 없이 로그인 여부만 검사하므로 권한 목록은 비워 둡니다.
        List<GrantedAuthority> authorities = new ArrayList<>();
        return new User(member.getUsername(), member.getPasswordHash(), authorities);
    }
}
