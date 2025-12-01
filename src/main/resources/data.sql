INSERT INTO member (id, username, password, name, email)
VALUES (1, 'testuser', '1234', '홍길동', 'test@test.com');

INSERT INTO orders (id, member_id, order_date, status, total_price)
VALUES (1, 1, NOW(), 'PENDING', 30000);

INSERT INTO order_item (id, order_id, product_id, quantity, price)
VALUES (1, 1, 10, 1, 30000);

INSERT INTO product (id, name, price, thumbnail)
VALUES (10, '화이트 책상 Big', 30000, '/img/desk.png');