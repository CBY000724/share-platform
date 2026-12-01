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
import java.time.LocalDate;
import com.example.project.rental.repository.RentalRepository;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ItemService {

        private final ItemRepository itemRepository;
        private final CategoryService categoryService; // 분리된 카테고리 서비스
        private final MemberRepository memberRepository;
        private final RentalRepository rentalRepository;
//아이템 등록
        @Transactional
        public Long createItem(String title, String description, Integer price, Long categoryId, Long memberId,
                               LocalDate availableFrom, LocalDate availableUntil, MultipartFile image) {
            validateItemInput(title, price);
            validateAvailabilityInput(availableFrom, availableUntil);
            if (availableFrom.isBefore(LocalDate.now())) {
                throw new IllegalArgumentException("대여 가능 시작일은 오늘 이후로 선택해 주세요.");
            }
            // 카테고리 조회
            CategoryEntity category = categoryService.findById(categoryId);
            MemberEntity member = memberRepository.findById(memberId)
                    .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 회원입니다. id=" + memberId));
            ItemEntity item = new ItemEntity(title.trim(), description, price, category,member);
            item.updateAvailability(availableFrom, availableUntil);

            // 사진이 있으면 파일로 저장하고 경로를 기록
            if (image != null && !image.isEmpty()) {
                item.updateImageUrl(saveImage(image));
            }

            ItemEntity savedItem = itemRepository.save(item);

            return savedItem.getId();
        }

// 사진 저장 (uploads/item 폴더)
private String saveImage(MultipartFile image) {
    if (image.getSize() > 2 * 1024 * 1024) {
        throw new IllegalArgumentException("사진은 2MB 이하로 선택해 주세요.");
    }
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
    public ItemEntity findDetailById(Long id) {
        return itemRepository.findDetailById(id)
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 물건입니다. id=" + id));
    }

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
    public void updateItem(Long id, String title, String description, Integer price,
                           LocalDate availableFrom, LocalDate availableUntil) {
        ItemEntity item = itemRepository.findByIdForUpdate(id)
                .orElseThrow(() -> new IllegalArgumentException("물품을 찾을 수 없습니다."));
        validateItemInput(title, price);
        // 기간 미설정인 기존 물품은 두 칸을 모두 비워 기존 동작을 유지할 수 있습니다.
        if (availableFrom != null || availableUntil != null) {
            validateAvailabilityInput(availableFrom, availableUntil);
            if (availableFrom.isBefore(LocalDate.now()) && !availableFrom.equals(item.getAvailableFrom())) {
                throw new IllegalArgumentException("새로 설정하는 대여 가능 시작일은 오늘 이후여야 합니다.");
            }
        } else if (item.getAvailableFrom() != null || item.getAvailableUntil() != null) {
            throw new IllegalArgumentException("대여 가능 시작일과 종료일을 입력해 주세요.");
        }
        // 이미 승인·결제된 대여가 가능 기간 밖으로 밀려나지 않게 합니다.
        for (var rental : rentalRepository.findByItem_IdAndRentalStatusIn(id, List.of("승인", "대여중"))) {
            if ((availableFrom != null && rental.getRentalStartDate().toLocalDate().isBefore(availableFrom))
                    || (availableUntil != null && rental.getRentalEndDate().toLocalDate().isAfter(availableUntil))) {
                throw new IllegalArgumentException("이미 승인되었거나 대여 중인 기간을 제외할 수 없습니다.");
            }
        }
        item.update(title.trim(), description, price);
        item.updateAvailability(availableFrom, availableUntil);
    }

    private void validateItemInput(String title, Integer price) {
        if (title == null || title.isBlank() || title.trim().length() > 255) {
            throw new IllegalArgumentException("물품 이름은 1~255자로 입력해 주세요.");
        }
        if (price == null || price < 100) {
            throw new IllegalArgumentException("대여료는 100원 이상 입력해 주세요.");
        }
    }

    private void validateAvailabilityInput(LocalDate from, LocalDate until) {
        if (from == null || until == null) {
            throw new IllegalArgumentException("대여 가능 시작일과 종료일을 입력해 주세요.");
        }
        if (!until.isAfter(from)) {
            throw new IllegalArgumentException("대여 가능 종료일은 시작일보다 뒤여야 합니다.");
        }
    }
// 물건 삭제 기능
    @Transactional
    public void deleteItem(Long id) {
        ItemEntity item = findById(id);
        itemRepository.delete(item);
    }
    // 로그인한 회원이 이 물품의 등록자인지 확인
    public boolean isOwner(Long itemId, String username) {
        ItemEntity item = findById(itemId);
        return item.getMember() != null && item.getMember().getUsername().equals(username);
    }
}



