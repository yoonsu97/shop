/* ================================
   CATEGORY (2 Depth)
================================== */
INSERT INTO category (name, parent_id, sort_order, visible)
VALUES
    ('의자', NULL, 1, true),
    ('책상', NULL, 2, true),
    ('침대', NULL, 3, true),
    ('화장대', NULL, 4, true),
    ('소파', NULL, 5, true),
    ('테이블', NULL, 6, true),
    ('식탁', NULL, 7, true),
    ('주방의자', NULL, 8, true),

-- 자식 카테고리 (2 Depth)
    ('사무용 의자', 1, 1, true),
    ('식탁 의자', 1, 2, true),
    ('컴퓨터 책상', 2, 1, true),
    ('게이밍 책상', 2, 2, true),
    ('퀸/SS 침대', 3, 1, true),
    ('수납형 침대', 3, 2, true),
    ('LED 화장대', 4, 1, true),
    ('원목 화장대', 4, 2, true),
    ('패브릭 소파', 5, 1, true),
    ('리클라이너 소파', 5, 2, true),
    ('원목 테이블', 6, 1, true),
    ('유리 테이블', 6, 2, true),
    ('4인 식탁', 7, 1, true),
    ('6인 식탁', 7, 2, true),
    ('바체어', 8, 1, true),
    ('패브릭 주방의자', 8, 2, true);




INSERT INTO product (image_url, name, description, price, total_quantity, is_visible, category_id, created_at)
VALUES
    ('/uploads/3.jpg','편안한 사무용 의자', '인체공학 디자인의 사무용 의자', 101, 0, true, 9, '2025-11-20'),
    ('/uploads/3.jpg','가죽 컴퓨터 의자', '고급 PU 가죽 컴퓨터 의자', 159000, 0, true, 9, '2025-11-21'),
    ('/uploads/3.jpg','원목 식탁 의자', '원목으로 제작된 견고한 식탁 의자', 69000, 0, true, 10, '2025-11-22'),

    ('/uploads/3.jpg','원목 컴퓨터 책상 120cm', '심플한 120cm 컴퓨터 책상', 189000, 0, true, 11, '2025-11-23'),
    ('/uploads/3.jpg','L자형 게이밍 책상', '게이머를 위한 L자형 책상', 259000, 0, true, 12, '2025-11-24'),

    ('/uploads/3.jpg','퀸사이즈 침대 프레임', '튼튼한 원목 퀸 침대 프레임', 499000, 0, true, 13, '2025-11-25'),
    ('/uploads/3.jpg','수납형 침대', '대용량 수납이 가능한 침대', 429000, 0, true, 14, '2025-11-26'),

    ('/uploads/3.jpg','LED 조명 화장대', 'LED 조명 포함 화장대', 289000, 0, true, 15, '2025-11-27'),
    ('/uploads/3.jpg','원목 3단 화장대', '고급 원목 3단 화장대', 239000, 0, true, 16, '2025-11-28'),

    ('/uploads/3.jpg','3인용 패브릭 소파', '부드러운 소재의 패브릭 소파', 399000, 0, true, 17, '2025-11-29'),
    ('/uploads/3.jpg','가죽 리클라이너 소파', '전동 리클라이너 가죽 소파', 890000, 0, true, 18, '2025-11-30'),

    ('/uploads/3.jpg','원목 커피 테이블', '내구성 좋은 원목 커피 테이블', 129000, 0, true, 19, '2025-12-01'),
    ('/uploads/3.jpg','라운드 유리 테이블', '모던한 디자인의 유리 테이블', 159000, 0, true, 20, '2025-12-01'),

    ('/uploads/3.jpg','4인용 식탁 세트', '4인 가족에게 적합한 식탁 세트', 459000, 0, true, 21, '2025-12-02'),
    ('/uploads/3.jpg','6인용 원목 식탁', '단단한 원목 식탁, 6인용', 699000, 0, true, 22, '2025-12-02'),

    ('/uploads/3.jpg','스틸 바체어', '모던한 스틸 바체어', 79000, 0, true, 23, '2025-12-02'),
    ('/uploads/3.jpg','패브릭 주방 의자', '편안한 패브릭 주방의자', 89000, 0, true, 24, '2025-12-02');



INSERT INTO inventory (product_id, option_name, opt_quantity)
VALUES
-- 사무용 의자
(1, '블랙', 20),
(1, '화이트', 15),

(2, '블랙 가죽', 10),
(2, '브라운 가죽', 8),

-- 식탁 의자
(3, '내추럴 우드', 25),

-- 컴퓨터 책상
(4, '120cm', 30),
(4, '140cm', 20),

-- 게이밍 책상
(5, '블랙', 18),
(5, '레드 포인트', 12),

-- 침대
(6, '퀸', 15),
(6, 'SS', 10),

(7, '화이트', 20),
(7, '월넛', 10),

-- 화장대
(8, '화이트 LED', 12),
(9, '원목', 8),

-- 소파
(10, '그레이 패브릭', 5),
(11, '블랙 가죽', 3),

-- 테이블
(12, '원목 내추럴', 16),
(13, '유리 투명', 14),

-- 식탁
(14, '4인용', 12),
(15, '6인용', 10),

-- 주방의자
(16, '스틸 블랙', 20),
(17, '패브릭 그레이', 18);





INSERT INTO product_image (product_id, url, sort_order)
VALUES
    (1, 'https://example.com/img/p1-1.jpg', 1),
    (1, 'https://example.com/img/p1-2.jpg', 2),

    (2, 'https://example.com/img/p2-1.jpg', 1),

    (3, 'https://example.com/img/p3-1.jpg', 1),

    (4, 'https://example.com/img/p4-1.jpg', 1),
    (4, 'https://example.com/img/p4-2.jpg', 2),

    (5, 'https://example.com/img/p5-1.jpg', 1),

    (6, 'https://example.com/img/p6-1.jpg', 1),

    (7, 'https://example.com/img/p7-1.jpg', 1),

    (8, 'https://example.com/img/p8-1.jpg', 1),

    (9, 'https://example.com/img/p9-1.jpg', 1),

    (10, 'https://example.com/img/p10-1.jpg', 1),

    (11, 'https://example.com/img/p11-1.jpg', 1),

    (12, 'https://example.com/img/p12-1.jpg', 1),

    (13, 'https://example.com/img/p13-1.jpg', 1),

    (14, 'https://example.com/img/p14-1.jpg', 1),

    (15, 'https://example.com/img/p15-1.jpg', 1),

    (16, 'https://example.com/img/p16-1.jpg', 1),

    (17, 'https://example.com/img/p17-1.jpg', 1);