-- 1. 카테고리 등록 (ID 1번 생성)
INSERT INTO category (name) VALUES ('캠핑용품');

-- 2. 회원 등록 (ID 1번 생성)
INSERT INTO member (username, password_hash, name, email, joined_at)
VALUES ('testuser1', '1234', '홍길동', 'test1@example.com', CURRENT_TIMESTAMP);

-- 3. 물품 등록 (category_id=1, member_id=1 참조)
INSERT INTO item (title, description, price, category_id, member_id)
VALUES ('캠핑용 텐트', '상태 좋은 4인용 텐트입니다.', 15000, 1, 1);

-- 4. 대여 내역 등록 (item_id=1, member_id=1 참조)
INSERT INTO rental (item_id, member_id, requested_at, rental_start_date, rental_end_date, rental_status, request_content)
VALUES (1, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, '대기', '잘 빌려 쓰겠습니다!');

-- 5. [추가] 초기 리뷰 데이터 등록 (member_id=1, item_id=1, rental_id=1 참조)
INSERT INTO review (member_id, item_id, rental_id, content, rating)
VALUES (1, 1, 1, '정말 상태가 좋고 깨끗해서 캠핑이 아주 즐거웠습니다. 강력 추천합니다!', 5);