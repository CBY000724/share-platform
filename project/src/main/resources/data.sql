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

-- 4. 기존 예시 물품 10개 (아래 대여·후기·찜 데이터에서 참조합니다.)
INSERT INTO item (title, description, price, category_id, member_id, image_url)
VALUES ('2인용 텐트 주말 대여', '가볍고 설치가 쉬운 2인용 텐트입니다.', 12000,
       (SELECT category_id FROM category WHERE name='캠핑/아웃도어'), (SELECT id FROM member WHERE username='test1'), '/images/items/two-person-tent.png');

INSERT INTO item (title, description, price, category_id, member_id, image_url)
VALUES ('미러리스 카메라 대여', '여행과 일상 촬영에 좋은 카메라입니다.', 18000,
       (SELECT category_id FROM category WHERE name='가전/전자기기'), (SELECT id FROM member WHERE username='test1'), '/images/items/mirrorless-camera.png');

INSERT INTO item (title, description, price, category_id, member_id, image_url)
VALUES ('블루투스 스피커 빌려드려요', '캠핑과 실내에서 사용할 수 있는 스피커입니다.', 5000,
       (SELECT category_id FROM category WHERE name='가전/전자기기'), (SELECT id FROM member WHERE username='test2'), '/images/items/bluetooth-speaker.png');

INSERT INTO item (title, description, price, category_id, member_id, image_url)
VALUES ('원목 접이식 테이블 대여', '보관하기 편한 원목 접이식 테이블입니다.', 7000,
       (SELECT category_id FROM category WHERE name='생활/가구'), (SELECT id FROM member WHERE username='test2'), '/images/items/wood-folding-table.png');

INSERT INTO item (title, description, price, category_id, member_id, image_url)
VALUES ('전동 드릴 세트 빌려드려요', '가정용 비트가 포함된 전동 드릴입니다.', 6000,
       (SELECT category_id FROM category WHERE name='생활/가구'), (SELECT id FROM member WHERE username='test3'), '/images/items/cordless-drill.png');

INSERT INTO item (title, description, price, category_id, member_id, image_url)
VALUES ('자전거 헬멧 대여', '성인용 조절식 자전거 헬멧입니다.', 3000,
       (SELECT category_id FROM category WHERE name='스포츠/레저'), (SELECT id FROM member WHERE username='test3'), '/images/items/bicycle-helmet.png');

INSERT INTO item (title, description, price, category_id, member_id, image_url)
VALUES ('캠핑 랜턴 하루 대여', '밝기 조절이 가능한 충전식 랜턴입니다.', 4000,
       (SELECT category_id FROM category WHERE name='캠핑/아웃도어'), (SELECT id FROM member WHERE username='test4'), '/images/items/camping-lantern.png');

INSERT INTO item (title, description, price, category_id, member_id, image_url)
VALUES ('홈베이킹 도구 세트 대여', '케이크와 쿠키를 만들 때 쓰는 도구 세트입니다.', 5000,
       (SELECT category_id FROM category WHERE name='도서/취미'), (SELECT id FROM member WHERE username='test4'), '/images/items/baking-tools.png');

INSERT INTO item (title, description, price, category_id, member_id, image_url)
VALUES ('캠핑 의자 빌려드려요', '가볍게 접어 휴대할 수 있는 캠핑 의자입니다.', 3500,
       (SELECT category_id FROM category WHERE name='캠핑/아웃도어'), (SELECT id FROM member WHERE username='test5'), '/images/items/camping-chair.png');

INSERT INTO item (title, description, price, category_id, member_id, image_url)
VALUES ('보드게임 주말 대여', '가족과 함께 즐기기 좋은 보드게임 세트입니다.', 4500,
       (SELECT category_id FROM category WHERE name='기타'), (SELECT id FROM member WHERE username='test5'), '/images/items/board-game.png');


-- 4-1. 추가 예시 물품 40개 (총 50개, 데모 회원별 10개씩)
-- 캠핑/아웃도어
INSERT INTO item (title, description, price, category_id, member_id, image_url)
VALUES ('4인용 가족 텐트 대여', '가족 캠핑에 사용하기 좋은 4인용 텐트입니다. 팩과 폴대, 보관 가방이 포함됩니다.', 18000,
       (SELECT category_id FROM category WHERE name='캠핑/아웃도어'), (SELECT id FROM member WHERE username='test1'), '/images/items/family-tent.png');

INSERT INTO item (title, description, price, category_id, member_id, image_url)
VALUES ('캠핑 타프 세트 대여', '햇빛을 가릴 수 있는 타프입니다. 폴대와 스트링을 함께 빌려드립니다.', 9000,
       (SELECT category_id FROM category WHERE name='캠핑/아웃도어'), (SELECT id FROM member WHERE username='test2'), '/images/items/camping-tarp.png');

INSERT INTO item (title, description, price, category_id, member_id, image_url)
VALUES ('침낭과 매트 세트 대여', '봄과 가을 캠핑에 적합한 침낭과 1인용 매트 세트입니다.', 6000,
       (SELECT category_id FROM category WHERE name='캠핑/아웃도어'), (SELECT id FROM member WHERE username='test3'), '/images/items/sleeping-bag-mat.png');

INSERT INTO item (title, description, price, category_id, member_id, image_url)
VALUES ('캠핑 버너 빌려드려요', '휴대하기 편한 캠핑용 버너입니다. 연료는 별도로 준비해 주세요.', 5000,
       (SELECT category_id FROM category WHERE name='캠핑/아웃도어'), (SELECT id FROM member WHERE username='test4'), '/images/items/camping-stove.png');

INSERT INTO item (title, description, price, category_id, member_id, image_url)
VALUES ('아이스박스 35L 대여', '음료와 식재료를 보관할 수 있는 35리터 아이스박스입니다.', 5000,
       (SELECT category_id FROM category WHERE name='캠핑/아웃도어'), (SELECT id FROM member WHERE username='test5'), '/images/items/cooler-box.png');

INSERT INTO item (title, description, price, category_id, member_id, image_url)
VALUES ('접이식 캠핑 웨건 대여', '캠핑 장비를 옮길 때 쓰는 접이식 웨건입니다. 사용 후 바퀴를 닦아 주세요.', 7000,
       (SELECT category_id FROM category WHERE name='캠핑/아웃도어'), (SELECT id FROM member WHERE username='test1'), '/images/items/camping-wagon.png');

INSERT INTO item (title, description, price, category_id, member_id, image_url)
VALUES ('등산 배낭 40L 대여', '당일 산행과 가벼운 여행에 적합한 배낭입니다. 레인 커버가 포함됩니다.', 4000,
       (SELECT category_id FROM category WHERE name='캠핑/아웃도어'), (SELECT id FROM member WHERE username='test2'), '/images/items/hiking-backpack.png');

-- 가전/전자기기
INSERT INTO item (title, description, price, category_id, member_id, image_url)
VALUES ('휴대용 빔프로젝터 대여', '집에서 영화를 볼 수 있는 소형 프로젝터입니다. HDMI 케이블이 포함됩니다.', 15000,
       (SELECT category_id FROM category WHERE name='가전/전자기기'), (SELECT id FROM member WHERE username='test3'), '/images/items/mini-projector.png');

INSERT INTO item (title, description, price, category_id, member_id, image_url)
VALUES ('액션 카메라 여행 대여', '여행과 야외 활동 촬영에 적합한 액션 카메라입니다. 마운트가 포함됩니다.', 12000,
       (SELECT category_id FROM category WHERE name='가전/전자기기'), (SELECT id FROM member WHERE username='test4'), '/images/items/action-camera.png');

INSERT INTO item (title, description, price, category_id, member_id, image_url)
VALUES ('카메라 삼각대 빌려드려요', '높이 조절이 가능한 카메라 삼각대입니다. 휴대폰 거치대도 함께 제공합니다.', 4000,
       (SELECT category_id FROM category WHERE name='가전/전자기기'), (SELECT id FROM member WHERE username='test5'), '/images/items/camera-tripod.png');

INSERT INTO item (title, description, price, category_id, member_id, image_url)
VALUES ('태블릿 하루 대여', '영상 시청과 문서 확인에 사용할 수 있는 태블릿입니다. 충전기가 포함됩니다.', 10000,
       (SELECT category_id FROM category WHERE name='가전/전자기기'), (SELECT id FROM member WHERE username='test1'), '/images/items/tablet.png');

INSERT INTO item (title, description, price, category_id, member_id, image_url)
VALUES ('휴대용 보조배터리 대여', '외출과 여행에 사용할 수 있는 대용량 보조배터리입니다.', 2500,
       (SELECT category_id FROM category WHERE name='가전/전자기기'), (SELECT id FROM member WHERE username='test2'), '/images/items/power-bank.png');

INSERT INTO item (title, description, price, category_id, member_id, image_url)
VALUES ('무선 마이크 세트 대여', '소규모 발표와 행사에 사용할 수 있는 무선 마이크 2개 세트입니다.', 8000,
       (SELECT category_id FROM category WHERE name='가전/전자기기'), (SELECT id FROM member WHERE username='test3'), '/images/items/wireless-microphones.png');

-- 생활/가구
INSERT INTO item (title, description, price, category_id, member_id, image_url)
VALUES ('접이식 의자 2개 대여', '손님 방문이나 실내 행사에 활용하기 좋은 접이식 의자 두 개입니다.', 4000,
       (SELECT category_id FROM category WHERE name='생활/가구'), (SELECT id FROM member WHERE username='test4'), '/images/items/folding-chairs.png');

INSERT INTO item (title, description, price, category_id, member_id, image_url)
VALUES ('행사용 이동식 행거 대여', '옷을 걸어둘 수 있는 바퀴 달린 행거입니다. 높이를 조절할 수 있습니다.', 5000,
       (SELECT category_id FROM category WHERE name='생활/가구'), (SELECT id FROM member WHERE username='test5'), '/images/items/clothes-rack.png');

INSERT INTO item (title, description, price, category_id, member_id, image_url)
VALUES ('접이식 사다리 대여', '집 안의 높은 곳을 정리할 때 사용하는 가정용 사다리입니다.', 4000,
       (SELECT category_id FROM category WHERE name='생활/가구'), (SELECT id FROM member WHERE username='test1'), '/images/items/step-ladder.png');

INSERT INTO item (title, description, price, category_id, member_id, image_url)
VALUES ('스팀 다리미 빌려드려요', '외출복을 정리할 때 사용하는 스팀 다리미입니다. 물통을 비워 반납해 주세요.', 4000,
       (SELECT category_id FROM category WHERE name='생활/가구'), (SELECT id FROM member WHERE username='test2'), '/images/items/garment-steamer.png');

INSERT INTO item (title, description, price, category_id, member_id, image_url)
VALUES ('카펫 청소기 주말 대여', '러그와 패브릭 소파 청소에 사용하는 세척 청소기입니다.', 12000,
       (SELECT category_id FROM category WHERE name='생활/가구'), (SELECT id FROM member WHERE username='test3'), '/images/items/carpet-cleaner.png');

INSERT INTO item (title, description, price, category_id, member_id, image_url)
VALUES ('가정용 공구함 대여', '망치, 드라이버, 줄자 등이 들어 있는 가정용 기본 공구 세트입니다.', 3500,
       (SELECT category_id FROM category WHERE name='생활/가구'), (SELECT id FROM member WHERE username='test4'), '/images/items/household-toolbox.png');

-- 스포츠/레저
INSERT INTO item (title, description, price, category_id, member_id, image_url)
VALUES ('배드민턴 라켓 세트 대여', '라켓 두 개와 셔틀콕이 포함된 입문용 배드민턴 세트입니다.', 3000,
       (SELECT category_id FROM category WHERE name='스포츠/레저'), (SELECT id FROM member WHERE username='test5'), '/images/items/badminton-set.png');

INSERT INTO item (title, description, price, category_id, member_id, image_url)
VALUES ('테니스 라켓 빌려드려요', '테니스를 체험해 보고 싶은 분을 위한 성인용 라켓입니다.', 5000,
       (SELECT category_id FROM category WHERE name='스포츠/레저'), (SELECT id FROM member WHERE username='test1'), '/images/items/tennis-racket.png');

INSERT INTO item (title, description, price, category_id, member_id, image_url)
VALUES ('축구공과 펌프 대여', '야외 운동에 사용할 수 있는 축구공입니다. 공기 주입 펌프를 함께 드립니다.', 2500,
       (SELECT category_id FROM category WHERE name='스포츠/레저'), (SELECT id FROM member WHERE username='test2'), '/images/items/football-pump.png');

INSERT INTO item (title, description, price, category_id, member_id, image_url)
VALUES ('농구공 하루 대여', '실내외 코트에서 사용할 수 있는 농구공입니다.', 2500,
       (SELECT category_id FROM category WHERE name='스포츠/레저'), (SELECT id FROM member WHERE username='test3'), '/images/items/basketball.png');

INSERT INTO item (title, description, price, category_id, member_id, image_url)
VALUES ('요가 매트 세트 대여', '홈트레이닝과 스트레칭에 사용하는 매트와 요가 블록 세트입니다.', 3000,
       (SELECT category_id FROM category WHERE name='스포츠/레저'), (SELECT id FROM member WHERE username='test4'), '/images/items/yoga-set.png');

INSERT INTO item (title, description, price, category_id, member_id, image_url)
VALUES ('탁구 라켓 2개 세트 대여', '라켓 두 개와 탁구공이 들어 있는 탁구 세트입니다.', 2500,
       (SELECT category_id FROM category WHERE name='스포츠/레저'), (SELECT id FROM member WHERE username='test5'), '/images/items/table-tennis-set.png');

INSERT INTO item (title, description, price, category_id, member_id, image_url)
VALUES ('인라인 스케이트 대여', '발 크기를 조절할 수 있는 인라인 스케이트입니다. 보호대를 함께 제공합니다.', 7000,
       (SELECT category_id FROM category WHERE name='스포츠/레저'), (SELECT id FROM member WHERE username='test1'), '/images/items/inline-skates.png');

-- 도서/취미
INSERT INTO item (title, description, price, category_id, member_id, image_url)
VALUES ('입문용 통기타 대여', '기타를 처음 연습하는 분을 위한 통기타입니다. 케이스와 튜너가 포함됩니다.', 6000,
       (SELECT category_id FROM category WHERE name='도서/취미'), (SELECT id FROM member WHERE username='test2'), '/images/items/acoustic-guitar.png');

INSERT INTO item (title, description, price, category_id, member_id, image_url)
VALUES ('전자 키보드 대여', '집에서 연습할 수 있는 전자 키보드입니다. 전원 어댑터가 포함됩니다.', 9000,
       (SELECT category_id FROM category WHERE name='도서/취미'), (SELECT id FROM member WHERE username='test3'), '/images/items/electronic-keyboard.png');

INSERT INTO item (title, description, price, category_id, member_id, image_url)
VALUES ('수채화 도구 세트 대여', '물감과 팔레트, 붓이 포함된 수채화 체험 세트입니다. 종이는 별도입니다.', 3500,
       (SELECT category_id FROM category WHERE name='도서/취미'), (SELECT id FROM member WHERE username='test4'), '/images/items/watercolor-set.png');

INSERT INTO item (title, description, price, category_id, member_id, image_url)
VALUES ('재봉틀 주말 대여', '간단한 수선과 소품 제작에 사용하는 가정용 재봉틀입니다.', 8000,
       (SELECT category_id FROM category WHERE name='도서/취미'), (SELECT id FROM member WHERE username='test5'), '/images/items/sewing-machine.png');

INSERT INTO item (title, description, price, category_id, member_id, image_url)
VALUES ('한국사 도서 세트 대여', '한국사를 흐름에 따라 읽을 수 있는 입문 도서 다섯 권입니다.', 3000,
       (SELECT category_id FROM category WHERE name='도서/취미'), (SELECT id FROM member WHERE username='test1'), '/images/items/history-books.png');

INSERT INTO item (title, description, price, category_id, member_id, image_url)
VALUES ('천체 망원경 대여', '달과 밝은 천체를 관찰하는 입문용 망원경입니다. 삼각대가 포함됩니다.', 12000,
       (SELECT category_id FROM category WHERE name='도서/취미'), (SELECT id FROM member WHERE username='test2'), '/images/items/telescope.png');

INSERT INTO item (title, description, price, category_id, member_id, image_url)
VALUES ('퍼즐 1000피스 대여', '혼자 또는 가족과 함께 맞추기 좋은 1000피스 풍경 퍼즐입니다.', 2500,
       (SELECT category_id FROM category WHERE name='도서/취미'), (SELECT id FROM member WHERE username='test3'), '/images/items/jigsaw-puzzle.png');

-- 기타
INSERT INTO item (title, description, price, category_id, member_id, image_url)
VALUES ('여행용 캐리어 24인치 대여', '짧은 여행에 사용하기 좋은 중형 캐리어입니다. 바퀴 상태를 확인했습니다.', 6000,
       (SELECT category_id FROM category WHERE name='기타'), (SELECT id FROM member WHERE username='test4'), '/images/items/suitcase.png');

INSERT INTO item (title, description, price, category_id, member_id, image_url)
VALUES ('반려동물 이동장 대여', '소형 반려동물의 병원 방문과 이동에 사용하는 이동장입니다.', 4000,
       (SELECT category_id FROM category WHERE name='기타'), (SELECT id FROM member WHERE username='test5'), '/images/items/pet-carrier.png');

INSERT INTO item (title, description, price, category_id, member_id, image_url)
VALUES ('행사용 접이식 카트 대여', '상자와 짐을 옮길 수 있는 접이식 운반 카트입니다.', 5000,
       (SELECT category_id FROM category WHERE name='기타'), (SELECT id FROM member WHERE username='test1'), '/images/items/folding-hand-truck.png');

INSERT INTO item (title, description, price, category_id, member_id, image_url)
VALUES ('촬영 배경지 거치대 대여', '소품 촬영을 위한 배경 거치대입니다. 흰색 배경 천을 함께 제공합니다.', 7000,
       (SELECT category_id FROM category WHERE name='기타'), (SELECT id FROM member WHERE username='test2'), '/images/items/backdrop-stand.png');

INSERT INTO item (title, description, price, category_id, member_id, image_url)
VALUES ('파티 장식 세트 대여', '생일 모임에 사용할 수 있는 가랜드와 장식 소품 세트입니다.', 5000,
       (SELECT category_id FROM category WHERE name='기타'), (SELECT id FROM member WHERE username='test3'), '/images/items/party-decoration.png');

INSERT INTO item (title, description, price, category_id, member_id, image_url)
VALUES ('전시용 이젤 2개 대여', '안내판과 작품 전시에 사용하는 접이식 이젤 두 개입니다.', 4000,
       (SELECT category_id FROM category WHERE name='기타'), (SELECT id FROM member WHERE username='test4'), '/images/items/display-easels.png');

INSERT INTO item (title, description, price, category_id, member_id, image_url)
VALUES ('대형 돗자리 빌려드려요', '공원 나들이와 야외 모임에 사용할 수 있는 대형 돗자리입니다.', 2500,
       (SELECT category_id FROM category WHERE name='기타'), (SELECT id FROM member WHERE username='test5'), '/images/items/picnic-mat.png');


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

-- 11. test3 후기 페이지 이동 예시 (반납 대여 및 후기 11건 추가)
INSERT INTO rental (item_id, member_id, requested_at, rental_start_date, rental_end_date, rental_status, approved_at, returned_at, request_content)
SELECT item_id, (SELECT id FROM member WHERE username='test3'),
       TIMESTAMP '2026-11-10 09:00:00', TIMESTAMP '2026-11-12 09:00:00', TIMESTAMP '2026-11-13 18:00:00',
       '반납', TIMESTAMP '2026-11-10 12:00:00', TIMESTAMP '2026-11-13 17:30:00', 'test3 후기 페이지 이동 예시'
FROM item
WHERE title IN ('4인용 가족 텐트 대여',
                '캠핑 타프 세트 대여',
                '캠핑 버너 빌려드려요',
                '아이스박스 35L 대여',
                '접이식 캠핑 웨건 대여',
                '등산 배낭 40L 대여',
                '액션 카메라 여행 대여',
                '카메라 삼각대 빌려드려요',
                '태블릿 하루 대여',
                '휴대용 보조배터리 대여',
                '접이식 의자 2개 대여');

INSERT INTO review (member_id, item_id, rental_id, content, rating)
SELECT r.member_id, r.item_id, r.rental_id, v.content, v.rating
FROM rental r
JOIN item i ON i.item_id = r.item_id
JOIN (VALUES
    ('4인용 가족 텐트 대여', '넓어서 가족끼리 편하게 사용했어요.', 5),
    ('캠핑 타프 세트 대여', '구성품이 빠짐없이 들어 있었어요.', 5),
    ('캠핑 버너 빌려드려요', '불 조절이 쉬웠고 상태도 좋았어요.', 5),
    ('아이스박스 35L 대여', '음료를 넉넉히 담기 좋았어요.', 4),
    ('접이식 캠핑 웨건 대여', '짐을 한 번에 옮길 수 있어 편했어요.', 5),
    ('등산 배낭 40L 대여', '등산할 때 짐이 잘 정리됐어요.', 4),
    ('액션 카메라 여행 대여', '야외 활동을 기록하기 좋았어요.', 5),
    ('카메라 삼각대 빌려드려요', '높이 조절이 쉽고 흔들림이 적었어요.', 5),
    ('태블릿 하루 대여', '화면 상태가 깔끔하고 충전도 잘 됐어요.', 4),
    ('휴대용 보조배터리 대여', '외출하는 동안 충전 걱정을 덜었어요.', 5),
    ('접이식 의자 2개 대여', '손님이 왔을 때 편하게 사용했어요.', 4)
) v(title, content, rating) ON v.title = i.title
WHERE r.member_id = (SELECT id FROM member WHERE username='test3')
  AND r.rental_status = '반납'
  AND r.request_content = 'test3 후기 페이지 이동 예시';

-- 12. test3 찜 목록 페이지 이동 예시 (기존 예시 물품 10개 추가)
INSERT INTO favorites (member_id, item_id)
VALUES ((SELECT id FROM member WHERE username='test3'), (SELECT item_id FROM item WHERE title='4인용 가족 텐트 대여')),
       ((SELECT id FROM member WHERE username='test3'), (SELECT item_id FROM item WHERE title='캠핑 타프 세트 대여')),
       ((SELECT id FROM member WHERE username='test3'), (SELECT item_id FROM item WHERE title='캠핑 버너 빌려드려요')),
       ((SELECT id FROM member WHERE username='test3'), (SELECT item_id FROM item WHERE title='아이스박스 35L 대여')),
       ((SELECT id FROM member WHERE username='test3'), (SELECT item_id FROM item WHERE title='접이식 캠핑 웨건 대여')),
       ((SELECT id FROM member WHERE username='test3'), (SELECT item_id FROM item WHERE title='등산 배낭 40L 대여')),
       ((SELECT id FROM member WHERE username='test3'), (SELECT item_id FROM item WHERE title='액션 카메라 여행 대여')),
       ((SELECT id FROM member WHERE username='test3'), (SELECT item_id FROM item WHERE title='카메라 삼각대 빌려드려요')),
       ((SELECT id FROM member WHERE username='test3'), (SELECT item_id FROM item WHERE title='태블릿 하루 대여')),
       ((SELECT id FROM member WHERE username='test3'), (SELECT item_id FROM item WHERE title='휴대용 보조배터리 대여'));
