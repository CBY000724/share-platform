package com.example.project.item.service;

import com.example.project.item.dto.itemListDto;
import org.springframework.data.domain.Pageable;
import com.example.project.item.entity.CategoryEntity;
import com.example.project.item.entity.ItemEntity;
import com.example.project.item.repository.ItemRepository;
import com.example.project.member.entity.MemberEntity;
import com.example.project.member.repository.MemberRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Map;
import java.util.UUID;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ItemService {

        private final ItemRepository itemRepository;
        private final CategoryService categoryService; // 분리된 카테고리 서비스
        private final MemberRepository memberRepository;
//아이템 등록
        @Transactional
        public Long createItem(String title, String description, Integer price, Long categoryId, Long memberId,MultipartFile image) {
            // 카테고리 조회
            CategoryEntity category = categoryService.findById(categoryId);
            MemberEntity member = memberRepository.findById(memberId)
                    .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 회원입니다. id=" + memberId));
            ItemEntity item = new ItemEntity(title, description, price, category,member);

            // 사진이 있으면 파일로 저장하고 경로를 기록
            if (image != null && !image.isEmpty()) {
                item.updateImageUrl(saveImage(image));
            }

            ItemEntity savedItem = itemRepository.save(item);

            return savedItem.getId();
        }

// 사진 저장 (uploads/item 폴더)
private String saveImage(MultipartFile image) {
    Map<String, String> allowed = Map.of(
            "image/jpeg", ".jpg",
            "image/png", ".png",
            "image/gif", ".gif",
            "image/webp", ".webp");
    String extension = allowed.get(image.getContentType());
    if (extension == null) {
        throw new IllegalArgumentException("jpg, png, gif, webp 사진만 등록할 수 있습니다.");
    }
    try {
        Path directory = Paths.get("uploads", "item");
        Files.createDirectories(directory);
        String fileName = UUID.randomUUID() + extension;
        image.transferTo(directory.resolve(fileName).toAbsolutePath());
        return "/uploads/item/" + fileName;
    } catch (IOException e) {
        throw new IllegalStateException("사진 저장에 실패했습니다.", e);
    }
}
// 전체 아이템 목록 조회
        public List<ItemEntity> findAllItems() {
            return itemRepository.findAll();
        }
//특정 카테고리
        public List<ItemEntity> findItemsByCategory(Long categoryId,org.springframework.data.domain.Pageable pageable) {
            return itemRepository.findByCategoryId(categoryId, pageable);
        }
    // 전체 상품 목록을 DTO로 변환 (전체보기용)
    public List<itemListDto> findAllItemList(Pageable pageable) {
        List<ItemEntity> items = itemRepository.findAll(pageable).getContent();
        List<itemListDto> result = new ArrayList<>();

        for (ItemEntity item : items) {
            result.add(new itemListDto(item));
        }

        return result;
    }


    // 카테고리별 상품 목록을 DTO로 변환
    public List<itemListDto> findItemList(Long categoryId, Pageable pageable) {

        List<ItemEntity> items =
                itemRepository.findByCategoryId(categoryId, pageable);

        List<itemListDto> result = new ArrayList<>();

        for (ItemEntity item : items) {
            result.add(new itemListDto(item));
        }

        return result;
    }

//     물건 상세 조회
    public ItemEntity findById(Long id) {
        return itemRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 물건입니다. id=" + id));
    }

// 물건 검색
    public List<ItemEntity> findItemsByTitle(String title) {
        return itemRepository.findByTitleContaining(title);
    }
// 물건 수정
    @Transactional
    public void updateItem(Long id, String title, String description, Integer price) {
        ItemEntity item = findById(id);
        item.update(title, description, price);
    }
// 물건 삭제 기능
    @Transactional
    public void deleteItem(Long id) {
        ItemEntity item = findById(id);
        itemRepository.delete(item);
    }
    public List<ItemEntity> findItemsByCategoryWithPaging(Long categoryId, org.springframework.data.domain.Pageable pageable) {
        return itemRepository.findByCategoryId(categoryId, pageable);
    }
    // 로그인한 회원이 이 물품의 등록자인지 확인
    public boolean isOwner(Long itemId, String username) {
        ItemEntity item = findById(itemId);
        return item.getMember() != null && item.getMember().getUsername().equals(username);
    }
    public List<ItemEntity> findAllItemsByCategory(Long categoryId) {
        return itemRepository.findByCategoryId(categoryId);
    }
}



