-- Demo data for item, rental, and review flows. Loaded after data.sql.
-- Demo accounts test1 through test5 all use password: Test1234!

-- Requested item categories.
INSERT INTO category (name)
VALUES
    ('캠핑/아웃도어');

INSERT INTO category (name)
VALUES
    ('가전/전자기기');

INSERT INTO category (name)
VALUES
    ('생활/가구');

INSERT INTO category (name)
VALUES
    ('스포츠/레저');

INSERT INTO category (name)
VALUES
    ('도서/취미');

INSERT INTO category (name)
VALUES
    ('기타');


-- Demo members. Each member both lends and borrows items below.
INSERT INTO member (username, password_hash, name, email, joined_at, member_role)
VALUES ('test1', '$2a$10$CP/UAsL73DlaI/dAp1W96OYT4xgGVfPWPAdDW0OaSls/O0/cA5OR.', '김민준', 'test1-rental@example.com', CURRENT_TIMESTAMP, 'MEMBER');
INSERT INTO member (username, password_hash, name, email, joined_at, member_role)
VALUES ('test2', '$2a$10$CP/UAsL73DlaI/dAp1W96OYT4xgGVfPWPAdDW0OaSls/O0/cA5OR.', '이서연', 'test2-rental@example.com', CURRENT_TIMESTAMP, 'MEMBER');
INSERT INTO member (username, password_hash, name, email, joined_at, member_role)
VALUES ('test3', '$2a$10$CP/UAsL73DlaI/dAp1W96OYT4xgGVfPWPAdDW0OaSls/O0/cA5OR.', '박지호', 'test3-rental@example.com', CURRENT_TIMESTAMP, 'MEMBER');
INSERT INTO member (username, password_hash, name, email, joined_at, member_role)
VALUES ('test4', '$2a$10$CP/UAsL73DlaI/dAp1W96OYT4xgGVfPWPAdDW0OaSls/O0/cA5OR.', '최유진', 'test4-rental@example.com', CURRENT_TIMESTAMP, 'MEMBER');
INSERT INTO member (username, password_hash, name, email, joined_at, member_role)
VALUES ('test5', '$2a$10$CP/UAsL73DlaI/dAp1W96OYT4xgGVfPWPAdDW0OaSls/O0/cA5OR.', '정도윤', 'test5-rental@example.com', CURRENT_TIMESTAMP, 'MEMBER');

-- Two items per demo member, spread across all six categories.
INSERT INTO item (title, description, price, category_id, member_id)
VALUES
    ('김민준의 2인용 경량 텐트', '가볍고 설치가 쉬운 2인용 텐트입니다.', 12000, (SELECT category_id FROM category WHERE name='캠핑/아웃도어'), (SELECT id FROM member WHERE username='test1'));

INSERT INTO item (title, description, price, category_id, member_id)
VALUES
    ('김민준의 미러리스 카메라', '여행과 일상 촬영에 좋은 카메라입니다.', 18000, (SELECT category_id FROM category WHERE name='가전/전자기기'), (SELECT id FROM member WHERE username='test1'));

INSERT INTO item (title, description, price, category_id, member_id)
VALUES
    ('이서연의 블루투스 스피커', '캠핑과 실내에서 사용할 수 있는 스피커입니다.', 5000, (SELECT category_id FROM category WHERE name='가전/전자기기'), (SELECT id FROM member WHERE username='test2'));

INSERT INTO item (title, description, price, category_id, member_id)
VALUES
    ('이서연의 원목 접이식 테이블', '보관하기 편한 원목 접이식 테이블입니다.', 7000, (SELECT category_id FROM category WHERE name='생활/가구'), (SELECT id FROM member WHERE username='test2'));

INSERT INTO item (title, description, price, category_id, member_id)
VALUES
    ('박지호의 전동 드릴 세트', '가정용 비트가 포함된 전동 드릴입니다.', 6000, (SELECT category_id FROM category WHERE name='생활/가구'), (SELECT id FROM member WHERE username='test3'));

INSERT INTO item (title, description, price, category_id, member_id)
VALUES
    ('박지호의 자전거 헬멧', '성인용 조절식 자전거 헬멧입니다.', 3000, (SELECT category_id FROM category WHERE name='스포츠/레저'), (SELECT id FROM member WHERE username='test3'));

INSERT INTO item (title, description, price, category_id, member_id)
VALUES
    ('최유진의 캠핑 랜턴', '밝기 조절이 가능한 충전식 랜턴입니다.', 4000, (SELECT category_id FROM category WHERE name='캠핑/아웃도어'), (SELECT id FROM member WHERE username='test4'));

INSERT INTO item (title, description, price, category_id, member_id)
VALUES
    ('최유진의 홈베이킹 도구 세트', '케이크와 쿠키를 만들 때 쓰는 도구 세트입니다.', 5000, (SELECT category_id FROM category WHERE name='도서/취미'), (SELECT id FROM member WHERE username='test4'));

INSERT INTO item (title, description, price, category_id, member_id)
VALUES
    ('정도윤의 캠핑 의자', '가볍게 접어 휴대할 수 있는 캠핑 의자입니다.', 3500, (SELECT category_id FROM category WHERE name='캠핑/아웃도어'), (SELECT id FROM member WHERE username='test5'));

INSERT INTO item (title, description, price, category_id, member_id)
VALUES
    ('정도윤의 보드게임 모음', '가족과 함께 즐기기 좋은 보드게임 세트입니다.', 4500, (SELECT category_id FROM category WHERE name='기타'), (SELECT id FROM member WHERE username='test5'));


-- Requests for Kim Min-jun's camera: overlapping pending requests for approval-conflict tests.
INSERT INTO rental (item_id, member_id, requested_at, rental_start_date, rental_end_date, rental_status, request_content)
VALUES
    ((SELECT item_id FROM item WHERE title='김민준의 미러리스 카메라'), (SELECT id FROM member WHERE username='test2'), TIMESTAMP '2026-11-01 09:00:00', TIMESTAMP '2026-11-20 10:00:00', TIMESTAMP '2026-11-22 09:00:00', '대기', '가족 여행에서 사용하려고 신청합니다.');

INSERT INTO rental (item_id, member_id, requested_at, rental_start_date, rental_end_date, rental_status, request_content)
VALUES
    ((SELECT item_id FROM item WHERE title='김민준의 미러리스 카메라'), (SELECT id FROM member WHERE username='test3'), TIMESTAMP '2026-11-01 10:00:00', TIMESTAMP '2026-11-22 18:00:00', TIMESTAMP '2026-11-24 12:00:00', '대기', '앞 신청과 하루가 겹치는 기간으로 신청합니다.');

INSERT INTO rental (item_id, member_id, requested_at, rental_start_date, rental_end_date, rental_status, request_content)
VALUES
    ((SELECT item_id FROM item WHERE title='김민준의 미러리스 카메라'), (SELECT id FROM member WHERE username='test4'), TIMESTAMP '2026-11-01 11:00:00', TIMESTAMP '2026-11-21 08:00:00', TIMESTAMP '2026-11-23 20:00:00', '대기', '주말 촬영을 위해 대여 신청합니다.');

INSERT INTO rental (item_id, member_id, requested_at, rental_start_date, rental_end_date, rental_status, request_content)
VALUES
    ((SELECT item_id FROM item WHERE title='김민준의 미러리스 카메라'), (SELECT id FROM member WHERE username='test5'), TIMESTAMP '2026-11-01 12:00:00', TIMESTAMP '2026-11-25 00:00:00', TIMESTAMP '2026-11-27 23:00:00', '대기', '앞 신청 기간이 끝난 뒤 사용하고 싶습니다.');


-- Other lifecycle states across each member's borrower and lender views.
INSERT INTO rental (item_id, member_id, requested_at, rental_start_date, rental_end_date, rental_status, approved_at, request_content)
VALUES
    ((SELECT item_id FROM item WHERE title='이서연의 블루투스 스피커'), (SELECT id FROM member WHERE username='test3'), TIMESTAMP '2026-10-20 09:00:00', TIMESTAMP '2026-11-18 09:00:00', TIMESTAMP '2026-11-20 18:00:00', '승인', TIMESTAMP '2026-10-21 10:00:00', '소유자가 대여를 승인했습니다.');

INSERT INTO rental (item_id, member_id, requested_at, rental_start_date, rental_end_date, rental_status, approved_at, request_content)
VALUES
    ((SELECT item_id FROM item WHERE title='박지호의 전동 드릴 세트'), (SELECT id FROM member WHERE username='test4'), TIMESTAMP '2026-10-21 09:00:00', TIMESTAMP '2026-11-19 09:00:00', TIMESTAMP '2026-11-21 18:00:00', '대여시작', TIMESTAMP '2026-10-22 10:00:00', '물품 전달을 시작한 상태입니다.');

INSERT INTO rental (item_id, member_id, requested_at, rental_start_date, rental_end_date, rental_status, approved_at, request_content)
VALUES
    ((SELECT item_id FROM item WHERE title='이서연의 원목 접이식 테이블'), (SELECT id FROM member WHERE username='test5'), TIMESTAMP '2026-10-22 09:00:00', TIMESTAMP '2026-11-04 09:00:00', TIMESTAMP '2026-11-12 18:00:00', '대여중', TIMESTAMP '2026-10-23 10:00:00', '현재 대여 중인 상태입니다.');

INSERT INTO rental (item_id, member_id, requested_at, rental_start_date, rental_end_date, rental_status, approved_at, returned_at, request_content)
VALUES
    ((SELECT item_id FROM item WHERE title='박지호의 전동 드릴 세트'), (SELECT id FROM member WHERE username='test5'), TIMESTAMP '2026-10-01 09:00:00', TIMESTAMP '2026-10-05 09:00:00', TIMESTAMP '2026-10-07 18:00:00', '반납', TIMESTAMP '2026-10-02 10:00:00', TIMESTAMP '2026-10-07 17:30:00', '사용을 마치고 정상 반납했습니다.');

-- test5 후기 미작성 예시. 전동 드릴 세트의 후기 작성 완료 건과 함께 확인할 수 있습니다.
INSERT INTO rental (item_id, member_id, requested_at, rental_start_date, rental_end_date, rental_status, approved_at, returned_at, request_content)
VALUES
    ((SELECT item_id FROM item WHERE title='최유진의 캠핑 랜턴'), (SELECT id FROM member WHERE username='test5'), TIMESTAMP '2026-10-24 09:00:00', TIMESTAMP '2026-10-30 09:00:00', TIMESTAMP '2026-11-02 18:00:00', '반납', TIMESTAMP '2026-10-25 10:00:00', TIMESTAMP '2026-11-02 17:30:00', '캠핑에서 사용하고 정상 반납했습니다.');

INSERT INTO rental (item_id, member_id, requested_at, rental_start_date, rental_end_date, rental_status, request_content)
VALUES
    ((SELECT item_id FROM item WHERE title='최유진의 캠핑 랜턴'), (SELECT id FROM member WHERE username='test1'), TIMESTAMP '2026-10-03 09:00:00', TIMESTAMP '2026-10-10 09:00:00', TIMESTAMP '2026-10-12 18:00:00', '대여불가', '일정이 맞지 않아 대여가 어렵다는 안내를 받았습니다.');

INSERT INTO rental (item_id, member_id, requested_at, rental_start_date, rental_end_date, rental_status, request_content)
VALUES
    ((SELECT item_id FROM item WHERE title='정도윤의 캠핑 의자'), (SELECT id FROM member WHERE username='test1'), TIMESTAMP '2026-10-04 09:00:00', TIMESTAMP '2026-10-15 09:00:00', TIMESTAMP '2026-10-17 18:00:00', '취소', '일정 변경으로 신청을 취소했습니다.');


-- Additional pending applications so every test account has several borrowing records.
INSERT INTO rental (item_id, member_id, requested_at, rental_start_date, rental_end_date, rental_status, request_content)
VALUES
    ((SELECT item_id FROM item WHERE title='김민준의 2인용 경량 텐트'), (SELECT id FROM member WHERE username='test2'), TIMESTAMP '2026-11-02 09:00:00', TIMESTAMP '2026-12-01 09:00:00', TIMESTAMP '2026-12-03 18:00:00', '대기', '주말 캠핑에 사용하고 싶어 신청합니다.');

INSERT INTO rental (item_id, member_id, requested_at, rental_start_date, rental_end_date, rental_status, request_content)
VALUES
    ((SELECT item_id FROM item WHERE title='박지호의 자전거 헬멧'), (SELECT id FROM member WHERE username='test1'), TIMESTAMP '2026-11-02 10:00:00', TIMESTAMP '2026-12-05 09:00:00', TIMESTAMP '2026-12-06 18:00:00', '대기', '자전거 여행 때 사용할 헬멧을 신청합니다.');

INSERT INTO rental (item_id, member_id, requested_at, rental_start_date, rental_end_date, rental_status, request_content)
VALUES
    ((SELECT item_id FROM item WHERE title='최유진의 홈베이킹 도구 세트'), (SELECT id FROM member WHERE username='test2'), TIMESTAMP '2026-11-02 11:00:00', TIMESTAMP '2026-12-08 09:00:00', TIMESTAMP '2026-12-09 18:00:00', '대기', '베이킹 체험을 위해 도구를 신청합니다.');

INSERT INTO rental (item_id, member_id, requested_at, rental_start_date, rental_end_date, rental_status, request_content)
VALUES
    ((SELECT item_id FROM item WHERE title='정도윤의 보드게임 모음'), (SELECT id FROM member WHERE username='test3'), TIMESTAMP '2026-11-02 12:00:00', TIMESTAMP '2026-12-12 09:00:00', TIMESTAMP '2026-12-13 18:00:00', '대기', '친구들과 모임에서 즐기려고 신청합니다.');

INSERT INTO rental (item_id, member_id, requested_at, rental_start_date, rental_end_date, rental_status, request_content)
VALUES
    ((SELECT item_id FROM item WHERE title='이서연의 블루투스 스피커'), (SELECT id FROM member WHERE username='test4'), TIMESTAMP '2026-11-02 13:00:00', TIMESTAMP '2026-12-15 09:00:00', TIMESTAMP '2026-12-16 18:00:00', '대기', '행사에서 사용할 스피커를 신청합니다.');

INSERT INTO rental (item_id, member_id, requested_at, rental_start_date, rental_end_date, rental_status, request_content)
VALUES
    ((SELECT item_id FROM item WHERE title='김민준의 2인용 경량 텐트'), (SELECT id FROM member WHERE username='test5'), TIMESTAMP '2026-11-02 14:00:00', TIMESTAMP '2026-12-18 09:00:00', TIMESTAMP '2026-12-20 18:00:00', '대기', '겨울 여행에서 사용할 텐트를 신청합니다.');


-- A completed rental with review data for the review screens.
INSERT INTO review (member_id, item_id, rental_id, content, rating)
VALUES ((SELECT id FROM member WHERE username='test5'),
        (SELECT item_id FROM item WHERE title='박지호의 전동 드릴 세트'),
        (SELECT rental_id FROM rental WHERE item_id=(SELECT item_id FROM item WHERE title='박지호의 전동 드릴 세트')
                                        AND member_id=(SELECT id FROM member WHERE username='test5') AND rental_status='반납'),
        '설명에 적힌 상태와 같았고 사용 방법도 간단했습니다.', 5);
