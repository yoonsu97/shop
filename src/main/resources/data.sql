INSERT INTO category (name, parent_id, sort_order, is_visible)
VALUES
    ('가구', NULL, 1, true),
    ('침실가구', NULL, 2, true),
    ('거실가구', NULL, 3, true),
    ('주방가구', NULL, 4, true),
    ('수납가구', NULL, 5, true);
INSERT INTO category (name, parent_id, sort_order, is_visible) VALUES
                                                                   ('의자', 1, 1, true),
                                                                   ('책상', 1, 2, true),
                                                                   ('침대', 2, 1, true),
                                                                   ('화장대', 2, 2, true),
                                                                   ('소파', 3, 1, true),
                                                                   ('테이블', 3, 2, true),
                                                                   ('식탁', 4, 1, true),
                                                                   ('주방의자', 4, 2, true),
                                                                   ('서랍장', 5, 1, true),
                                                                   ('선반', 5, 2, true);
INSERT INTO category (name, parent_id, sort_order, is_visible) VALUES
                                                                   ('사무용 의자', 6, 1, true),
                                                                   ('바체어', 6, 2, true),
                                                                   ('식탁의자', 6, 3, true);





INSERT INTO product (name, description, price, total_quantity, is_visible, category_id)
VALUES
    ('편안한 사무용 의자', '테스트 설명', 129000, 100, true, 6),
    ('가죽 컴퓨터 의자', '테스트 설명', 159000, 100, true, 6),
    ('북유럽 디자인 의자', '테스트 설명', 89000, 100, true, 6),
    ('원목 컴퓨터 책상 120cm', '테스트 설명', 189000, 100, true, 7),
    ('L자형 게이밍 책상', '테스트 설명', 259000, 100, true, 7),
    ('높이 조절 전동 책상', '테스트 설명', 399000, 100, true, 7),
    ('퀸사이즈 침대프레임', '테스트 설명', 499000, 100, true, 8),
    ('SS 침대프레임', '테스트 설명', 359000, 100, true, 8),
    ('수납형 침대', '테스트 설명', 429000, 100, true, 8),
    ('LED 조명 화장대', '테스트 설명', 289000, 100, true, 9),
    ('원목 3단 서랍 화장대', '테스트 설명', 239000, 100, true, 9),
    ('3인용 패브릭 소파', '테스트 설명', 399000, 100, true, 10),
    ('가죽 리클라이너 소파', '테스트 설명', 890000, 100, true, 10),
    ('원목 커피 테이블', '테스트 설명', 129000, 100, true, 11),
    ('라운드 유리 테이블', '테스트 설명', 159000, 100, true, 11),
    ('4인용 식탁 세트', '테스트 설명', 459000, 100, true, 12),
    ('6인용 원목 식탁', '테스트 설명', 699000, 100, true, 12),
    ('주방 바체어', '테스트 설명', 79000, 100, true, 13),
    ('패브릭 주방의자', '테스트 설명', 89000, 100, true, 13),
    ('6단 서랍장', '테스트 설명', 229000, 100, true, 14),
    ('3단 와이드 서랍장', '테스트 설명', 189000, 100, true, 14),
    ('벽걸이 선반 세트', '테스트 설명', 99000, 100, true, 15),
    ('2단 원목 선반', '테스트 설명', 69000, 100, true, 15),
    ('메시 사무용 의자', '테스트 설명', 119000, 100, true, 16),
    ('헤드레스트 사무용 의자', '테스트 설명', 149000, 100, true, 16),
    ('스틸 바체어', '테스트 설명', 79000, 100, true, 17),
    ('라탄 바체어', '테스트 설명', 119000, 100, true, 17),
    ('원목 식탁 의자', '테스트 설명', 69000, 100, true, 18),
    ('쿠션 식탁 의자', '테스트 설명', 79000, 100, true, 18);





INSERT INTO product_image (url, sort_order, product_id) VALUES
-- 1: 편안한 사무용 의자
('https://example.com/images/p1_1.jpg', 1, 1),
('https://example.com/images/p1_2.jpg', 2, 1),

-- 2: 가죽 컴퓨터 의자
('https://example.com/images/p2_1.jpg', 1, 2),
('https://example.com/images/p2_2.jpg', 2, 2),

-- 3: 북유럽 디자인 의자
('https://example.com/images/p3_1.jpg', 1, 3),

-- 4: 원목 컴퓨터 책상 120cm
('https://example.com/images/p4_1.jpg', 1, 4),

-- 5: L자형 게이밍 책상
('https://example.com/images/p5_1.jpg', 1, 5),
('https://example.com/images/p5_2.jpg', 2, 5),

-- 6: 높이 조절 전동 책상
('https://example.com/images/p6_1.jpg', 1, 6),
('https://example.com/images/p6_2.jpg', 2, 6),

-- 7: 퀸사이즈 침대프레임
('https://example.com/images/p7_1.jpg', 1, 7),

-- 8: SS 침대프레임
('https://example.com/images/p8_1.jpg', 1, 8),
('https://example.com/images/p8_2.jpg', 2, 8),

-- 9: 수납형 침대
('https://example.com/images/p9_1.jpg', 1, 9),

-- 10: LED 조명 화장대
('https://example.com/images/p10_1.jpg', 1, 10),

-- 11: 원목 3단 서랍 화장대
('https://example.com/images/p11_1.jpg', 1, 11),

-- 12: 3인용 패브릭 소파
('https://example.com/images/p12_1.jpg', 1, 12),
('https://example.com/images/p12_2.jpg', 2, 12),

-- 13: 가죽 리클라이너 소파
('https://example.com/images/p13_1.jpg', 1, 13),

-- 14: 원목 커피 테이블
('https://example.com/images/p14_1.jpg', 1, 14),

-- 15: 라운드 유리 테이블
('https://example.com/images/p15_1.jpg', 1, 15),

-- 16: 4인용 식탁 세트
('https://example.com/images/p16_1.jpg', 1, 16),
('https://example.com/images/p16_2.jpg', 2, 16),

-- 17: 6인용 원목 식탁
('https://example.com/images/p17_1.jpg', 1, 17),

-- 18: 주방 바체어
('https://example.com/images/p18_1.jpg', 1, 18),

-- 19: 패브릭 주방의자
('https://example.com/images/p19_1.jpg', 1, 19),

-- 20: 6단 서랍장
('https://example.com/images/p20_1.jpg', 1, 20),

-- 21: 3단 와이드 서랍장
('https://example.com/images/p21_1.jpg', 1, 21),

-- 22: 벽걸이 선반 세트
('https://example.com/images/p22_1.jpg', 1, 22),

-- 23: 2단 원목 선반
('https://example.com/images/p23_1.jpg', 1, 23),

-- 24: 메시 사무용 의자
('https://example.com/images/p24_1.jpg', 1, 24),
('https://example.com/images/p24_2.jpg', 2, 24),

-- 25: 헤드레스트 사무용 의자
('https://example.com/images/p25_1.jpg', 1, 25),

-- 26: 스틸 바체어
('https://example.com/images/p26_1.jpg', 1, 26),

-- 27: 라탄 바체어
('https://example.com/images/p27_1.jpg', 1, 27),

-- 28: 원목 식탁 의자
('https://example.com/images/p28_1.jpg', 1, 28),

-- 29: 쿠션 식탁 의자
('https://example.com/images/p29_1.jpg', 1, 29),
('https://example.com/images/p29_2.jpg', 2, 29);






INSERT INTO inventory (option_name, opt_quantity, product_id) VALUES
-- 1: 편안한 사무용 의자
('기본형', 50, 1),
('프리미엄형', 30, 1),

-- 2: 가죽 컴퓨터 의자
('블랙', 40, 2),
('브라운', 25, 2),

-- 3: 북유럽 디자인 의자
('화이트', 30, 3),
('내추럴우드', 40, 3),

-- 4: 원목 컴퓨터 책상 120cm
('120cm', 20, 4),
('140cm', 15, 4),

-- 5: L자형 게이밍 책상
('좌측형', 10, 5),
('우측형', 8, 5),

-- 6: 높이 조절 전동 책상
('화이트', 12, 6),
('블랙', 12, 6),
('원목', 6, 6),

-- 7: 퀸사이즈 침대프레임
('화이트', 10, 7),
('월넛', 14, 7),

-- 8: SS 침대프레임
('라이트그레이', 18, 8),
('화이트', 10, 8),

-- 9: 수납형 침대
('3단 수납', 15, 9),
('4단 수납', 12, 9),

-- 10: LED 조명 화장대
('화이트', 25, 10),
('핑크', 12, 10),

-- 11: 원목 3단 서랍 화장대
('내추럴', 20, 11),

-- 12: 3인용 패브릭 소파
('라이트그레이', 13, 12),
('네이비', 9, 12),

-- 13: 가죽 리클라이너 소파
('브라운', 12, 13),
('블랙', 10, 13),

-- 14: 원목 커피 테이블
('내추럴', 30, 14),
('월넛', 20, 14),

-- 15: 라운드 유리 테이블
('유리/크롬', 18, 15),

-- 16: 4인용 식탁 세트
('내추럴', 8, 16),
('월넛', 5, 16),

-- 17: 6인용 원목 식탁
('원목', 6, 17),

-- 18: 주방 바체어
('블랙', 14, 18),
('화이트', 10, 18),

-- 19: 패브릭 주방의자
('라이트그레이', 16, 19),
('블루', 12, 19),

-- 20: 6단 서랍장
('내추럴', 14, 20),
('화이트', 10, 20),

-- 21: 3단 와이드 서랍장
('화이트', 12, 21),
('그레이', 10, 21),

-- 22: 벽걸이 선반 세트
('2단', 20, 22),
('3단', 15, 22),

-- 23: 2단 원목 선반
('내추럴', 18, 23),

-- 24: 메시 사무용 의자
('블랙', 32, 24),
('그레이', 25, 24),

-- 25: 헤드레스트 사무용 의자
('기본형', 22, 25),
('헤드레스트 포함', 18, 25),

-- 26: 스틸 바체어
('블랙', 12, 26),
('화이트', 14, 26),

-- 27: 라탄 바체어
('라탄', 16, 27),

-- 28: 원목 식탁 의자
('내추럴', 28, 28),

-- 29: 쿠션 식탁 의자
('그레이', 20, 29),
('베이지', 18, 29);

