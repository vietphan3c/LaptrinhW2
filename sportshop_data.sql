-- =============================================
--  SPORTSHOP - Database Setup & Sample Data
--  Chạy file này trong MySQL Workbench hoặc cmd
-- =============================================

CREATE DATABASE IF NOT EXISTS sportshop CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE sportshop;

-- ===== CATEGORIES =====
INSERT INTO categories (name, slug, description) VALUES
('Giày thể thao', 'giay-the-thao', 'Giày chạy bộ, giày bóng đá, giày gym'),
('Quần áo thể thao', 'quan-ao-the-thao', 'Áo, quần tập gym, chạy bộ'),
('Dụng cụ tập gym', 'dung-cu-tap-gym', 'Tạ, dây nhảy, thảm yoga, gang tay'),
('Bóng đá', 'bong-da', 'Bóng, giày bóng đá, áo đấu'),
('Bơi lội', 'boi-loi', 'Kính bơi, mũ bơi, áo bơi'),
('Tennis & Cầu lông', 'tennis-cau-long', 'Vợt, bóng, giày chuyên dụng');

-- ===== ADMIN ACCOUNT =====
-- Password: admin123 (BCrypt encoded)
INSERT INTO users (full_name, email, password, phone, role) VALUES
('Admin SportShop', 'admin@sportshop.vn', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBpwTHKQEp6tKy', '0909000001', 'ADMIN');

-- ===== USER ACCOUNT =====
-- Password: user123
INSERT INTO users (full_name, email, password, phone, role) VALUES
('Nguyễn Văn A', 'user@sportshop.vn', '$2a$10$8K1p/a0dR6xxBmVMBW9lkOvwpkCR.l8sM6yU2V6h1F2mP/CdZoN2S', '0909111222', 'USER');

-- ===== PRODUCTS =====
INSERT INTO products (name, description, price, stock, brand, size, image, category_id) VALUES
-- Giày thể thao
('Nike Air Zoom Pegasus 40', 'Giày chạy bộ cao cấp với đệm Air Zoom siêu nhẹ, thiết kế ôm chân thoải mái', 2850000, 30, 'Nike', '39-44', '/images/default.png', 1),
('Adidas Ultraboost 23', 'Công nghệ Boost mang lại cảm giác êm ái, phù hợp chạy bộ và đi bộ', 3200000, 25, 'Adidas', '38-45', '/images/default.png', 1),
('Puma RS-X', 'Giày sneaker phong cách thể thao, đế dày thoải mái', 1850000, 40, 'Puma', '38-44', '/images/default.png', 1),
('New Balance 574', 'Classic retro running shoes, đế siêu nhẹ bền bỉ', 1950000, 35, 'New Balance', '39-44', '/images/default.png', 1),

-- Quần áo
('Áo Thể Thao Nike Dri-FIT', 'Chất liệu Dri-FIT thấm hút mồ hôi nhanh, thoáng mát', 650000, 80, 'Nike', 'S/M/L/XL', '/images/default.png', 2),
('Quần Short Adidas Tiro', 'Quần tập gym và chạy bộ, chất liệu co giãn 4 chiều', 480000, 100, 'Adidas', 'S/M/L/XL/XXL', '/images/default.png', 2),
('Áo Polo Lacoste Sport', 'Áo polo thể thao cao cấp, phong cách lịch sự', 1200000, 50, 'Lacoste', 'M/L/XL', '/images/default.png', 2),

-- Gym
('Bộ Tạ Tay 5kg', 'Tạ đúc nguyên khối, bề mặt nhám chống trượt', 350000, 60, 'GymPro', '5kg', '/images/default.png', 3),
('Thảm Yoga 6mm', 'Thảm tập yoga chống trượt, dày 6mm, kích thước 183x61cm', 285000, 70, 'SportMat', 'Standard', '/images/default.png', 3),
('Dây Nhảy Thể Thao', 'Dây nhảy tốc độ cao, tay cầm ergonomic chống mỏi', 120000, 150, 'SpeedRope', 'Điều chỉnh được', '/images/default.png', 3),
('Gang Tay Tập Gym', 'Gang tay tập gym bảo vệ lòng bàn tay, thoáng khí', 180000, 90, 'GymGlove', 'M/L/XL', '/images/default.png', 3),

-- Bóng đá
('Bóng Đá Nike Strike', 'Bóng đá tiêu chuẩn FIFA, phù hợp sân cỏ nhân tạo và tự nhiên', 450000, 45, 'Nike', 'Size 5', '/images/default.png', 4),
('Giày Bóng Đá Adidas Copa', 'Giày đinh FG cho sân cỏ tự nhiên, da thật cao cấp', 1650000, 30, 'Adidas', '39-44', '/images/default.png', 4),

-- Bơi lội
('Kính Bơi Speedo Fastskin', 'Kính bơi chuyên nghiệp chống UV, khung silicon mềm', 320000, 55, 'Speedo', 'Universal', '/images/default.png', 5),
('Mũ Bơi Latex Speedo', 'Mũ bơi silicon cao cấp không rối tóc', 85000, 100, 'Speedo', 'Universal', '/images/default.png', 5),

-- Tennis & Cầu lông
('Vợt Cầu Lông Yonex Astrox', 'Vợt cầu lông trung - cao cấp, khung carbon siêu nhẹ', 1850000, 20, 'Yonex', 'Standard', '/images/default.png', 6),
('Vợt Tennis Wilson Blade', 'Vợt tennis thi đấu chuyên nghiệp, khung graphite', 2500000, 15, 'Wilson', 'Standard', '/images/default.png', 6);
