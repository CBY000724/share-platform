package com.example.project.favorite.service;

import com.example.project.item.entity.ItemEntity;
import com.example.project.item.repository.ItemRepository;
import com.example.project.member.entity.MemberEntity;
import com.example.project.member.repository.MemberRepository;
import com.example.project.favorite.entity.FavoriteEntity;
import com.example.project.favorite.repository.FavoriteRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@RequiredArgsConstructor
public class FavoriteService {
    private final FavoriteRepository favoriteRepository;
    private final MemberRepository memberRepository;
    private final ItemRepository itemRepository;

    public List<ItemEntity> getFavorites(String username, Long categoryId) {
        return favoriteRepository.findItemsByMemberId(findMember(username).getId(), categoryId);
    }

    public boolean isFavorite(String username, Long itemId) {
        return favoriteRepository.existsByMemberIdAndItemId(findMember(username).getId(), itemId);
    }

    public List<Long> getFavoriteItemIds(String username) {
        return favoriteRepository.findItemIdsByMemberId(findMember(username).getId());
    }

    public void addFavorite(String username, Long itemId) {
        MemberEntity member = findMember(username);
        ItemEntity item = itemRepository.findById(itemId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "물품을 찾을 수 없습니다."));
        if (item.getMember() != null && member.getId().equals(item.getMember().getId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "본인이 등록한 물품은 찜할 수 없습니다.");
        }
        if (favoriteRepository.existsByMemberIdAndItemId(member.getId(), itemId)) {
            return;
        }
        try {
            favoriteRepository.saveAndFlush(new FavoriteEntity(member, item));
        } catch (DataIntegrityViolationException error) {
            // 동시에 같은 찜이 등록된 경우 이미 저장된 한 건을 사용합니다.
            if (!favoriteRepository.existsByMemberIdAndItemId(member.getId(), itemId)) {
                throw error;
            }
        }
    }

    @Transactional
    public void removeFavorite(String username, Long itemId) {
        favoriteRepository.deleteFavorite(findMember(username).getId(), itemId);
    }

    private MemberEntity findMember(String username) {
        return memberRepository.findByUsername(username)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.FORBIDDEN, "로그인한 회원을 찾을 수 없습니다."));
    }
}
