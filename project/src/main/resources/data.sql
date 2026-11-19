-- 1. 관리자 예시 계정 등록 (ID 1번 생성)
-- 로컬 예시 로그인: admin_demo / AdminDemo2026!
INSERT INTO member (username, password_hash, name, email, joined_at, member_role)
VALUES ('admin_demo', '$2a$10$7yWq.yMM4RQbhUUCQeanMuzbWty19qqHmkcFyOZBdyq94IoRaedMS', '예시관리자', 'admin-demo@example.com', CURRENT_TIMESTAMP, 'ADMIN');

-- 물품, 대여, 후기 기능 확인을 위한 데모 데이터입니다.
-- 데모 계정 test1부터 test5까지의 비밀번호는 모두 Test1234!입니다.

-- 2. 물품 카테고리
INSERT INTO category (name)
VALUES ('캠핑/아웃도어');

INSERT INTO category (name)
VALUES ('가전/전자기기');

INSERT INTO category (name)
VALUES ('생활/가구');

INSERT INTO category (name)
VALUES ('스포츠/레저');

INSERT INTO category (name)
VALUES ('도서/취미');

INSERT INTO category (name)
VALUES ('기타');


-- 3. 데모 회원 등록
-- 예시 아이디: test1 비밀번호: Test1234!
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

-- 4. 회원별 물품 등록 (회원마다 두 개씩, 여섯 가지 카테고리 사용)
INSERT INTO item (title, description, price, category_id, member_id)
VALUES ('2인용 텐트 주말 대여', '가볍고 설치가 쉬운 2인용 텐트입니다.', 12000,
       (SELECT category_id FROM category WHERE name='캠핑/아웃도어'), (SELECT id FROM member WHERE username='test1'));

INSERT INTO item (title, description, price, category_id, member_id)
VALUES ('미러리스 카메라 대여', '여행과 일상 촬영에 좋은 카메라입니다.', 18000,
       (SELECT category_id FROM category WHERE name='가전/전자기기'), (SELECT id FROM member WHERE username='test1'));

INSERT INTO item (title, description, price, category_id, member_id)
VALUES ('블루투스 스피커 빌려드려요', '캠핑과 실내에서 사용할 수 있는 스피커입니다.', 5000,
       (SELECT category_id FROM category WHERE name='가전/전자기기'), (SELECT id FROM member WHERE username='test2'));

INSERT INTO item (title, description, price, category_id, member_id)
VALUES ('원목 접이식 테이블 대여', '보관하기 편한 원목 접이식 테이블입니다.', 7000,
       (SELECT category_id FROM category WHERE name='생활/가구'), (SELECT id FROM member WHERE username='test2'));

INSERT INTO item (title, description, price, category_id, member_id)
VALUES ('전동 드릴 세트 빌려드려요', '가정용 비트가 포함된 전동 드릴입니다.', 6000,
       (SELECT category_id FROM category WHERE name='생활/가구'), (SELECT id FROM member WHERE username='test3'));

INSERT INTO item (title, description, price, category_id, member_id)
VALUES ('자전거 헬멧 대여', '성인용 조절식 자전거 헬멧입니다.', 3000,
       (SELECT category_id FROM category WHERE name='스포츠/레저'), (SELECT id FROM member WHERE username='test3'));

INSERT INTO item (title, description, price, category_id, member_id)
VALUES ('캠핑 랜턴 하루 대여', '밝기 조절이 가능한 충전식 랜턴입니다.', 4000,
       (SELECT category_id FROM category WHERE name='캠핑/아웃도어'), (SELECT id FROM member WHERE username='test4'));

INSERT INTO item (title, description, price, category_id, member_id)
VALUES ('홈베이킹 도구 세트 대여', '케이크와 쿠키를 만들 때 쓰는 도구 세트입니다.', 5000,
       (SELECT category_id FROM category WHERE name='도서/취미'), (SELECT id FROM member WHERE username='test4'));

INSERT INTO item (title, description, price, category_id, member_id)
VALUES ('캠핑 의자 빌려드려요', '가볍게 접어 휴대할 수 있는 캠핑 의자입니다.', 3500,
       (SELECT category_id FROM category WHERE name='캠핑/아웃도어'), (SELECT id FROM member WHERE username='test5'));

INSERT INTO item (title, description, price, category_id, member_id)
VALUES ('보드게임 주말 대여', '가족과 함께 즐기기 좋은 보드게임 세트입니다.', 4500,
       (SELECT category_id FROM category WHERE name='기타'), (SELECT id FROM member WHERE username='test5'));


-- 5. 김민준의 카메라 대여 신청 (기간 중복 및 승인 충돌 확인)
INSERT INTO rental (item_id, member_id, requested_at, rental_start_date, rental_end_date, rental_status, request_content)
VALUES
    ((SELECT item_id FROM item WHERE title='미러리스 카메라 대여'), (SELECT id FROM member WHERE username='test2'), TIMESTAMP '2026-11-01 09:00:00', TIMESTAMP '2026-11-20 10:00:00', TIMESTAMP '2026-11-22 09:00:00', '대기', '가족 여행에서 사용하려고 신청합니다.');

INSERT INTO rental (item_id, member_id, requested_at, rental_start_date, rental_end_date, rental_status, request_content)
VALUES
    ((SELECT item_id FROM item WHERE title='미러리스 카메라 대여'), (SELECT id FROM member WHERE username='test3'), TIMESTAMP '2026-11-01 10:00:00', TIMESTAMP '2026-11-22 18:00:00', TIMESTAMP '2026-11-24 12:00:00', '대기', '앞 신청과 하루가 겹치는 기간으로 신청합니다.');

INSERT INTO rental (item_id, member_id, requested_at, rental_start_date, rental_end_date, rental_status, request_content)
VALUES
    ((SELECT item_id FROM item WHERE title='미러리스 카메라 대여'), (SELECT id FROM member WHERE username='test4'), TIMESTAMP '2026-11-01 11:00:00', TIMESTAMP '2026-11-21 08:00:00', TIMESTAMP '2026-11-23 20:00:00', '대기', '주말 촬영을 위해 대여 신청합니다.');

INSERT INTO rental (item_id, member_id, requested_at, rental_start_date, rental_end_date, rental_status, request_content)
VALUES
    ((SELECT item_id FROM item WHERE title='미러리스 카메라 대여'), (SELECT id FROM member WHERE username='test5'), TIMESTAMP '2026-11-01 12:00:00', TIMESTAMP '2026-11-25 00:00:00', TIMESTAMP '2026-11-27 23:00:00', '대기', '앞 신청 기간이 끝난 뒤 사용하고 싶습니다.');


-- 6. 대여 상태별 예시 데이터
INSERT INTO rental (item_id, member_id, requested_at, rental_start_date, rental_end_date, rental_status, approved_at, request_content)
VALUES
    ((SELECT item_id FROM item WHERE title='블루투스 스피커 빌려드려요'), (SELECT id FROM member WHERE username='test3'), TIMESTAMP '2026-10-20 09:00:00', TIMESTAMP '2026-11-18 09:00:00', TIMESTAMP '2026-11-20 18:00:00', '승인', TIMESTAMP '2026-10-21 10:00:00', '소유자가 대여를 승인했습니다.');

INSERT INTO rental (item_id, member_id, requested_at, rental_start_date, rental_end_date, rental_status, approved_at, request_content)
VALUES
    ((SELECT item_id FROM item WHERE title='전동 드릴 세트 빌려드려요'), (SELECT id FROM member WHERE username='test4'), TIMESTAMP '2026-10-21 09:00:00', TIMESTAMP '2026-11-19 09:00:00', TIMESTAMP '2026-11-21 18:00:00', '대여중', TIMESTAMP '2026-10-22 10:00:00', '현재 대여 중인 상태입니다.');

INSERT INTO rental (item_id, member_id, requested_at, rental_start_date, rental_end_date, rental_status, approved_at, request_content)
VALUES
    ((SELECT item_id FROM item WHERE title='원목 접이식 테이블 대여'), (SELECT id FROM member WHERE username='test5'), TIMESTAMP '2026-10-22 09:00:00', TIMESTAMP '2026-11-04 09:00:00', TIMESTAMP '2026-11-12 18:00:00', '대여중', TIMESTAMP '2026-10-23 10:00:00', '현재 대여 중인 상태입니다.');

INSERT INTO rental (item_id, member_id, requested_at, rental_start_date, rental_end_date, rental_status, approved_at, returned_at, request_content)
VALUES
    ((SELECT item_id FROM item WHERE title='전동 드릴 세트 빌려드려요'), (SELECT id FROM member WHERE username='test5'), TIMESTAMP '2026-10-01 09:00:00', TIMESTAMP '2026-10-05 09:00:00', TIMESTAMP '2026-10-07 18:00:00', '반납', TIMESTAMP '2026-10-02 10:00:00', TIMESTAMP '2026-10-07 17:30:00', '사용을 마치고 정상 반납했습니다.');

-- 7. test5 후기 미작성 예시. 전동 드릴 세트의 후기 작성 완료 건과 함께 확인할 수 있습니다.
INSERT INTO rental (item_id, member_id, requested_at, rental_start_date, rental_end_date, rental_status, approved_at, returned_at, request_content)
VALUES
    ((SELECT item_id FROM item WHERE title='캠핑 랜턴 하루 대여'), (SELECT id FROM member WHERE username='test5'), TIMESTAMP '2026-10-24 09:00:00', TIMESTAMP '2026-10-30 09:00:00', TIMESTAMP '2026-11-02 18:00:00', '반납', TIMESTAMP '2026-10-25 10:00:00', TIMESTAMP '2026-11-02 17:30:00', '캠핑에서 사용하고 정상 반납했습니다.');

INSERT INTO rental (item_id, member_id, requested_at, rental_start_date, rental_end_date, rental_status, approved_at, returned_at, request_content)
VALUES
    ((SELECT item_id FROM item WHERE title='미러리스 카메라 대여'), (SELECT id FROM member WHERE username='test2'), TIMESTAMP '2026-09-20 09:00:00', TIMESTAMP '2026-09-25 09:00:00', TIMESTAMP '2026-09-27 18:00:00', '반납', TIMESTAMP '2026-09-20 12:00:00', TIMESTAMP '2026-09-27 17:30:00', '여행 촬영을 위해 대여했고 정상 반납했습니다.');

INSERT INTO rental (item_id, member_id, requested_at, rental_start_date, rental_end_date, rental_status, approved_at, returned_at, request_content)
VALUES
    ((SELECT item_id FROM item WHERE title='원목 접이식 테이블 대여'), (SELECT id FROM member WHERE username='test3'), TIMESTAMP '2026-09-22 10:00:00', TIMESTAMP '2026-09-28 09:00:00', TIMESTAMP '2026-09-29 18:00:00', '반납', TIMESTAMP '2026-09-22 14:00:00', TIMESTAMP '2026-09-29 17:30:00', '행사에서 사용한 뒤 깨끗하게 반납했습니다.');

INSERT INTO rental (item_id, member_id, requested_at, rental_start_date, rental_end_date, rental_status, approved_at, returned_at, request_content)
VALUES
    ((SELECT item_id FROM item WHERE title='보드게임 주말 대여'), (SELECT id FROM member WHERE username='test4'), TIMESTAMP '2026-09-24 11:00:00', TIMESTAMP '2026-10-01 09:00:00', TIMESTAMP '2026-10-03 18:00:00', '반납', TIMESTAMP '2026-09-24 15:00:00', TIMESTAMP '2026-10-03 17:30:00', '친구들과 즐겁게 이용하고 구성품을 확인해 반납했습니다.');

INSERT INTO rental (item_id, member_id, requested_at, rental_start_date, rental_end_date, rental_status, request_content)
VALUES
    ((SELECT item_id FROM item WHERE title='캠핑 랜턴 하루 대여'), (SELECT id FROM member WHERE username='test1'), TIMESTAMP '2026-10-03 09:00:00', TIMESTAMP '2026-10-10 09:00:00', TIMESTAMP '2026-10-12 18:00:00', '대여불가', '일정이 맞지 않아 대여가 어렵다는 안내를 받았습니다.');

INSERT INTO rental (item_id, member_id, requested_at, rental_start_date, rental_end_date, rental_status, request_content)
VALUES
    ((SELECT item_id FROM item WHERE title='캠핑 의자 빌려드려요'), (SELECT id FROM member WHERE username='test1'), TIMESTAMP '2026-10-04 09:00:00', TIMESTAMP '2026-10-15 09:00:00', TIMESTAMP '2026-10-17 18:00:00', '취소', '일정 변경으로 신청을 취소했습니다.');


-- 8. 테스트 계정별 추가 대기 신청
INSERT INTO rental (item_id, member_id, requested_at, rental_start_date, rental_end_date, rental_status, request_content)
VALUES
    ((SELECT item_id FROM item WHERE title='2인용 텐트 주말 대여'), (SELECT id FROM member WHERE username='test2'), TIMESTAMP '2026-11-02 09:00:00', TIMESTAMP '2026-12-01 09:00:00', TIMESTAMP '2026-12-03 18:00:00', '대기', '주말 캠핑에 사용하고 싶어 신청합니다.');

INSERT INTO rental (item_id, member_id, requested_at, rental_start_date, rental_end_date, rental_status, request_content)
VALUES
    ((SELECT item_id FROM item WHERE title='자전거 헬멧 대여'), (SELECT id FROM member WHERE username='test1'), TIMESTAMP '2026-11-02 10:00:00', TIMESTAMP '2026-12-05 09:00:00', TIMESTAMP '2026-12-06 18:00:00', '대기', '자전거 여행 때 사용할 헬멧을 신청합니다.');

INSERT INTO rental (item_id, member_id, requested_at, rental_start_date, rental_end_date, rental_status, request_content)
VALUES
    ((SELECT item_id FROM item WHERE title='홈베이킹 도구 세트 대여'), (SELECT id FROM member WHERE username='test2'), TIMESTAMP '2026-11-02 11:00:00', TIMESTAMP '2026-12-08 09:00:00', TIMESTAMP '2026-12-09 18:00:00', '대기', '베이킹 체험을 위해 도구를 신청합니다.');

INSERT INTO rental (item_id, member_id, requested_at, rental_start_date, rental_end_date, rental_status, request_content)
VALUES
    ((SELECT item_id FROM item WHERE title='보드게임 주말 대여'), (SELECT id FROM member WHERE username='test3'), TIMESTAMP '2026-11-02 12:00:00', TIMESTAMP '2026-12-12 09:00:00', TIMESTAMP '2026-12-13 18:00:00', '대기', '친구들과 모임에서 즐기려고 신청합니다.');

INSERT INTO rental (item_id, member_id, requested_at, rental_start_date, rental_end_date, rental_status, request_content)
VALUES
    ((SELECT item_id FROM item WHERE title='블루투스 스피커 빌려드려요'), (SELECT id FROM member WHERE username='test4'), TIMESTAMP '2026-11-02 13:00:00', TIMESTAMP '2026-12-15 09:00:00', TIMESTAMP '2026-12-16 18:00:00', '대기', '행사에서 사용할 스피커를 신청합니다.');

INSERT INTO rental (item_id, member_id, requested_at, rental_start_date, rental_end_date, rental_status, request_content)
VALUES
    ((SELECT item_id FROM item WHERE title='2인용 텐트 주말 대여'), (SELECT id FROM member WHERE username='test5'), TIMESTAMP '2026-11-02 14:00:00', TIMESTAMP '2026-12-18 09:00:00', TIMESTAMP '2026-12-20 18:00:00', '대기', '겨울 여행에서 사용할 텐트를 신청합니다.');


-- 9. 완료된 대여와 후기 예시
INSERT INTO review (member_id, item_id, rental_id, content, rating)
VALUES ((SELECT id FROM member WHERE username='test5'),
        (SELECT item_id FROM item WHERE title='전동 드릴 세트 빌려드려요'),
        (SELECT rental_id FROM rental WHERE item_id=(SELECT item_id FROM item WHERE title='전동 드릴 세트 빌려드려요')
                                        AND member_id=(SELECT id FROM member WHERE username='test5') AND rental_status='반납'),
        '설명에 적힌 상태와 같았고 사용 방법도 간단했습니다.', 5);

INSERT INTO review (member_id, item_id, rental_id, content, rating)
VALUES ((SELECT id FROM member WHERE username='test5'),
        (SELECT item_id FROM item WHERE title='캠핑 랜턴 하루 대여'),
        (SELECT rental_id FROM rental WHERE item_id=(SELECT item_id FROM item WHERE title='캠핑 랜턴 하루 대여')
                                        AND member_id=(SELECT id FROM member WHERE username='test5') AND rental_status='반납'),
        '충전 상태가 좋고 밝기 조절도 편해서 캠핑에서 잘 사용했습니다.', 5);

INSERT INTO review (member_id, item_id, rental_id, content, rating)
VALUES ((SELECT id FROM member WHERE username='test2'),
        (SELECT item_id FROM item WHERE title='미러리스 카메라 대여'),
        (SELECT rental_id FROM rental WHERE item_id=(SELECT item_id FROM item WHERE title='미러리스 카메라 대여')
                                        AND member_id=(SELECT id FROM member WHERE username='test2') AND rental_status='반납'),
        '여행 내내 잘 사용했습니다. 사진도 선명하게 나오고 조작법도 친절하게 알려주셨어요.', 5);

INSERT INTO review (member_id, item_id, rental_id, content, rating)
VALUES ((SELECT id FROM member WHERE username='test3'),
        (SELECT item_id FROM item WHERE title='원목 접이식 테이블 대여'),
        (SELECT rental_id FROM rental WHERE item_id=(SELECT item_id FROM item WHERE title='원목 접이식 테이블 대여')
                                        AND member_id=(SELECT id FROM member WHERE username='test3') AND rental_status='반납'),
        '접고 펴기 쉬워서 행사 준비에 유용했어요. 상태도 깔끔했습니다.', 5);

INSERT INTO review (member_id, item_id, rental_id, content, rating)
VALUES ((SELECT id FROM member WHERE username='test4'),
        (SELECT item_id FROM item WHERE title='보드게임 주말 대여'),
        (SELECT rental_id FROM rental WHERE item_id=(SELECT item_id FROM item WHERE title='보드게임 주말 대여')
                                        AND member_id=(SELECT id FROM member WHERE username='test4') AND rental_status='반납'),
        '구성품이 모두 잘 정리되어 있었고 친구들과 재미있게 즐겼습니다.', 4);

-- 10. 물품 찜하기 예시
INSERT INTO favorites (member_id, item_id)
VALUES ((SELECT id FROM member WHERE username='test1'), (SELECT item_id FROM item WHERE title='미러리스 카메라 대여'));

INSERT INTO favorites (member_id, item_id)
VALUES ((SELECT id FROM member WHERE username='test2'), (SELECT item_id FROM item WHERE title='2인용 텐트 주말 대여'));

INSERT INTO favorites (member_id, item_id)
VALUES ((SELECT id FROM member WHERE username='test2'), (SELECT item_id FROM item WHERE title='블루투스 스피커 빌려드려요'));

INSERT INTO favorites (member_id, item_id)
VALUES ((SELECT id FROM member WHERE username='test3'), (SELECT item_id FROM item WHERE title='캠핑 랜턴 하루 대여'));

INSERT INTO favorites (member_id, item_id)
VALUES ((SELECT id FROM member WHERE username='test3'), (SELECT item_id FROM item WHERE title='보드게임 주말 대여'));

INSERT INTO favorites (member_id, item_id)
VALUES ((SELECT id FROM member WHERE username='test4'), (SELECT item_id FROM item WHERE title='전동 드릴 세트 빌려드려요'));

INSERT INTO favorites (member_id, item_id)
VALUES ((SELECT id FROM member WHERE username='test5'), (SELECT item_id FROM item WHERE title='홈베이킹 도구 세트 대여'));
