package com.example.project.favorite.controller;

import com.example.project.favorite.service.FavoriteService;
import java.security.Principal;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

// 페이지 이동 없이 하트 상태를 조회·변경합니다. 회원 ID는 요청값 대신 로그인 정보에서 가져옵니다.
@RestController
@RequiredArgsConstructor
@RequestMapping("/member/me/favorites/api")
public class FavoriteApiController {
    private final FavoriteService favoriteService;

    @GetMapping
    public ResponseEntity<List<Long>> ids(Principal principal) {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore())
                .body(favoriteService.getFavoriteItemIds(principal.getName()));
    }

    @PostMapping("/{itemId}")
    public Map<String, Boolean> add(@PathVariable Long itemId, Principal principal) {
        favoriteService.addFavorite(principal.getName(), itemId);
        return Map.of("favorite", true);
    }

    @PostMapping("/{itemId}/delete")
    public Map<String, Boolean> remove(@PathVariable Long itemId, Principal principal) {
        favoriteService.removeFavorite(principal.getName(), itemId);
        return Map.of("favorite", false);
    }
}
