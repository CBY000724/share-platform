package com.example.project.item.dto;

import com.example.project.item.entity.ItemEntity;
import java.time.LocalDate;
import lombok.Getter;
import lombok.Setter;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.multipart.MultipartFile;

// 등록·수정 폼의 입력값을 받습니다. 검증 실패 시 같은 값을 화면에 다시 표시합니다.
@Getter
@Setter
public class ItemForm {
    private String title;
    private String description;
    private Integer price;
    private Long categoryId;
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate availableFrom;
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate availableUntil;
    private MultipartFile image;

    public static ItemForm from(ItemEntity item) {
        ItemForm form = new ItemForm();
        form.setTitle(item.getTitle());
        form.setDescription(item.getDescription());
        form.setPrice(item.getPrice());
        form.setAvailableFrom(item.getAvailableFrom());
        form.setAvailableUntil(item.getAvailableUntil());
        return form;
    }
}
