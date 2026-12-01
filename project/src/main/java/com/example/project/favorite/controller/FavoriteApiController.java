package com.example.project.favorite.controller;

import com.example.project.favorite.service.FavoriteService;
import java.security.Principal;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

// 페이지 이동 없이 로그인 회원의 찜 상태를 JSON으로 조회·변경합니다.
@RestController
@RequiredArgsConstructor
@RequestMapping("/member/me/favorites/api")
public class FavoriteApiController {
    private final FavoriteService favoriteService;

    // 1. 내 찜 목록 조회: 찜한 물품 번호 목록 반환
    @GetMapping
    public ResponseEntity<List<Long>> ids(Principal principal) {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore())
                .body(favoriteService.getFavoriteItemIds(principal.getName()));
    }

    // 2. 찜 등록: 물품을 내 찜 목록에 추가하고 결과 반환
    @PostMapping("/{itemId}")
    public Map<String, Boolean> add(@PathVariable Long itemId, Principal principal) {
        favoriteService.addFavorite(principal.getName(), itemId);
        return Map.of("favorite", true);
    }

    // 3. 찜 해제: 내 찜 목록에서 물품을 제거하고 결과 반환
    @PostMapping("/{itemId}/delete")
    public Map<String, Boolean> remove(@PathVariable Long itemId, Principal principal) {
        favoriteService.removeFavorite(principal.getName(), itemId);
        return Map.of("favorite", false);
    }
}
