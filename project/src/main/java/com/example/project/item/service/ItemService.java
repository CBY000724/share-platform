package com.example.project.item.service;

import com.example.project.item.entity.CategoryEntity;
import com.example.project.item.entity.ItemEntity;
import com.example.project.item.repository.ItemRepository;
import com.example.project.member.entity.MemberEntity;
import com.example.project.member.repository.MemberRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.project.item.dto.ItemViewDto;
import com.example.project.member.service.ProfileImageProcessor;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ItemService {

        private final ItemRepository itemRepository;
        private final CategoryService categoryService; // 분리된 카테고리 서비스
        private final MemberRepository memberRepository;
        private final ProfileImageProcessor imageProcessor;
//아이템 등록
        @Transactional
        public Long createItem(String title, String description, Integer price, Long categoryId, Long memberId) {
            validateItem(title, description, price);
            // 카테고리 조회
            CategoryEntity category = categoryService.findById(categoryId);
            MemberEntity member = memberRepository.findById(memberId)
                    .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 회원입니다. id=" + memberId));
            ItemEntity item = new ItemEntity(title, description, price, category,member);
            ItemEntity savedItem = itemRepository.save(item);

            return savedItem.getId();
        }
// 전체 아이템 목록 조회
        public List<ItemEntity> findAllItems() {
            return itemRepository.findAll();
        }
//특정 카테고리
        public List<ItemEntity> findItemsByCategory(Long categoryId,org.springframework.data.domain.Pageable pageable) {
            return itemRepository.findByCategoryId(categoryId, pageable);
        }

//     물건 상세 조회
    public ItemEntity findById(Long id) {
        return itemRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "존재하지 않는 물품입니다."));
    }

// 물건 검색
    public List<ItemEntity> findItemsByTitle(String title) {
        return itemRepository.findByTitleContaining(title);
    }
// 물건 수정
    @Transactional
    public void updateItem(Long id, String title, String description, Integer price) {
        ItemEntity item = findById(id);
        validateItem(title, description, price);
        item.update(title.trim(), description, price);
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

    public List<ItemViewDto> findItemsByCategoryForView(Long categoryId, int page) {
        if (page < 0) {
            throw new IllegalArgumentException("페이지 번호는 0 이상이어야 합니다.");
        }
        org.springframework.data.domain.Pageable pageable = org.springframework.data.domain.PageRequest.of(
                page, 6, org.springframework.data.domain.Sort.by("id").descending());
        List<ItemEntity> items = itemRepository.findByCategoryId(categoryId, pageable);
        return toViewList(items);
    }

    public List<ItemViewDto> findItemsForView(String keyword) {
        List<ItemEntity> items;
        if (keyword != null && !keyword.isBlank()) {
            items = itemRepository.findByTitleContaining(keyword.trim());
        } else {
            items = itemRepository.findAll();
        }
        return toViewList(items);
    }

    private List<ItemViewDto> toViewList(List<ItemEntity> items) {
        List<ItemViewDto> result = new ArrayList<>();
        for (ItemEntity item : items) {
            result.add(new ItemViewDto(item));
        }
        return result;
    }

    public ItemViewDto findItemForView(Long id) {
        // 트랜잭션 안에서 연관 데이터를 읽어 DTO로 바꿉니다.
        return new ItemViewDto(findById(id));
    }

    public byte[] findImage(Long id) {
        return findById(id).getImageBytes();
    }

    public boolean canManage(Long id, String username) {
        if (username == null) {
            return false;
        }
        MemberEntity member = memberRepository.findByUsername(username).orElse(null);
        if (member == null) {
            return false;
        }
        ItemEntity item = findById(id);
        if ("ADMIN".equals(member.getRole())) {
            return true;
        }
        return item.getMember() != null && member.getId().equals(item.getMember().getId());
    }

    public void checkOwner(Long id, String username) {
        if (!canManage(id, username)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "본인의 물품만 수정·삭제할 수 있습니다.");
        }
    }

    @Transactional
    public Long createItemWithImage(String title, String description, Integer price, Long categoryId,
                                    String username, MultipartFile file) {
        MemberEntity member = memberRepository.findByUsername(username).orElse(null);
        if (member == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        }
        byte[] image = null;
        if (file != null && !file.isEmpty()) {
            image = imageProcessor.process(file);
        }
        Long id = createItem(title, description, price, categoryId, member.getId());
        if (image != null) {
            findById(id).changeImage(image);
        }
        return id;
    }

    @Transactional
    public void updateOwnedItem(Long id, String title, String description, Integer price, String username) {
        checkOwner(id, username);
        updateItem(id, title, description, price);
    }

    @Transactional
    public void deleteOwnedItem(Long id, String username) {
        checkOwner(id, username);
        deleteItem(id);
    }

    private void validateItem(String title, String description, Integer price) {
        if (title == null || title.isBlank() || title.length() > 255) {
            throw new IllegalArgumentException("물품명은 1~255자로 입력하세요.");
        }
        if (description != null && description.length() > 255) {
            throw new IllegalArgumentException("설명은 255자 이하로 입력하세요.");
        }
        if (price == null || price < 0) {
            throw new IllegalArgumentException("가격은 0 이상의 숫자로 입력하세요.");
        }
    }


}



