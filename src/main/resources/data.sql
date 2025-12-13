-- =========================
-- 대분류 (global_order 임시값 = 0)
-- =========================
INSERT INTO category (name, parent_id, sort_order, global_order, visible) VALUES
('의자', NULL, 1, 0, true),
('책상', NULL, 2, 0, true),
('침대', NULL, 3, 0, true),
('화장대', NULL, 4, 0, true),
('소파', NULL, 5, 0, true),
('테이블', NULL, 6, 0, true);

-- =========================
-- 소분류
-- =========================
INSERT INTO category (name, parent_id, sort_order, global_order, visible) VALUES
('사무용 의자', 1, 1, 0, true),
('식탁 의자', 1, 2, 0, true),
('게이밍 의자', 1, 3, 0, true),

('컴퓨터 책상', 2, 1, 0, true),
('게이밍 책상', 2, 2, 0, true),

('퀸 침대', 3, 1, 0, true),
('수납형 침대', 3, 2, 0, true),

('LED 화장대', 4, 1, 0, true),
('원목 화장대', 4, 2, 0, true),

('패브릭 소파', 5, 1, 0, true),
('가죽 소파', 5, 2, 0, true),

('원목 테이블', 6, 1, 0, true),
('유리 테이블', 6, 2, 0, true);




-- =========================
-- PRODUCT
-- =========================

INSERT INTO product
(image_url, name, description, price, total_quantity, is_visible, category_id, created_at)
VALUES
('/img/p1.jpg','사무용 의자 A','기본 사무용 의자',89000,0,true,7,'2025-12-01'),
('/img/p2.jpg','사무용 의자 B','편안한 쿠션',129000,0,true,7,'2025-12-01'),
('/img/p3.jpg','식탁 의자 A','원목 식탁 의자',69000,0,true,8,'2025-12-01'),
('/img/p4.jpg','게이밍 의자 A','레이싱 디자인',199000,0,true,9,'2025-12-01'),

('/img/p5.jpg','컴퓨터 책상 120','컴팩트 책상',159000,0,true,10,'2025-12-01'),
('/img/p6.jpg','컴퓨터 책상 160','넓은 상판',219000,0,true,10,'2025-12-01'),
('/img/p7.jpg','게이밍 책상','RGB 조명',299000,0,true,11,'2025-12-01'),

('/img/p8.jpg','퀸 침대 프레임','원목 프레임',499000,0,true,12,'2025-12-01'),
('/img/p9.jpg','수납형 침대','서랍 포함',459000,0,true,13,'2025-12-01'),

('/img/p10.jpg','LED 화장대 A','LED 거울',289000,0,true,14,'2025-12-01'),
('/img/p11.jpg','원목 화장대','내추럴 원목',239000,0,true,15,'2025-12-01'),

('/img/p12.jpg','패브릭 소파 3인','부드러운 촉감',399000,0,true,16,'2025-12-01'),
('/img/p13.jpg','가죽 소파 3인','천연가죽',799000,0,true,17,'2025-12-01'),

('/img/p14.jpg','원목 테이블 A','내추럴',189000,0,true,18,'2025-12-01'),
('/img/p15.jpg','원목 테이블 B','대형 사이즈',259000,0,true,18,'2025-12-01'),
('/img/p16.jpg','유리 테이블','모던 디자인',219000,0,true,19,'2025-12-01'),

('/img/p17.jpg','사무용 의자 C','헤드레스트',149000,0,true,7,'2025-12-01'),
('/img/p18.jpg','게이밍 의자 B','고급 쿠션',259000,0,true,9,'2025-12-01'),

('/img/p19.jpg','컴퓨터 책상 180','대형 책상',279000,0,true,10,'2025-12-01'),
('/img/p20.jpg','게이밍 책상 PRO','프리미엄',399000,0,true,11,'2025-12-01');




-- =========================
-- INVENTORY
-- =========================

INSERT INTO inventory (product_id, option_name, opt_quantity) VALUES
(1,'블랙',20),(1,'화이트',15),
(2,'블랙',10),
(3,'우드',25),
(4,'블랙',8),

(5,'120cm',30),
(6,'160cm',20),
(7,'RGB',12),

(8,'퀸',15),
(9,'화이트',10),

(10,'LED',12),
(11,'원목',8),

(12,'그레이',6),
(13,'블랙',4),

(14,'내추럴',14),
(15,'대형',10),
(16,'투명',9);




-- =========================
-- PRODUCT IMAGE
-- =========================

INSERT INTO product_image (product_id, url, sort_order)
VALUES
    (1, 'https://example.com/p1-1.jpg', 1),
    (2, 'https://example.com/p2-1.jpg', 1),
    (3, 'https://example.com/p3-1.jpg', 1),
    (4, 'https://example.com/p4-1.jpg', 1),
    (5, 'https://example.com/p5-1.jpg', 1),
    (6, 'https://example.com/p6-1.jpg', 1),
    (7, 'https://example.com/p7-1.jpg', 1),
    (8, 'https://example.com/p8-1.jpg', 1),
    (9, 'https://example.com/p9-1.jpg', 1),
    (10, 'https://example.com/p10-1.jpg', 1),
    (11, 'https://example.com/p11-1.jpg', 1);
