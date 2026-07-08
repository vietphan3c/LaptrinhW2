package com.sportshop.service;

import com.sportshop.model.Brand;
import com.sportshop.repository.BrandRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.*;
import java.text.Normalizer;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.regex.Pattern;

@Service
@RequiredArgsConstructor
public class BrandService {

    private final BrandRepository brandRepository;

    private static final String UPLOAD_DIR = "src/main/resources/static/uploads/brands/";
    private static final String PUBLIC_PATH = "/uploads/brands/";
    private static final Set<String> ALLOWED_TYPES = Set.of("image/jpeg", "image/png", "image/webp", "image/gif");
    private static final long MAX_FILE_SIZE = 5L * 1024 * 1024; // 5MB

    // ===================== ADMIN =====================

    public List<Brand> getAllBrands() {
        return brandRepository.findAllByOrderByNameAsc();
    }

    public Brand getBrandById(Long id) {
        return brandRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy brand với id: " + id));
    }

    /**
     * Dùng chung cho cả thêm mới và cập nhật, giống savePost() trong PostService.
     */
    public Brand saveBrand(Brand brand, MultipartFile logoFile) throws IOException {
        brandRepository.findByName(brand.getName()).ifPresent(existing -> {
            if (brand.getId() == null || !existing.getId().equals(brand.getId())) {
                throw new RuntimeException("Tên brand \"" + brand.getName() + "\" đã tồn tại");
            }
        });

        if (brand.getId() != null) {
            Brand existing = getBrandById(brand.getId());
            brand.setCreatedAt(existing.getCreatedAt());
            brand.setSlug((existing.getName().equals(brand.getName()) && existing.getSlug() != null)
                    ? existing.getSlug()
                    : generateUniqueSlug(brand.getName()));

            if (logoFile == null || logoFile.isEmpty()) {
                brand.setLogoUrl(existing.getLogoUrl());
            } else {
                brand.setLogoUrl(storeLogo(logoFile));
                deleteFileQuietly(existing.getLogoUrl());
            }
        } else {
            brand.setSlug(generateUniqueSlug(brand.getName()));
            if (logoFile != null && !logoFile.isEmpty()) {
                brand.setLogoUrl(storeLogo(logoFile));
            }
        }
        if (brand.getStatus() == null) {
            brand.setStatus(Brand.BrandStatus.ACTIVE);
        }
        return brandRepository.save(brand);
    }

    public void deleteBrand(Long id) {
        Brand brand = getBrandById(id);
        deleteFileQuietly(brand.getLogoUrl());
        brandRepository.delete(brand);
    }

    // ===================== PUBLIC =====================

    // Chỉ hiện brand ACTIVE - brand ngừng bán (INACTIVE) không hiện với khách nhưng vẫn giữ lại dữ liệu
    public List<Brand> getActiveBrands() {
        return brandRepository.findByStatusOrderByNameAsc(Brand.BrandStatus.ACTIVE);
    }

    // ===================== HELPERS =====================

    private String storeLogo(MultipartFile file) throws IOException {
        if (file.getSize() > MAX_FILE_SIZE) {
            throw new RuntimeException("Kích thước ảnh vượt quá 5MB");
        }
        if (file.getContentType() == null || !ALLOWED_TYPES.contains(file.getContentType())) {
            throw new RuntimeException("Chỉ chấp nhận ảnh JPEG, PNG, WEBP hoặc GIF");
        }

        String ext = "";
        String original = file.getOriginalFilename();
        if (original != null && original.contains(".")) {
            ext = original.substring(original.lastIndexOf('.'));
        }
        String fileName = UUID.randomUUID() + ext;

        Path uploadPath = Paths.get(UPLOAD_DIR);
        if (!Files.exists(uploadPath)) {
            Files.createDirectories(uploadPath);
        }
        Files.copy(file.getInputStream(), uploadPath.resolve(fileName), StandardCopyOption.REPLACE_EXISTING);
        return PUBLIC_PATH + fileName;
    }

    private void deleteFileQuietly(String publicUrl) {
        if (publicUrl == null || publicUrl.isBlank()) return;
        try {
            String fileName = publicUrl.substring(publicUrl.lastIndexOf('/') + 1);
            Files.deleteIfExists(Paths.get(UPLOAD_DIR).resolve(fileName));
        } catch (IOException ignored) {
            // Không làm fail thao tác chính chỉ vì không xoá được file cũ
        }
    }

    private static final Pattern NON_LATIN = Pattern.compile("[^\\w-]");
    private static final Pattern WHITESPACE = Pattern.compile("[\\s]+");

    private String generateUniqueSlug(String name) {
        String base = toSlug(name);
        String slug = base;
        int counter = 1;
        while (brandRepository.existsBySlug(slug)) {
            slug = base + "-" + counter++;
        }
        return slug;
    }

    private String toSlug(String input) {
        String noWhitespace = WHITESPACE.matcher(input).replaceAll("-");
        String normalized = Normalizer.normalize(noWhitespace, Normalizer.Form.NFD)
                .replaceAll("\\p{InCombiningDiacriticalMarks}+", "")
                .replace('đ', 'd').replace('Đ', 'D');
        String slug = NON_LATIN.matcher(normalized).replaceAll("");
        return slug.toLowerCase().replaceAll("-+", "-").replaceAll("^-|-$", "");
    }
}