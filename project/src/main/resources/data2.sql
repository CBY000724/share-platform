-- Rental feature test fixtures. Loaded after data.sql.
-- All rental demo accounts use the existing BCrypt hash for password: Test1234!

-- Additional categories
INSERT INTO category (name) VALUES ('카메라');
INSERT INTO category (name) VALUES ('음향기기');
INSERT INTO category (name) VALUES ('생활가전');

-- Rental demo accounts (login password: Test1234!)
INSERT INTO member (username, password_hash, name, email, joined_at, member_role)
VALUES ('rental_owner', '$2a$10$CP/UAsL73DlaI/dAp1W96OYT4xgGVfPWPAdDW0OaSls/O0/cA5OR.', '렌탈 소유자', 'rental-owner@example.com', CURRENT_TIMESTAMP, 'MEMBER');
INSERT INTO member (username, password_hash, name, email, joined_at, member_role)
VALUES ('rental_borrower1', '$2a$10$CP/UAsL73DlaI/dAp1W96OYT4xgGVfPWPAdDW0OaSls/O0/cA5OR.', '신청자 하나', 'rental-borrower1@example.com', CURRENT_TIMESTAMP, 'MEMBER');
INSERT INTO member (username, password_hash, name, email, joined_at, member_role)
VALUES ('rental_borrower2', '$2a$10$CP/UAsL73DlaI/dAp1W96OYT4xgGVfPWPAdDW0OaSls/O0/cA5OR.', '신청자 둘', 'rental-borrower2@example.com', CURRENT_TIMESTAMP, 'MEMBER');
INSERT INTO member (username, password_hash, name, email, joined_at, member_role)
VALUES ('rental_borrower3', '$2a$10$CP/UAsL73DlaI/dAp1W96OYT4xgGVfPWPAdDW0OaSls/O0/cA5OR.', '신청자 셋', 'rental-borrower3@example.com', CURRENT_TIMESTAMP, 'MEMBER');
INSERT INTO member (username, password_hash, name, email, joined_at, member_role)
VALUES ('rental_borrower4', '$2a$10$CP/UAsL73DlaI/dAp1W96OYT4xgGVfPWPAdDW0OaSls/O0/cA5OR.', '신청자 넷', 'rental-borrower4@example.com', CURRENT_TIMESTAMP, 'MEMBER');

-- Items belonging to rental_owner
INSERT INTO item (title, description, price, category_id, member_id)
VALUES ('테스트용 미러리스 카메라', '대여 기간 겹침 승인 테스트용 물품입니다.', 12000,
        (SELECT category_id FROM category WHERE name = '카메라'),
        (SELECT id FROM member WHERE username = 'rental_owner'));
INSERT INTO item (title, description, price, category_id, member_id)
VALUES ('테스트용 블루투스 스피커', '대여 중에도 이후 날짜 신청이 대기하는지 확인하는 물품입니다.', 5000,
        (SELECT category_id FROM category WHERE name = '음향기기'),
        (SELECT id FROM member WHERE username = 'rental_owner'));
INSERT INTO item (title, description, price, category_id, member_id)
VALUES ('테스트용 전동 드릴', '승인, 반납, 대여불가, 취소 상태 확인용 물품입니다.', 7000,
        (SELECT category_id FROM category WHERE name = '생활가전'),
        (SELECT id FROM member WHERE username = 'rental_owner'));

-- Camera: approve request 1 to test automatic conflict handling.
-- Request 1 overlaps request 2 and request 3 by calendar date.
-- Request 4 does not overlap and should remain waiting after request 1 is approved.
INSERT INTO rental (item_id, member_id, requested_at, rental_start_date, rental_end_date, rental_status, request_content)
VALUES ((SELECT item_id FROM item WHERE title = '테스트용 미러리스 카메라'),
        (SELECT id FROM member WHERE username = 'rental_borrower1'),
        TIMESTAMP '2026-11-01 09:00:00', TIMESTAMP '2026-11-10 10:00:00', TIMESTAMP '2026-11-12 09:00:00',
        '대기', '기준 신청: 승인해 보고 겹치는 신청의 상태를 확인하세요.');
INSERT INTO rental (item_id, member_id, requested_at, rental_start_date, rental_end_date, rental_status, request_content)
VALUES ((SELECT item_id FROM item WHERE title = '테스트용 미러리스 카메라'),
        (SELECT id FROM member WHERE username = 'rental_borrower2'),
        TIMESTAMP '2026-11-01 10:00:00', TIMESTAMP '2026-11-12 18:00:00', TIMESTAMP '2026-11-14 12:00:00',
        '대기', '기준 신청의 마지막 날짜와 겹치는 신청입니다.');
INSERT INTO rental (item_id, member_id, requested_at, rental_start_date, rental_end_date, rental_status, request_content)
VALUES ((SELECT item_id FROM item WHERE title = '테스트용 미러리스 카메라'),
        (SELECT id FROM member WHERE username = 'rental_borrower3'),
        TIMESTAMP '2026-11-01 11:00:00', TIMESTAMP '2026-11-12 08:00:00', TIMESTAMP '2026-11-13 20:00:00',
        '대기', '기준 신청과 하루가 겹치는 신청입니다.');
INSERT INTO rental (item_id, member_id, requested_at, rental_start_date, rental_end_date, rental_status, request_content)
VALUES ((SELECT item_id FROM item WHERE title = '테스트용 미러리스 카메라'),
        (SELECT id FROM member WHERE username = 'rental_borrower4'),
        TIMESTAMP '2026-11-01 12:00:00', TIMESTAMP '2026-11-13 00:00:00', TIMESTAMP '2026-11-15 23:00:00',
        '대기', '기준 신청과 겹치지 않는 신청입니다. 승인 후에도 대기 상태여야 합니다.');

-- Speaker: current rental plus a later non-overlapping pending request.
INSERT INTO rental (item_id, member_id, requested_at, rental_start_date, rental_end_date, rental_status, approved_at, request_content)
VALUES ((SELECT item_id FROM item WHERE title = '테스트용 블루투스 스피커'),
        (SELECT id FROM member WHERE username = 'rental_borrower1'),
        TIMESTAMP '2026-11-01 13:00:00', TIMESTAMP '2026-11-04 09:00:00', TIMESTAMP '2026-11-08 18:00:00',
        '대여중', TIMESTAMP '2026-11-02 10:00:00', '현재 대여 중인 상태 확인용 데이터입니다.');
INSERT INTO rental (item_id, member_id, requested_at, rental_start_date, rental_end_date, rental_status, request_content)
VALUES ((SELECT item_id FROM item WHERE title = '테스트용 블루투스 스피커'),
        (SELECT id FROM member WHERE username = 'rental_borrower2'),
        TIMESTAMP '2026-11-02 14:00:00', TIMESTAMP '2026-11-09 09:00:00', TIMESTAMP '2026-11-10 18:00:00',
        '대기', '대여 중인 기간과 겹치지 않는 다음 신청입니다.');

-- Drill: examples for approved, returned, unavailable, and cancelled history.
INSERT INTO rental (item_id, member_id, requested_at, rental_start_date, rental_end_date, rental_status, approved_at, request_content)
VALUES ((SELECT item_id FROM item WHERE title = '테스트용 전동 드릴'),
        (SELECT id FROM member WHERE username = 'rental_borrower1'),
        TIMESTAMP '2026-10-20 09:00:00', TIMESTAMP '2026-11-20 09:00:00', TIMESTAMP '2026-11-21 18:00:00',
        '승인', TIMESTAMP '2026-10-21 10:00:00', '승인 후 대여 시작 처리 전 상태입니다.');
INSERT INTO rental (item_id, member_id, requested_at, rental_start_date, rental_end_date, rental_status, approved_at, returned_at, request_content)
VALUES ((SELECT item_id FROM item WHERE title = '테스트용 전동 드릴'),
        (SELECT id FROM member WHERE username = 'rental_borrower2'),
        TIMESTAMP '2026-10-10 09:00:00', TIMESTAMP '2026-10-15 09:00:00', TIMESTAMP '2026-10-16 18:00:00',
        '반납', TIMESTAMP '2026-10-11 10:00:00', TIMESTAMP '2026-10-16 17:30:00', '반납 완료 내역 확인용 데이터입니다.');
INSERT INTO rental (item_id, member_id, requested_at, rental_start_date, rental_end_date, rental_status, request_content)
VALUES ((SELECT item_id FROM item WHERE title = '테스트용 전동 드릴'),
        (SELECT id FROM member WHERE username = 'rental_borrower3'),
        TIMESTAMP '2026-10-05 09:00:00', TIMESTAMP '2026-10-08 09:00:00', TIMESTAMP '2026-10-09 18:00:00',
        '대여불가', '겹치는 신청 또는 거절 상태 화면 확인용 데이터입니다.');
INSERT INTO rental (item_id, member_id, requested_at, rental_start_date, rental_end_date, rental_status, request_content)
VALUES ((SELECT item_id FROM item WHERE title = '테스트용 전동 드릴'),
        (SELECT id FROM member WHERE username = 'rental_borrower4'),
        TIMESTAMP '2026-10-01 09:00:00', TIMESTAMP '2026-10-03 09:00:00', TIMESTAMP '2026-10-04 18:00:00',
        '취소', '신청 취소 상태 화면 확인용 데이터입니다.');

-- Review attached to a returned rental.
INSERT INTO review (member_id, item_id, rental_id, content, rating)
VALUES ((SELECT id FROM member WHERE username = 'rental_borrower2'),
        (SELECT item_id FROM item WHERE title = '테스트용 전동 드릴'),
        (SELECT rental_id FROM rental
          WHERE item_id = (SELECT item_id FROM item WHERE title = '테스트용 전동 드릴')
            AND member_id = (SELECT id FROM member WHERE username = 'rental_borrower2')
            AND rental_status = '반납'),
        '더미 리뷰입니다. 리뷰 화면과 별점 표시를 확인할 수 있습니다.', 5);
