package com.example.project.member.service;

import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;
import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.ImageInputStream;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Iterator;

@Component
public class ProfileImageProcessor {
    public static final long MAX_BYTES = 2 * 1024 * 1024;

    // ImageIO는 Java 기본 이미지 도구입니다. 파일 이름이 아닌 내용을 검사해야 안전합니다.
    // try (...)는 파일 읽기 자원을 자동으로 닫는 문법입니다.
    public byte[] process(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("이미지를 선택해 주세요.");
        }
        if (file.getSize() > MAX_BYTES) {
            throw new IllegalArgumentException("이미지는 2MB 이하로 선택해 주세요.");
        }
        // 확장자나 브라우저의 Content-Type 대신 실제 파일을 읽어서 검사합니다.
        try (ImageInputStream input = ImageIO.createImageInputStream(new ByteArrayInputStream(file.getBytes()))) {
            Iterator<ImageReader> readers = ImageIO.getImageReaders(input);
            if (!readers.hasNext()) {
                throw invalidImage();
            }
            ImageReader reader = readers.next();
            try {
                String format = reader.getFormatName();
                if (!format.equalsIgnoreCase("JPEG") && !format.equalsIgnoreCase("PNG")) {
                    throw invalidImage();
                }
                reader.setInput(input, true, true);
                int width = reader.getWidth(0);
                int height = reader.getHeight(0);
                if (width < 1 || height < 1 || width > 4096 || height > 4096) {
                    throw new IllegalArgumentException("이미지의 가로·세로는 각각 4096px 이하여야 합니다.");
                }
                BufferedImage source = reader.read(0);
                double scale = Math.min(1.0, 512.0 / Math.max(width, height));
                // 가로·세로 비율을 유지하면서 최대 512px로 줄입니다.
                int resizedWidth = Math.max(1, (int) (width * scale));
                int resizedHeight = Math.max(1, (int) (height * scale));
                BufferedImage resized = new BufferedImage(resizedWidth, resizedHeight, BufferedImage.TYPE_INT_ARGB);
                Graphics2D graphics = resized.createGraphics();
                try {
                    graphics.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
                    graphics.drawImage(source, 0, 0, resized.getWidth(), resized.getHeight(), null);
                } finally {
                    // 그림을 그리는 데 사용한 자원을 반납합니다.
                    graphics.dispose();
                }
                // PNG로 다시 인코딩하여 크기를 줄이고 원본 파일의 메타데이터를 제거합니다.
                ByteArrayOutputStream output = new ByteArrayOutputStream();
                if (!ImageIO.write(resized, "png", output)) {
                    throw invalidImage();
                }
                return output.toByteArray();
            } finally {
                reader.dispose();
            }
        } catch (IOException e) {
            throw invalidImage();
        }
    }
    private IllegalArgumentException invalidImage() {
        return new IllegalArgumentException("정상적인 JPG 또는 PNG 이미지를 선택해 주세요.");
    }
}
