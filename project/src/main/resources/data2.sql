-- Rental demo data; this file is loaded after data.sql.
-- Demo accounts test1 through test5 all use password: Test1234!

-- Categories
INSERT INTO category (name) VALUES ('카메라');
INSERT INTO category (name) VALUES ('음향기기');
INSERT INTO category (name) VALUES ('생활가전');

-- Demo members
INSERT INTO member (username, password_hash, name, email, joined_at, member_role)
VALUES ('test1', '$2a$10$CP/UAsL73DlaI/dAp1W96OYT4xgGVfPWPAdDW0OaSls/O0/cA5OR.', '테스트 회원 1', 'test1-rental@example.com', CURRENT_TIMESTAMP, 'MEMBER');
INSERT INTO member (username, password_hash, name, email, joined_at, member_role)
VALUES ('test2', '$2a$10$CP/UAsL73DlaI/dAp1W96OYT4xgGVfPWPAdDW0OaSls/O0/cA5OR.', '테스트 회원 2', 'test2-rental@example.com', CURRENT_TIMESTAMP, 'MEMBER');
INSERT INTO member (username, password_hash, name, email, joined_at, member_role)
VALUES ('test3', '$2a$10$CP/UAsL73DlaI/dAp1W96OYT4xgGVfPWPAdDW0OaSls/O0/cA5OR.', '테스트 회원 3', 'test3-rental@example.com', CURRENT_TIMESTAMP, 'MEMBER');
INSERT INTO member (username, password_hash, name, email, joined_at, member_role)
VALUES ('test4', '$2a$10$CP/UAsL73DlaI/dAp1W96OYT4xgGVfPWPAdDW0OaSls/O0/cA5OR.', '테스트 회원 4', 'test4-rental@example.com', CURRENT_TIMESTAMP, 'MEMBER');
INSERT INTO member (username, password_hash, name, email, joined_at, member_role)
VALUES ('test5', '$2a$10$CP/UAsL73DlaI/dAp1W96OYT4xgGVfPWPAdDW0OaSls/O0/cA5OR.', '테스트 회원 5', 'test5-rental@example.com', CURRENT_TIMESTAMP, 'MEMBER');

-- Every test member owns at least one item.
INSERT INTO item (title, description, price, category_id, member_id)
VALUES ('테스트1의 미러리스 카메라', '기간 겹침 승인 테스트용 물품입니다.', 12000,
        (SELECT category_id FROM category WHERE name = '카메라'),
        (SELECT id FROM member WHERE username = 'test1'));
INSERT INTO item (title, description, price, category_id, member_id)
VALUES ('테스트2의 블루투스 스피커', '대여 중과 이후 신청 테스트용 물품입니다.', 5000,
        (SELECT category_id FROM category WHERE name = '음향기기'),
        (SELECT id FROM member WHERE username = 'test2'));
INSERT INTO item (title, description, price, category_id, member_id)
VALUES ('테스트3의 전동 드릴', '승인, 반납, 대여불가, 취소 상태 확인용 물품입니다.', 7000,
        (SELECT category_id FROM category WHERE name = '생활가전'),
        (SELECT id FROM member WHERE username = 'test3'));
INSERT INTO item (title, description, price, category_id, member_id)
VALUES ('테스트4의 캠핑 랜턴', '테스트4 회원이 등록한 물품입니다.', 3000,
        (SELECT category_id FROM category WHERE name = '캠핑용품'),
        (SELECT id FROM member WHERE username = 'test4'));
INSERT INTO item (title, description, price, category_id, member_id)
VALUES ('테스트5의 캠핑 의자', '테스트5 회원이 등록한 물품입니다.', 4000,
        (SELECT category_id FROM category WHERE name = '캠핑용품'),
        (SELECT id FROM member WHERE username = 'test5'));

-- Camera requests: log in as test1 and approve one pending request.
-- Requests by test2, test3, and test4 overlap on a calendar date.
-- test5's request starts after the approved request ends and should stay pending.
INSERT INTO rental (item_id, member_id, requested_at, rental_start_date, rental_end_date, rental_status, request_content)
VALUES ((SELECT item_id FROM item WHERE title = '테스트1의 미러리스 카메라'),
        (SELECT id FROM member WHERE username = 'test2'),
        TIMESTAMP '2026-11-01 09:00:00', TIMESTAMP '2026-11-10 10:00:00', TIMESTAMP '2026-11-12 09:00:00',
        '대기', '기준 신청: 이 신청을 승인해 기간 중복 처리를 확인하세요.');
INSERT INTO rental (item_id, member_id, requested_at, rental_start_date, rental_end_date, rental_status, request_content)
VALUES ((SELECT item_id FROM item WHERE title = '테스트1의 미러리스 카메라'),
        (SELECT id FROM member WHERE username = 'test3'),
        TIMESTAMP '2026-11-01 10:00:00', TIMESTAMP '2026-11-12 18:00:00', TIMESTAMP '2026-11-14 12:00:00',
        '대기', '기준 신청의 마지막 날짜와 겹치는 신청입니다.');
INSERT INTO rental (item_id, member_id, requested_at, rental_start_date, rental_end_date, rental_status, request_content)
VALUES ((SELECT item_id FROM item WHERE title = '테스트1의 미러리스 카메라'),
        (SELECT id FROM member WHERE username = 'test4'),
        TIMESTAMP '2026-11-01 11:00:00', TIMESTAMP '2026-11-12 08:00:00', TIMESTAMP '2026-11-13 20:00:00',
        '대기', '기준 신청과 하루 이상 겹치는 신청입니다.');
INSERT INTO rental (item_id, member_id, requested_at, rental_start_date, rental_end_date, rental_status, request_content)
VALUES ((SELECT item_id FROM item WHERE title = '테스트1의 미러리스 카메라'),
        (SELECT id FROM member WHERE username = 'test5'),
        TIMESTAMP '2026-11-01 12:00:00', TIMESTAMP '2026-11-13 00:00:00', TIMESTAMP '2026-11-15 23:00:00',
        '대기', '기준 신청과 겹치지 않아 승인 후에도 대기해야 하는 신청입니다.');

-- test2's speaker is currently rented; test4 requests a later non-overlapping period.
INSERT INTO rental (item_id, member_id, requested_at, rental_start_date, rental_end_date, rental_status, approved_at, request_content)
VALUES ((SELECT item_id FROM item WHERE title = '테스트2의 블루투스 스피커'),
        (SELECT id FROM member WHERE username = 'test3'),
        TIMESTAMP '2026-11-01 13:00:00', TIMESTAMP '2026-11-04 09:00:00', TIMESTAMP '2026-11-08 18:00:00',
        '대여중', TIMESTAMP '2026-11-02 10:00:00', '현재 대여 중 상태 확인용 데이터입니다.');
INSERT INTO rental (item_id, member_id, requested_at, rental_start_date, rental_end_date, rental_status, request_content)
VALUES ((SELECT item_id FROM item WHERE title = '테스트2의 블루투스 스피커'),
        (SELECT id FROM member WHERE username = 'test4'),
        TIMESTAMP '2026-11-02 14:00:00', TIMESTAMP '2026-11-09 09:00:00', TIMESTAMP '2026-11-10 18:00:00',
        '대기', '현재 대여 기간 이후의 신청이므로 대기 상태를 유지합니다.');

-- test3's drill: remaining lifecycle statuses.
INSERT INTO rental (item_id, member_id, requested_at, rental_start_date, rental_end_date, rental_status, approved_at, request_content)
VALUES ((SELECT item_id FROM item WHERE title = '테스트3의 전동 드릴'),
        (SELECT id FROM member WHERE username = 'test4'),
        TIMESTAMP '2026-10-20 09:00:00', TIMESTAMP '2026-11-20 09:00:00', TIMESTAMP '2026-11-21 18:00:00',
        '승인', TIMESTAMP '2026-10-21 10:00:00', '승인 후 대여 시작 처리 전 상태입니다.');
INSERT INTO rental (item_id, member_id, requested_at, rental_start_date, rental_end_date, rental_status, approved_at, returned_at, request_content)
VALUES ((SELECT item_id FROM item WHERE title = '테스트3의 전동 드릴'),
        (SELECT id FROM member WHERE username = 'test5'),
        TIMESTAMP '2026-10-10 09:00:00', TIMESTAMP '2026-10-15 09:00:00', TIMESTAMP '2026-10-16 18:00:00',
        '반납', TIMESTAMP '2026-10-11 10:00:00', TIMESTAMP '2026-10-16 17:30:00', '반납 완료 내역 확인용 데이터입니다.');
INSERT INTO rental (item_id, member_id, requested_at, rental_start_date, rental_end_date, rental_status, request_content)
VALUES ((SELECT item_id FROM item WHERE title = '테스트3의 전동 드릴'),
        (SELECT id FROM member WHERE username = 'test1'),
        TIMESTAMP '2026-10-05 09:00:00', TIMESTAMP '2026-10-08 09:00:00', TIMESTAMP '2026-10-09 18:00:00',
        '대여불가', '기간 중복 또는 거절 처리 결과 화면 확인용 데이터입니다.');
INSERT INTO rental (item_id, member_id, requested_at, rental_start_date, rental_end_date, rental_status, request_content)
VALUES ((SELECT item_id FROM item WHERE title = '테스트3의 전동 드릴'),
        (SELECT id FROM member WHERE username = 'test2'),
        TIMESTAMP '2026-10-01 09:00:00', TIMESTAMP '2026-10-03 09:00:00', TIMESTAMP '2026-10-04 18:00:00',
        '취소', '신청 취소 상태 화면 확인용 데이터입니다.');

-- test1 applies to test5's item too, so every demo account both lends and borrows.
INSERT INTO rental (item_id, member_id, requested_at, rental_start_date, rental_end_date, rental_status, request_content)
VALUES ((SELECT item_id FROM item WHERE title = '테스트5의 캠핑 의자'),
        (SELECT id FROM member WHERE username = 'test1'),
        TIMESTAMP '2026-11-03 09:00:00', TIMESTAMP '2026-11-25 09:00:00', TIMESTAMP '2026-11-26 18:00:00',
        '대기', '테스트1 회원이 테스트5 회원의 물품에 보낸 신청입니다.');

-- Review for test5's returned rental of test3's drill.
INSERT INTO review (member_id, item_id, rental_id, content, rating)
VALUES ((SELECT id FROM member WHERE username = 'test5'),
        (SELECT item_id FROM item WHERE title = '테스트3의 전동 드릴'),
        (SELECT rental_id FROM rental
          WHERE item_id = (SELECT item_id FROM item WHERE title = '테스트3의 전동 드릴')
            AND member_id = (SELECT id FROM member WHERE username = 'test5')
            AND rental_status = '반납'),
        '더미 리뷰입니다. 리뷰 화면과 별점 표시를 확인할 수 있습니다.', 5);
