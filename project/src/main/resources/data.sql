-- 1. 관리자 예시 계정 등록 (ID 1번 생성)
-- 로컬 예시 로그인: admin_demo / AdminDemo2026!
INSERT INTO member (id, username, password_hash, name, email, joined_at, member_role)
VALUES (1, 'admin_demo', '$2a$10$7yWq.yMM4RQbhUUCQeanMuzbWty19qqHmkcFyOZBdyq94IoRaedMS', '예시관리자', 'admin-demo@example.com', CURRENT_TIMESTAMP, 'ADMIN');

-- 물품, 대여, 후기 기능 확인을 위한 데모 데이터입니다.
-- 데모 계정 test1부터 test5까지의 비밀번호는 모두 Test1234!입니다.

-- 2. 물품 카테고리
INSERT INTO category (category_id, name)
VALUES (1, '캠핑/아웃도어');

INSERT INTO category (category_id, name)
VALUES (2, '가전/전자기기');

INSERT INTO category (category_id, name)
VALUES (3, '생활/가구');

INSERT INTO category (category_id, name)
VALUES (4, '스포츠/레저');

INSERT INTO category (category_id, name)
VALUES (5, '도서/취미');

INSERT INTO category (category_id, name)
VALUES (6, '기타');


-- 3. 데모 회원 등록
-- 예시 아이디: test1 비밀번호: Test1234!
INSERT INTO member (id, username, password_hash, name, email, joined_at, member_role)
VALUES (2, 'test1', '$2a$10$CP/UAsL73DlaI/dAp1W96OYT4xgGVfPWPAdDW0OaSls/O0/cA5OR.', '김민준', 'test1-rental@example.com', CURRENT_TIMESTAMP, 'MEMBER');

INSERT INTO member (id, username, password_hash, name, email, joined_at, member_role)
VALUES (3, 'test2', '$2a$10$CP/UAsL73DlaI/dAp1W96OYT4xgGVfPWPAdDW0OaSls/O0/cA5OR.', '이서연', 'test2-rental@example.com', CURRENT_TIMESTAMP, 'MEMBER');

INSERT INTO member (id, username, password_hash, name, email, joined_at, member_role)
VALUES (4, 'test3', '$2a$10$CP/UAsL73DlaI/dAp1W96OYT4xgGVfPWPAdDW0OaSls/O0/cA5OR.', '박지호', 'test3-rental@example.com', CURRENT_TIMESTAMP, 'MEMBER');

INSERT INTO member (id, username, password_hash, name, email, joined_at, member_role)
VALUES (5, 'test4', '$2a$10$CP/UAsL73DlaI/dAp1W96OYT4xgGVfPWPAdDW0OaSls/O0/cA5OR.', '최유진', 'test4-rental@example.com', CURRENT_TIMESTAMP, 'MEMBER');

INSERT INTO member (id, username, password_hash, name, email, joined_at, member_role)
VALUES (6, 'test5', '$2a$10$CP/UAsL73DlaI/dAp1W96OYT4xgGVfPWPAdDW0OaSls/O0/cA5OR.', '정도윤', 'test5-rental@example.com', CURRENT_TIMESTAMP, 'MEMBER');

-- 4. 기존 예시 물품 10개 (아래 대여·후기·찜 데이터에서 참조합니다.)
INSERT INTO item (item_id, title, description, price, category_id, member_id, image_url, available_from, available_until)
VALUES (1, '2인용 텐트 주말 대여', '가볍고 설치가 쉬운 2인용 텐트입니다.', 5000,
       1, 2, '/images/items/two-person-tent.png', DATE '2026-01-01', DATE '2027-12-31');

INSERT INTO item (item_id, title, description, price, category_id, member_id, image_url, available_from, available_until)
VALUES (2, '미러리스 카메라 대여', '여행과 일상 촬영에 좋은 카메라입니다.', 7000,
       2, 2, '/images/items/mirrorless-camera.png', DATE '2026-01-01', DATE '2027-12-31');

INSERT INTO item (item_id, title, description, price, category_id, member_id, image_url, available_from, available_until)
VALUES (3, '블루투스 스피커 빌려드려요', '캠핑과 실내에서 사용할 수 있는 스피커입니다.', 2000,
       2, 3, '/images/items/bluetooth-speaker.png', DATE '2026-01-01', DATE '2027-12-31');

INSERT INTO item (item_id, title, description, price, category_id, member_id, image_url, available_from, available_until)
VALUES (4, '원목 접이식 테이블 대여', '보관하기 편한 원목 접이식 테이블입니다.', 3000,
       3, 3, '/images/items/wood-folding-table.png', DATE '2026-01-01', DATE '2027-12-31');

INSERT INTO item (item_id, title, description, price, category_id, member_id, image_url, available_from, available_until)
VALUES (5, '전동 드릴 세트 빌려드려요', '가정용 비트가 포함된 전동 드릴입니다.', 2500,
       3, 4, '/images/items/cordless-drill.png', DATE '2026-01-01', DATE '2027-12-31');

INSERT INTO item (item_id, title, description, price, category_id, member_id, image_url, available_from, available_until)
VALUES (6, '자전거 헬멧 대여', '성인용 조절식 자전거 헬멧입니다.', 1000,
       4, 4, '/images/items/bicycle-helmet.png', DATE '2026-01-01', DATE '2027-12-31');

INSERT INTO item (item_id, title, description, price, category_id, member_id, image_url, available_from, available_until)
VALUES (7, '캠핑 랜턴 하루 대여', '밝기 조절이 가능한 충전식 랜턴입니다.', 1500,
       1, 5, '/images/items/camping-lantern.png', DATE '2026-01-01', DATE '2027-12-31');

INSERT INTO item (item_id, title, description, price, category_id, member_id, image_url, available_from, available_until)
VALUES (8, '홈베이킹 도구 세트 대여', '케이크와 쿠키를 만들 때 쓰는 도구 세트입니다.', 2000,
       5, 5, '/images/items/baking-tools.png', DATE '2026-01-01', DATE '2027-12-31');

INSERT INTO item (item_id, title, description, price, category_id, member_id, image_url, available_from, available_until)
VALUES (9, '캠핑 의자 빌려드려요', '가볍게 접어 휴대할 수 있는 캠핑 의자입니다.', 1500,
       1, 6, '/images/items/camping-chair.png', DATE '2026-01-01', DATE '2027-12-31');

INSERT INTO item (item_id, title, description, price, category_id, member_id, image_url, available_from, available_until)
VALUES (10, '보드게임 주말 대여', '가족과 함께 즐기기 좋은 보드게임 세트입니다.', 1500,
       6, 6, '/images/items/board-game.png', DATE '2026-01-01', DATE '2027-12-31');


-- 4-1. 추가 예시 물품 40개 (총 50개, 데모 회원별 10개씩)
-- 캠핑/아웃도어
INSERT INTO item (item_id, title, description, price, category_id, member_id, image_url, available_from, available_until)
VALUES (11, '4인용 가족 텐트 대여', '가족 캠핑에 사용하기 좋은 4인용 텐트입니다. 팩과 폴대, 보관 가방이 포함됩니다.', 7000,
       1, 2, '/images/items/family-tent.png', DATE '2026-01-01', DATE '2027-12-31');

INSERT INTO item (item_id, title, description, price, category_id, member_id, image_url, available_from, available_until)
VALUES (12, '캠핑 타프 세트 대여', '햇빛을 가릴 수 있는 타프입니다. 폴대와 스트링을 함께 빌려드립니다.', 3500,
       1, 3, '/images/items/camping-tarp.png', DATE '2026-01-01', DATE '2027-12-31');

INSERT INTO item (item_id, title, description, price, category_id, member_id, image_url, available_from, available_until)
VALUES (13, '침낭과 매트 세트 대여', '봄과 가을 캠핑에 적합한 침낭과 1인용 매트 세트입니다.', 2500,
       1, 4, '/images/items/sleeping-bag-mat.png', DATE '2026-01-01', DATE '2027-12-31');

INSERT INTO item (item_id, title, description, price, category_id, member_id, image_url, available_from, available_until)
VALUES (14, '캠핑 버너 빌려드려요', '휴대하기 편한 캠핑용 버너입니다. 연료는 별도로 준비해 주세요.', 2000,
       1, 5, '/images/items/camping-stove.png', DATE '2026-01-01', DATE '2027-12-31');

INSERT INTO item (item_id, title, description, price, category_id, member_id, image_url, available_from, available_until)
VALUES (15, '아이스박스 35L 대여', '음료와 식재료를 보관할 수 있는 35리터 아이스박스입니다.', 2000,
       1, 6, '/images/items/cooler-box.png', DATE '2026-01-01', DATE '2027-12-31');

INSERT INTO item (item_id, title, description, price, category_id, member_id, image_url, available_from, available_until)
VALUES (16, '접이식 캠핑 웨건 대여', '캠핑 장비를 옮길 때 쓰는 접이식 웨건입니다. 사용 후 바퀴를 닦아 주세요.', 3000,
       1, 2, '/images/items/camping-wagon.png', DATE '2026-01-01', DATE '2027-12-31');

INSERT INTO item (item_id, title, description, price, category_id, member_id, image_url, available_from, available_until)
VALUES (17, '등산 배낭 40L 대여', '당일 산행과 가벼운 여행에 적합한 배낭입니다. 레인 커버가 포함됩니다.', 1500,
       1, 3, '/images/items/hiking-backpack.png', DATE '2026-01-01', DATE '2027-12-31');

-- 가전/전자기기
INSERT INTO item (item_id, title, description, price, category_id, member_id, image_url, available_from, available_until)
VALUES (18, '휴대용 빔프로젝터 대여', '집에서 영화를 볼 수 있는 소형 프로젝터입니다. HDMI 케이블이 포함됩니다.', 6000,
       2, 4, '/images/items/mini-projector.png', DATE '2026-01-01', DATE '2027-12-31');

INSERT INTO item (item_id, title, description, price, category_id, member_id, image_url, available_from, available_until)
VALUES (19, '액션 카메라 여행 대여', '여행과 야외 활동 촬영에 적합한 액션 카메라입니다. 마운트가 포함됩니다.', 5000,
       2, 5, '/images/items/action-camera.png', DATE '2026-01-01', DATE '2027-12-31');

INSERT INTO item (item_id, title, description, price, category_id, member_id, image_url, available_from, available_until)
VALUES (20, '카메라 삼각대 빌려드려요', '높이 조절이 가능한 카메라 삼각대입니다. 휴대폰 거치대도 함께 제공합니다.', 1500,
       2, 6, '/images/items/camera-tripod.png', DATE '2026-01-01', DATE '2027-12-31');

INSERT INTO item (item_id, title, description, price, category_id, member_id, image_url, available_from, available_until)
VALUES (21, '태블릿 하루 대여', '영상 시청과 문서 확인에 사용할 수 있는 태블릿입니다. 충전기가 포함됩니다.', 4500,
       2, 2, '/images/items/tablet.png', DATE '2026-01-01', DATE '2027-12-31');

INSERT INTO item (item_id, title, description, price, category_id, member_id, image_url, available_from, available_until)
VALUES (22, '휴대용 보조배터리 대여', '외출과 여행에 사용할 수 있는 대용량 보조배터리입니다.', 500,
       2, 3, '/images/items/power-bank.png', DATE '2026-01-01', DATE '2027-12-31');

INSERT INTO item (item_id, title, description, price, category_id, member_id, image_url, available_from, available_until)
VALUES (23, '무선 마이크 세트 대여', '소규모 발표와 행사에 사용할 수 있는 무선 마이크 2개 세트입니다.', 3500,
       2, 4, '/images/items/wireless-microphones.png', DATE '2026-01-01', DATE '2027-12-31');

-- 생활/가구
INSERT INTO item (item_id, title, description, price, category_id, member_id, image_url, available_from, available_until)
VALUES (24, '접이식 의자 2개 대여', '손님 방문이나 실내 행사에 활용하기 좋은 접이식 의자 두 개입니다.', 1500,
       3, 5, '/images/items/folding-chairs.png', DATE '2026-01-01', DATE '2027-12-31');

INSERT INTO item (item_id, title, description, price, category_id, member_id, image_url, available_from, available_until)
VALUES (25, '행사용 이동식 행거 대여', '옷을 걸어둘 수 있는 바퀴 달린 행거입니다. 높이를 조절할 수 있습니다.', 2000,
       3, 6, '/images/items/clothes-rack.png', DATE '2026-01-01', DATE '2027-12-31');

INSERT INTO item (item_id, title, description, price, category_id, member_id, image_url, available_from, available_until)
VALUES (26, '접이식 사다리 대여', '집 안의 높은 곳을 정리할 때 사용하는 가정용 사다리입니다.', 1500,
       3, 2, '/images/items/step-ladder.png', DATE '2026-01-01', DATE '2027-12-31');

INSERT INTO item (item_id, title, description, price, category_id, member_id, image_url, available_from, available_until)
VALUES (27, '스팀 다리미 빌려드려요', '외출복을 정리할 때 사용하는 스팀 다리미입니다. 물통을 비워 반납해 주세요.', 1500,
       3, 3, '/images/items/garment-steamer.png', DATE '2026-01-01', DATE '2027-12-31');

INSERT INTO item (item_id, title, description, price, category_id, member_id, image_url, available_from, available_until)
VALUES (28, '카펫 청소기 주말 대여', '러그와 패브릭 소파 청소에 사용하는 세척 청소기입니다.', 5000,
       3, 4, '/images/items/carpet-cleaner.png', DATE '2026-01-01', DATE '2027-12-31');

INSERT INTO item (item_id, title, description, price, category_id, member_id, image_url, available_from, available_until)
VALUES (29, '가정용 공구함 대여', '망치, 드라이버, 줄자 등이 들어 있는 가정용 기본 공구 세트입니다.', 1500,
       3, 5, '/images/items/household-toolbox.png', DATE '2026-01-01', DATE '2027-12-31');

-- 스포츠/레저
INSERT INTO item (item_id, title, description, price, category_id, member_id, image_url, available_from, available_until)
VALUES (30, '배드민턴 라켓 세트 대여', '라켓 두 개와 셔틀콕이 포함된 입문용 배드민턴 세트입니다.', 1000,
       4, 6, '/images/items/badminton-set.png', DATE '2026-01-01', DATE '2027-12-31');

INSERT INTO item (item_id, title, description, price, category_id, member_id, image_url, available_from, available_until)
VALUES (31, '테니스 라켓 빌려드려요', '테니스를 체험해 보고 싶은 분을 위한 성인용 라켓입니다.', 2000,
       4, 2, '/images/items/tennis-racket.png', DATE '2026-01-01', DATE '2027-12-31');

INSERT INTO item (item_id, title, description, price, category_id, member_id, image_url, available_from, available_until)
VALUES (32, '축구공과 펌프 대여', '야외 운동에 사용할 수 있는 축구공입니다. 공기 주입 펌프를 함께 드립니다.', 500,
       4, 3, '/images/items/football-pump.png', DATE '2026-01-01', DATE '2027-12-31');

INSERT INTO item (item_id, title, description, price, category_id, member_id, image_url, available_from, available_until)
VALUES (33, '농구공 하루 대여', '실내외 코트에서 사용할 수 있는 농구공입니다.', 500,
       4, 4, '/images/items/basketball.png', DATE '2026-01-01', DATE '2027-12-31');

INSERT INTO item (item_id, title, description, price, category_id, member_id, image_url, available_from, available_until)
VALUES (34, '요가 매트 세트 대여', '홈트레이닝과 스트레칭에 사용하는 매트와 요가 블록 세트입니다.', 1000,
       4, 5, '/images/items/yoga-set.png', DATE '2026-01-01', DATE '2027-12-31');

INSERT INTO item (item_id, title, description, price, category_id, member_id, image_url, available_from, available_until)
VALUES (35, '탁구 라켓 2개 세트 대여', '라켓 두 개와 탁구공이 들어 있는 탁구 세트입니다.', 500,
       4, 6, '/images/items/table-tennis-set.png', DATE '2026-01-01', DATE '2027-12-31');

INSERT INTO item (item_id, title, description, price, category_id, member_id, image_url, available_from, available_until)
VALUES (36, '인라인 스케이트 대여', '발 크기를 조절할 수 있는 인라인 스케이트입니다. 보호대를 함께 제공합니다.', 3000,
       4, 2, '/images/items/inline-skates.png', DATE '2026-01-01', DATE '2027-12-31');

-- 도서/취미
INSERT INTO item (item_id, title, description, price, category_id, member_id, image_url, available_from, available_until)
VALUES (37, '입문용 통기타 대여', '기타를 처음 연습하는 분을 위한 통기타입니다. 케이스와 튜너가 포함됩니다.', 2500,
       5, 3, '/images/items/acoustic-guitar.png', DATE '2026-01-01', DATE '2027-12-31');

INSERT INTO item (item_id, title, description, price, category_id, member_id, image_url, available_from, available_until)
VALUES (38, '전자 키보드 대여', '집에서 연습할 수 있는 전자 키보드입니다. 전원 어댑터가 포함됩니다.', 4000,
       5, 4, '/images/items/electronic-keyboard.png', DATE '2026-01-01', DATE '2027-12-31');

INSERT INTO item (item_id, title, description, price, category_id, member_id, image_url, available_from, available_until)
VALUES (39, '수채화 도구 세트 대여', '물감과 팔레트, 붓이 포함된 수채화 체험 세트입니다. 종이는 별도입니다.', 1000,
       5, 5, '/images/items/watercolor-set.png', DATE '2026-01-01', DATE '2027-12-31');

INSERT INTO item (item_id, title, description, price, category_id, member_id, image_url, available_from, available_until)
VALUES (40, '재봉틀 주말 대여', '간단한 수선과 소품 제작에 사용하는 가정용 재봉틀입니다.', 3500,
       5, 6, '/images/items/sewing-machine.png', DATE '2026-01-01', DATE '2027-12-31');

INSERT INTO item (item_id, title, description, price, category_id, member_id, image_url, available_from, available_until)
VALUES (41, '한국사 도서 세트 대여', '한국사를 흐름에 따라 읽을 수 있는 입문 도서 다섯 권입니다.', 1000,
       5, 2, '/images/items/history-books.png', DATE '2026-01-01', DATE '2027-12-31');

INSERT INTO item (item_id, title, description, price, category_id, member_id, image_url, available_from, available_until)
VALUES (42, '천체 망원경 대여', '달과 밝은 천체를 관찰하는 입문용 망원경입니다. 삼각대가 포함됩니다.', 5000,
       5, 3, '/images/items/telescope.png', DATE '2026-01-01', DATE '2027-12-31');

INSERT INTO item (item_id, title, description, price, category_id, member_id, image_url, available_from, available_until)
VALUES (43, '퍼즐 1000피스 대여', '혼자 또는 가족과 함께 맞추기 좋은 1000피스 풍경 퍼즐입니다.', 500,
       5, 4, '/images/items/jigsaw-puzzle.png', DATE '2026-01-01', DATE '2027-12-31');

-- 기타
INSERT INTO item (item_id, title, description, price, category_id, member_id, image_url, available_from, available_until)
VALUES (44, '여행용 캐리어 24인치 대여', '짧은 여행에 사용하기 좋은 중형 캐리어입니다. 바퀴 상태를 확인했습니다.', 2500,
       6, 5, '/images/items/suitcase.png', DATE '2026-01-01', DATE '2027-12-31');

INSERT INTO item (item_id, title, description, price, category_id, member_id, image_url, available_from, available_until)
VALUES (45, '반려동물 이동장 대여', '소형 반려동물의 병원 방문과 이동에 사용하는 이동장입니다.', 1500,
       6, 6, '/images/items/pet-carrier.png', DATE '2026-01-01', DATE '2027-12-31');

INSERT INTO item (item_id, title, description, price, category_id, member_id, image_url, available_from, available_until)
VALUES (46, '행사용 접이식 카트 대여', '상자와 짐을 옮길 수 있는 접이식 운반 카트입니다.', 2000,
       6, 2, '/images/items/folding-hand-truck.png', DATE '2026-01-01', DATE '2027-12-31');

INSERT INTO item (item_id, title, description, price, category_id, member_id, image_url, available_from, available_until)
VALUES (47, '촬영 배경지 거치대 대여', '소품 촬영을 위한 배경 거치대입니다. 흰색 배경 천을 함께 제공합니다.', 3000,
       6, 3, '/images/items/backdrop-stand.png', DATE '2026-01-01', DATE '2027-12-31');

INSERT INTO item (item_id, title, description, price, category_id, member_id, image_url, available_from, available_until)
VALUES (48, '파티 장식 세트 대여', '생일 모임에 사용할 수 있는 가랜드와 장식 소품 세트입니다.', 1500,
       6, 4, '/images/items/party-decoration.png', DATE '2026-01-01', DATE '2027-12-31');

INSERT INTO item (item_id, title, description, price, category_id, member_id, image_url, available_from, available_until)
VALUES (49, '전시용 이젤 2개 대여', '안내판과 작품 전시에 사용하는 접이식 이젤 두 개입니다.', 1500,
       6, 5, '/images/items/display-easels.png', DATE '2026-01-01', DATE '2027-12-31');

INSERT INTO item (item_id, title, description, price, category_id, member_id, image_url, available_from, available_until)
VALUES (50, '대형 돗자리 빌려드려요', '공원 나들이와 야외 모임에 사용할 수 있는 대형 돗자리입니다.', 500,
       6, 6, '/images/items/picnic-mat.png', DATE '2026-01-01', DATE '2027-12-31');


-- 4-2. 추가 물품 50개 (이미지 연결)
INSERT INTO item (item_id, title, description, price, category_id, member_id, image_url, available_from, available_until)
VALUES (51, '그물형 캠핑 해먹', '나무 사이에 설치하는 그물형 해먹입니다.', 1500,
       1, 2, '/images/items/camping-hammock.jpg', DATE '2026-01-01', DATE '2027-12-31');

INSERT INTO item (item_id, title, description, price, category_id, member_id, image_url, available_from, available_until)
VALUES (52, '캠핑용 주전자', '모닥불이나 버너에 올려 쓰는 작은 주전자입니다.', 1000,
       1, 3, '/images/items/camping-kettle.jpg', DATE '2026-01-01', DATE '2027-12-31');

INSERT INTO item (item_id, title, description, price, category_id, member_id, image_url, available_from, available_until)
VALUES (53, '캠핑 코펠 세트', '냄비와 팬을 포개 보관하는 캠핑 조리 세트입니다.', 2000,
       1, 4, '/images/items/camping-cookware.jpg', DATE '2026-01-01', DATE '2027-12-31');

INSERT INTO item (item_id, title, description, price, category_id, member_id, image_url, available_from, available_until)
VALUES (54, '휴대용 캠핑 샤워기', '물통에 연결해 쓰는 휴대용 샤워기입니다.', 1500,
       1, 5, '/images/items/camping-shower.jpg', DATE '2026-01-01', DATE '2027-12-31');

INSERT INTO item (item_id, title, description, price, category_id, member_id, image_url, available_from, available_until)
VALUES (55, '접이식 캠핑 야전침대', '설치가 간편한 접이식 1인용 야전침대입니다.', 3000,
       1, 6, '/images/items/camping-cot.jpg', DATE '2026-01-01', DATE '2027-12-31');

INSERT INTO item (item_id, title, description, price, category_id, member_id, image_url, available_from, available_until)
VALUES (56, '등산 스틱 2개 세트', '길이 조절이 가능한 등산 스틱 두 개입니다.', 1500,
       1, 2, '/images/items/trekking-poles.jpg', DATE '2026-01-01', DATE '2027-12-31');

INSERT INTO item (item_id, title, description, price, category_id, member_id, image_url, available_from, available_until)
VALUES (57, '캠핑 버너 바람막이', '버너 주변에 세우는 접이식 바람막이입니다.', 500,
       1, 3, '/images/items/camping-windscreen.jpg', DATE '2026-01-01', DATE '2027-12-31');

INSERT INTO item (item_id, title, description, price, category_id, member_id, image_url, available_from, available_until)
VALUES (58, '캠핑 물통 10L', '수도꼭지가 달린 캠핑용 물통입니다.', 1000,
       1, 4, '/images/items/camping-water-jug.jpg', DATE '2026-01-01', DATE '2027-12-31');

INSERT INTO item (item_id, title, description, price, category_id, member_id, image_url, available_from, available_until)
VALUES (59, '접이식 캠핑 화로대', '야외에서 사용하는 접이식 스테인리스 화로대입니다.', 3000,
       1, 5, '/images/items/camping-fire-pit.jpg', DATE '2026-01-01', DATE '2027-12-31');

INSERT INTO item (item_id, title, description, price, category_id, member_id, image_url, available_from, available_until)
VALUES (60, '휴대용 보조 모니터', '노트북에 연결해 사용하는 휴대용 모니터입니다.', 4000,
       2, 6, '/images/items/portable-monitor.jpg', DATE '2026-01-01', DATE '2027-12-31');

INSERT INTO item (item_id, title, description, price, category_id, member_id, image_url, available_from, available_until)
VALUES (61, 'USB 콘덴서 마이크', '회의나 녹음에 사용할 수 있는 USB 마이크입니다.', 2500,
       2, 2, '/images/items/usb-microphone.jpg', DATE '2026-01-01', DATE '2027-12-31');

INSERT INTO item (item_id, title, description, price, category_id, member_id, image_url, available_from, available_until)
VALUES (62, '휴대용 문서 스캐너', '종이 문서를 디지털 파일로 저장하는 스캐너입니다.', 3000,
       2, 3, '/images/items/document-scanner.jpg', DATE '2026-01-01', DATE '2027-12-31');

INSERT INTO item (item_id, title, description, price, category_id, member_id, image_url, available_from, available_until)
VALUES (63, '휴대용 라벨 프린터', '물건 정리용 라벨을 인쇄하는 소형 프린터입니다.', 1500,
       2, 4, '/images/items/label-printer.jpg', DATE '2026-01-01', DATE '2027-12-31');

INSERT INTO item (item_id, title, description, price, category_id, member_id, image_url, available_from, available_until)
VALUES (64, '펜 드로잉 태블릿', '컴퓨터에 연결해 사용하는 펜 태블릿입니다.', 3000,
       2, 5, '/images/items/drawing-tablet.jpg', DATE '2026-01-01', DATE '2027-12-31');

INSERT INTO item (item_id, title, description, price, category_id, member_id, image_url, available_from, available_until)
VALUES (65, '즉석 필름 카메라', '촬영 직후 사진을 인화할 수 있는 카메라입니다.', 3500,
       2, 6, '/images/items/instant-camera.jpg', DATE '2026-01-01', DATE '2027-12-31');

INSERT INTO item (item_id, title, description, price, category_id, member_id, image_url, available_from, available_until)
VALUES (66, '카메라 짐벌', '동영상 촬영 시 흔들림을 줄이는 짐벌입니다.', 4500,
       2, 2, '/images/items/camera-gimbal.jpg', DATE '2026-01-01', DATE '2027-12-31');

INSERT INTO item (item_id, title, description, price, category_id, member_id, image_url, available_from, available_until)
VALUES (67, '탁상용 링 조명', '화상 통화와 촬영에 쓰는 원형 조명입니다.', 2000,
       2, 3, '/images/items/ring-light.jpg', DATE '2026-01-01', DATE '2027-12-31');

INSERT INTO item (item_id, title, description, price, category_id, member_id, image_url, available_from, available_until)
VALUES (68, 'VR 헤드셋 세트', '헤드셋과 컨트롤러가 포함된 VR 세트입니다.', 6000,
       2, 4, '/images/items/vr-headset.jpg', DATE '2026-01-01', DATE '2027-12-31');

INSERT INTO item (item_id, title, description, price, category_id, member_id, image_url, available_from, available_until)
VALUES (69, '스팀 물걸레 청소기', '바닥을 스팀으로 닦는 물걸레 청소기입니다.', 3000,
       3, 5, '/images/items/steam-mop.jpg', DATE '2026-01-01', DATE '2027-12-31');

INSERT INTO item (item_id, title, description, price, category_id, member_id, image_url, available_from, available_until)
VALUES (70, '유리창 물기 제거기', '창문이나 거울에 남은 물기를 제거하는 청소기입니다.', 2500,
       3, 6, '/images/items/window-vacuum.jpg', DATE '2026-01-01', DATE '2027-12-31');

INSERT INTO item (item_id, title, description, price, category_id, member_id, image_url, available_from, available_until)
VALUES (71, '싱글 에어매트리스', '손님용으로 사용할 수 있는 싱글 에어매트리스입니다.', 2500,
       3, 2, '/images/items/air-mattress.jpg', DATE '2026-01-01', DATE '2027-12-31');

INSERT INTO item (item_id, title, description, price, category_id, member_id, image_url, available_from, available_until)
VALUES (72, '레이저 거리 측정기', '실내 치수를 재는 데 쓰는 휴대용 측정기입니다.', 2000,
       3, 3, '/images/items/laser-measure.jpg', DATE '2026-01-01', DATE '2027-12-31');

INSERT INTO item (item_id, title, description, price, category_id, member_id, image_url, available_from, available_until)
VALUES (73, '레이저 수평기', '선반이나 액자를 설치할 때 쓰는 수평기입니다.', 2500,
       3, 4, '/images/items/laser-level.jpg', DATE '2026-01-01', DATE '2027-12-31');

INSERT INTO item (item_id, title, description, price, category_id, member_id, image_url, available_from, available_until)
VALUES (74, '벽지 제거 스팀기', '벽지를 떼어낼 때 사용하는 스팀기입니다.', 3000,
       3, 5, '/images/items/wallpaper-steamer.jpg', DATE '2026-01-01', DATE '2027-12-31');

INSERT INTO item (item_id, title, description, price, category_id, member_id, image_url, available_from, available_until)
VALUES (75, '소켓 렌치 세트', '다양한 크기의 볼트를 조이는 렌치 세트입니다.', 1500,
       3, 6, '/images/items/socket-wrench-set.jpg', DATE '2026-01-01', DATE '2027-12-31');

INSERT INTO item (item_id, title, description, price, category_id, member_id, image_url, available_from, available_until)
VALUES (76, '디지털 캘리퍼스', '작은 부품의 두께와 지름을 재는 측정기입니다.', 1000,
       3, 2, '/images/items/digital-caliper.jpg', DATE '2026-01-01', DATE '2027-12-31');

INSERT INTO item (item_id, title, description, price, category_id, member_id, image_url, available_from, available_until)
VALUES (77, '조절식 덤벨 세트', '무게를 바꿔가며 사용할 수 있는 덤벨 두 개입니다.', 3500,
       4, 3, '/images/items/adjustable-dumbbells.jpg', DATE '2026-01-01', DATE '2027-12-31');

INSERT INTO item (item_id, title, description, price, category_id, member_id, image_url, available_from, available_until)
VALUES (78, '케틀벨 12kg', '홈트레이닝용 손잡이 달린 케틀벨입니다.', 1500,
       4, 4, '/images/items/kettlebell.jpg', DATE '2026-01-01', DATE '2027-12-31');

INSERT INTO item (item_id, title, description, price, category_id, member_id, image_url, available_from, available_until)
VALUES (79, '복싱 글러브 세트', '샌드백 운동에 사용할 수 있는 복싱 글러브 한 쌍입니다.', 2000,
       4, 5, '/images/items/boxing-gloves.jpg', DATE '2026-01-01', DATE '2027-12-31');

INSERT INTO item (item_id, title, description, price, category_id, member_id, image_url, available_from, available_until)
VALUES (80, '자전거 스탠드 펌프', '게이지를 보며 공기를 넣을 수 있는 자전거 펌프입니다.', 1000,
       4, 6, '/images/items/bike-floor-pump.jpg', DATE '2026-01-01', DATE '2027-12-31');

INSERT INTO item (item_id, title, description, price, category_id, member_id, image_url, available_from, available_until)
VALUES (81, '입문용 스케이트보드', '기본 주행을 연습하기 좋은 스케이트보드입니다.', 2000,
       4, 2, '/images/items/skateboard.jpg', DATE '2026-01-01', DATE '2027-12-31');

INSERT INTO item (item_id, title, description, price, category_id, member_id, image_url, available_from, available_until)
VALUES (82, '피클볼 라켓 세트', '라켓 두 개와 공이 포함된 피클볼 세트입니다.', 2500,
       4, 3, '/images/items/pickleball-set.jpg', DATE '2026-01-01', DATE '2027-12-31');

INSERT INTO item (item_id, title, description, price, category_id, member_id, image_url, available_from, available_until)
VALUES (83, '수영 킥보드 2개', '발차기 연습에 사용하는 수영 보조판입니다.', 1000,
       4, 4, '/images/items/swim-kickboard.jpg', DATE '2026-01-01', DATE '2027-12-31');

INSERT INTO item (item_id, title, description, price, category_id, member_id, image_url, available_from, available_until)
VALUES (84, '접이식 로잉머신', '집에서 전신 운동을 할 수 있는 접이식 로잉머신입니다.', 5500,
       4, 5, '/images/items/rowing-machine.jpg', DATE '2026-01-01', DATE '2027-12-31');

INSERT INTO item (item_id, title, description, price, category_id, member_id, image_url, available_from, available_until)
VALUES (85, '소프라노 우쿨렐레', '가볍게 연주하기 좋은 소프라노 우쿨렐레입니다.', 2000,
       5, 6, '/images/items/ukulele.jpg', DATE '2026-01-01', DATE '2027-12-31');

INSERT INTO item (item_id, title, description, price, category_id, member_id, image_url, available_from, available_until)
VALUES (86, '입문용 바이올린 세트', '바이올린과 활이 포함된 입문용 세트입니다.', 3500,
       5, 2, '/images/items/violin.jpg', DATE '2026-01-01', DATE '2027-12-31');

INSERT INTO item (item_id, title, description, price, category_id, member_id, image_url, available_from, available_until)
VALUES (87, '뜨개질 도구 세트', '대바늘과 코바늘이 들어 있는 뜨개 도구 세트입니다.', 1000,
       5, 3, '/images/items/knitting-kit.jpg', DATE '2026-01-01', DATE '2027-12-31');

INSERT INTO item (item_id, title, description, price, category_id, member_id, image_url, available_from, available_until)
VALUES (88, '캘리그래피 도구 세트', '펜촉과 잉크가 포함된 캘리그래피 세트입니다.', 1500,
       5, 4, '/images/items/calligraphy-kit.jpg', DATE '2026-01-01', DATE '2027-12-31');

INSERT INTO item (item_id, title, description, price, category_id, member_id, image_url, available_from, available_until)
VALUES (89, '케이크 돌림판 세트', '케이크를 꾸밀 때 사용하는 돌림판과 스패튤러입니다.', 1500,
       5, 5, '/images/items/cake-turntable.jpg', DATE '2026-01-01', DATE '2027-12-31');

INSERT INTO item (item_id, title, description, price, category_id, member_id, image_url, available_from, available_until)
VALUES (90, '수동 파스타 제면기', '손잡이를 돌려 반죽을 펴고 면을 자르는 제면기입니다.', 3000,
       5, 6, '/images/items/pasta-maker.jpg', DATE '2026-01-01', DATE '2027-12-31');

INSERT INTO item (item_id, title, description, price, category_id, member_id, image_url, available_from, available_until)
VALUES (91, '접이식 체스 세트', '체스 말을 안에 보관할 수 있는 접이식 체스판입니다.', 1000,
       5, 2, '/images/items/chess-set.jpg', DATE '2026-01-01', DATE '2027-12-31');

INSERT INTO item (item_id, title, description, price, category_id, member_id, image_url, available_from, available_until)
VALUES (92, '보석 십자수 도구 세트', '작은 비즈를 붙이는 취미용 펜과 트레이 세트입니다.', 1000,
       5, 3, '/images/items/diamond-drill-kit.jpg', DATE '2026-01-01', DATE '2027-12-31');

INSERT INTO item (item_id, title, description, price, category_id, member_id, image_url, available_from, available_until)
VALUES (93, '정장용 가먼트백', '정장이나 긴 옷을 접어 운반할 수 있는 가방입니다.', 1500,
       6, 4, '/images/items/portable-garment-bag.jpg', DATE '2026-01-01', DATE '2027-12-31');

INSERT INTO item (item_id, title, description, price, category_id, member_id, image_url, available_from, available_until)
VALUES (94, '반려동물 유모차', '소형 반려동물 이동에 쓰는 접이식 유모차입니다.', 3500,
       6, 5, '/images/items/pet-stroller.jpg', DATE '2026-01-01', DATE '2027-12-31');

INSERT INTO item (item_id, title, description, price, category_id, member_id, image_url, available_from, available_until)
VALUES (95, '접이식 반려동물 울타리', '실내에서 반려동물 공간을 구분하는 접이식 울타리입니다.', 2500,
       6, 6, '/images/items/pet-playpen.jpg', DATE '2026-01-01', DATE '2027-12-31');

INSERT INTO item (item_id, title, description, price, category_id, member_id, image_url, available_from, available_until)
VALUES (96, '장식용 전구 조명', '행사 공간에 걸어 사용하는 전구 조명입니다.', 1500,
       6, 2, '/images/items/decorative-string-lights.jpg', DATE '2026-01-01', DATE '2027-12-31');

INSERT INTO item (item_id, title, description, price, category_id, member_id, image_url, available_from, available_until)
VALUES (97, '의류 전시용 마네킹', '옷을 걸어 전시할 수 있는 상반신 마네킹입니다.', 2500,
       6, 3, '/images/items/clothing-mannequin.jpg', DATE '2026-01-01', DATE '2027-12-31');

INSERT INTO item (item_id, title, description, price, category_id, member_id, image_url, available_from, available_until)
VALUES (98, '휴대용 현금 보관함', '행사나 바자회에서 쓰는 소형 잠금 보관함입니다.', 1000,
       6, 4, '/images/items/cash-box.jpg', DATE '2026-01-01', DATE '2027-12-31');

INSERT INTO item (item_id, title, description, price, category_id, member_id, image_url, available_from, available_until)
VALUES (99, '휴대용 접이식 선풍기', '실내 행사에 쓰기 편한 충전식 선풍기입니다.', 1500,
       6, 5, '/images/items/cooling-fan.jpg', DATE '2026-01-01', DATE '2027-12-31');

INSERT INTO item (item_id, title, description, price, category_id, member_id, image_url, available_from, available_until)
VALUES (100, '접이식 연설대', '발표 자료를 올려놓을 수 있는 가벼운 연설대입니다.', 3000,
       6, 6, '/images/items/portable-podium.jpg', DATE '2026-01-01', DATE '2027-12-31');


-- 5. 김민준의 카메라 대여 신청 (기간 중복 및 승인 충돌 확인)
INSERT INTO rental (rental_id, item_id, member_id, requested_at, rental_start_date, rental_end_date, rental_status, request_content)
VALUES (1, 2, 3, TIMESTAMP '2026-12-01 09:00:00', TIMESTAMP '2026-12-10 10:00:00', TIMESTAMP '2026-12-12 09:00:00', '대기', '가족 여행에서 사용하려고 신청합니다.');

INSERT INTO rental (rental_id, item_id, member_id, requested_at, rental_start_date, rental_end_date, rental_status, request_content)
VALUES (2, 2, 4, TIMESTAMP '2026-12-02 10:00:00', TIMESTAMP '2026-12-12 18:00:00', TIMESTAMP '2026-12-14 12:00:00', '대기', '앞 신청과 하루가 겹치는 기간으로 신청합니다.');

INSERT INTO rental (rental_id, item_id, member_id, requested_at, rental_start_date, rental_end_date, rental_status, request_content)
VALUES (3, 2, 5, TIMESTAMP '2026-12-03 11:00:00', TIMESTAMP '2026-12-11 08:00:00', TIMESTAMP '2026-12-13 20:00:00', '대기', '주말 촬영을 위해 대여 신청합니다.');

INSERT INTO rental (rental_id, item_id, member_id, requested_at, rental_start_date, rental_end_date, rental_status, request_content)
VALUES (4, 2, 6, TIMESTAMP '2026-12-04 12:00:00', TIMESTAMP '2026-12-15 00:00:00', TIMESTAMP '2026-12-17 23:00:00', '대기', '앞 신청 기간이 끝난 뒤 사용하고 싶습니다.');


-- 6. 대여 상태별 예시 데이터
INSERT INTO rental (rental_id, item_id, member_id, requested_at, rental_start_date, rental_end_date, rental_status, approved_at, request_content)
VALUES (5, 3, 4, TIMESTAMP '2026-11-28 09:00:00', TIMESTAMP '2026-12-12 09:00:00', TIMESTAMP '2026-12-14 18:00:00', '승인', TIMESTAMP '2026-11-29 10:00:00', '소유자가 대여를 승인했습니다.');

INSERT INTO rental (rental_id, item_id, member_id, requested_at, rental_start_date, rental_end_date, rental_status, approved_at, request_content)
VALUES (6, 5, 5, TIMESTAMP '2026-11-25 09:00:00', TIMESTAMP '2026-12-04 09:00:00', TIMESTAMP '2026-12-08 18:00:00', '대여중', TIMESTAMP '2026-11-26 10:00:00', '현재 대여 중인 상태입니다.');

INSERT INTO rental (rental_id, item_id, member_id, requested_at, rental_start_date, rental_end_date, rental_status, approved_at, request_content)
VALUES (7, 4, 6, TIMESTAMP '2026-11-22 09:00:00', TIMESTAMP '2026-12-03 09:00:00', TIMESTAMP '2026-12-10 18:00:00', '대여중', TIMESTAMP '2026-11-23 10:00:00', '현재 대여 중인 상태입니다.');

INSERT INTO rental (rental_id, item_id, member_id, requested_at, rental_start_date, rental_end_date, rental_status, approved_at, returned_at, request_content)
VALUES (8, 5, 6, TIMESTAMP '2026-10-05 09:00:00', TIMESTAMP '2026-10-09 09:00:00', TIMESTAMP '2026-10-12 18:00:00', '반납', TIMESTAMP '2026-10-06 10:00:00', TIMESTAMP '2026-10-12 17:30:00', '사용을 마치고 정상 반납했습니다.');

-- 7. test5 후기 미작성 예시. 전동 드릴 세트의 후기 작성 완료 건과 함께 확인할 수 있습니다.
INSERT INTO rental (rental_id, item_id, member_id, requested_at, rental_start_date, rental_end_date, rental_status, approved_at, returned_at, request_content)
VALUES (9, 7, 6, TIMESTAMP '2026-11-18 09:00:00', TIMESTAMP '2026-11-20 09:00:00', TIMESTAMP '2026-11-23 18:00:00', '반납', TIMESTAMP '2026-11-19 10:00:00', TIMESTAMP '2026-11-23 17:30:00', '캠핑에서 사용하고 정상 반납했습니다.');

INSERT INTO rental (rental_id, item_id, member_id, requested_at, rental_start_date, rental_end_date, rental_status, approved_at, returned_at, request_content)
VALUES (10, 2, 3, TIMESTAMP '2026-07-14 09:00:00', TIMESTAMP '2026-07-18 09:00:00', TIMESTAMP '2026-07-22 18:00:00', '반납', TIMESTAMP '2026-07-14 12:00:00', TIMESTAMP '2026-07-22 17:30:00', '여행 촬영을 위해 대여했고 정상 반납했습니다.');

INSERT INTO rental (rental_id, item_id, member_id, requested_at, rental_start_date, rental_end_date, rental_status, approved_at, returned_at, request_content)
VALUES (11, 4, 4, TIMESTAMP '2026-07-22 10:00:00', TIMESTAMP '2026-07-26 09:00:00', TIMESTAMP '2026-07-28 18:00:00', '반납', TIMESTAMP '2026-07-22 14:00:00', TIMESTAMP '2026-07-28 17:30:00', '행사에서 사용한 뒤 깨끗하게 반납했습니다.');

INSERT INTO rental (rental_id, item_id, member_id, requested_at, rental_start_date, rental_end_date, rental_status, approved_at, returned_at, request_content)
VALUES (12, 10, 5, TIMESTAMP '2026-10-01 11:00:00', TIMESTAMP '2026-10-06 09:00:00', TIMESTAMP '2026-10-08 18:00:00', '반납', TIMESTAMP '2026-10-01 15:00:00', TIMESTAMP '2026-10-08 17:30:00', '친구들과 즐겁게 이용하고 구성품을 확인해 반납했습니다.');

INSERT INTO rental (rental_id, item_id, member_id, requested_at, rental_start_date, rental_end_date, rental_status, request_content)
VALUES (13, 7, 2, TIMESTAMP '2026-10-10 09:00:00', TIMESTAMP '2026-10-17 09:00:00', TIMESTAMP '2026-10-20 18:00:00', '대여불가', '일정이 맞지 않아 대여가 어렵다는 안내를 받았습니다.');

INSERT INTO rental (rental_id, item_id, member_id, requested_at, rental_start_date, rental_end_date, rental_status, request_content)
VALUES (14, 9, 2, TIMESTAMP '2026-08-04 09:00:00', TIMESTAMP '2026-08-15 09:00:00', TIMESTAMP '2026-08-19 18:00:00', '취소', '일정 변경으로 신청을 취소했습니다.');


-- 8. 테스트 계정별 추가 대기 신청
INSERT INTO rental (rental_id, item_id, member_id, requested_at, rental_start_date, rental_end_date, rental_status, request_content)
VALUES (15, 1, 3, TIMESTAMP '2026-11-26 09:00:00', TIMESTAMP '2026-12-14 09:00:00', TIMESTAMP '2026-12-16 18:00:00', '대기', '주말 캠핑에 사용하고 싶어 신청합니다.');

INSERT INTO rental (rental_id, item_id, member_id, requested_at, rental_start_date, rental_end_date, rental_status, request_content)
VALUES (16, 6, 2, TIMESTAMP '2026-11-27 10:00:00', TIMESTAMP '2026-12-15 09:00:00', TIMESTAMP '2026-12-16 18:00:00', '대기', '자전거 여행 때 사용할 헬멧을 신청합니다.');

INSERT INTO rental (rental_id, item_id, member_id, requested_at, rental_start_date, rental_end_date, rental_status, request_content)
VALUES (17, 8, 3, TIMESTAMP '2026-11-29 11:00:00', TIMESTAMP '2026-12-18 09:00:00', TIMESTAMP '2026-12-19 18:00:00', '대기', '베이킹 체험을 위해 도구를 신청합니다.');

INSERT INTO rental (rental_id, item_id, member_id, requested_at, rental_start_date, rental_end_date, rental_status, request_content)
VALUES (18, 10, 4, TIMESTAMP '2026-11-30 12:00:00', TIMESTAMP '2026-12-19 09:00:00', TIMESTAMP '2026-12-22 18:00:00', '대기', '친구들과 모임에서 즐기려고 신청합니다.');

INSERT INTO rental (rental_id, item_id, member_id, requested_at, rental_start_date, rental_end_date, rental_status, request_content)
VALUES (19, 3, 5, TIMESTAMP '2026-12-02 13:00:00', TIMESTAMP '2026-12-21 09:00:00', TIMESTAMP '2026-12-22 18:00:00', '대기', '행사에서 사용할 스피커를 신청합니다.');

INSERT INTO rental (rental_id, item_id, member_id, requested_at, rental_start_date, rental_end_date, rental_status, request_content)
VALUES (20, 1, 6, TIMESTAMP '2026-12-03 14:00:00', TIMESTAMP '2026-12-23 09:00:00', TIMESTAMP '2026-12-27 18:00:00', '대기', '겨울 여행에서 사용할 텐트를 신청합니다.');


-- 9. 완료된 대여와 후기 예시
INSERT INTO review (member_id, item_id, rental_id, content, rating)
VALUES (6, 5, 8, '설명에 적힌 상태와 같았고 사용 방법도 간단했습니다.', 5);

INSERT INTO review (member_id, item_id, rental_id, content, rating)
VALUES (6, 7, 9, '충전 상태가 좋고 밝기 조절도 편해서 캠핑에서 잘 사용했습니다.', 5);

INSERT INTO review (member_id, item_id, rental_id, content, rating)
VALUES (3, 2, 10, '여행 내내 잘 사용했습니다. 사진도 선명하게 나오고 조작법도 친절하게 알려주셨어요.', 5);

INSERT INTO review (member_id, item_id, rental_id, content, rating)
VALUES (4, 4, 11, '접고 펴기 쉬워서 행사 준비에 유용했어요. 상태도 깔끔했습니다.', 5);

INSERT INTO review (member_id, item_id, rental_id, content, rating)
VALUES (5, 10, 12, '구성품이 모두 잘 정리되어 있었고 친구들과 재미있게 즐겼습니다.', 4);

-- 10. 물품 찜하기 예시
INSERT INTO favorites (member_id, item_id)
VALUES (2, 2);

INSERT INTO favorites (member_id, item_id)
VALUES (3, 1);

INSERT INTO favorites (member_id, item_id)
VALUES (3, 3);

INSERT INTO favorites (member_id, item_id)
VALUES (4, 7);

INSERT INTO favorites (member_id, item_id)
VALUES (4, 10);

INSERT INTO favorites (member_id, item_id)
VALUES (5, 5);

INSERT INTO favorites (member_id, item_id)
VALUES (6, 8);

-- 11. test3 후기 페이지 이동 예시 (반납 대여 및 후기 11건 추가)
INSERT INTO rental (rental_id, item_id, member_id, requested_at, rental_start_date, rental_end_date, rental_status, approved_at, returned_at, request_content)
VALUES
    (21, 11, 4, TIMESTAMP '2026-11-16 09:00:00', TIMESTAMP '2026-11-17 09:00:00', TIMESTAMP '2026-11-23 18:00:00', '반납', TIMESTAMP '2026-11-16 12:00:00', TIMESTAMP '2026-11-23 17:30:00', 'test3 후기 페이지 이동 예시'),
    (22, 12, 4, TIMESTAMP '2026-09-18 09:00:00', TIMESTAMP '2026-09-19 09:00:00', TIMESTAMP '2026-09-20 18:00:00', '반납', TIMESTAMP '2026-09-18 12:00:00', TIMESTAMP '2026-09-20 17:30:00', 'test3 후기 페이지 이동 예시'),
    (23, 14, 4, TIMESTAMP '2026-07-01 09:00:00', TIMESTAMP '2026-07-02 09:00:00', TIMESTAMP '2026-07-04 18:00:00', '반납', TIMESTAMP '2026-07-01 12:00:00', TIMESTAMP '2026-07-04 17:30:00', 'test3 후기 페이지 이동 예시'),
    (24, 15, 4, TIMESTAMP '2026-05-01 09:00:00', TIMESTAMP '2026-05-02 09:00:00', TIMESTAMP '2026-05-05 18:00:00', '반납', TIMESTAMP '2026-05-01 12:00:00', TIMESTAMP '2026-05-05 17:30:00', 'test3 후기 페이지 이동 예시'),
    (25, 16, 4, TIMESTAMP '2026-11-23 09:00:00', TIMESTAMP '2026-11-24 09:00:00', TIMESTAMP '2026-11-28 18:00:00', '반납', TIMESTAMP '2026-11-23 12:00:00', TIMESTAMP '2026-11-28 17:30:00', 'test3 후기 페이지 이동 예시'),
    (26, 17, 4, TIMESTAMP '2026-09-23 09:00:00', TIMESTAMP '2026-09-24 09:00:00', TIMESTAMP '2026-09-30 18:00:00', '반납', TIMESTAMP '2026-09-23 12:00:00', TIMESTAMP '2026-09-30 17:30:00', 'test3 후기 페이지 이동 예시'),
    (27, 19, 4, TIMESTAMP '2026-08-13 09:00:00', TIMESTAMP '2026-08-14 09:00:00', TIMESTAMP '2026-08-15 18:00:00', '반납', TIMESTAMP '2026-08-13 12:00:00', TIMESTAMP '2026-08-15 17:30:00', 'test3 후기 페이지 이동 예시'),
    (28, 20, 4, TIMESTAMP '2026-04-27 09:00:00', TIMESTAMP '2026-04-28 09:00:00', TIMESTAMP '2026-04-30 18:00:00', '반납', TIMESTAMP '2026-04-27 12:00:00', TIMESTAMP '2026-04-30 17:30:00', 'test3 후기 페이지 이동 예시'),
    (29, 21, 4, TIMESTAMP '2026-11-18 09:00:00', TIMESTAMP '2026-11-19 09:00:00', TIMESTAMP '2026-11-22 18:00:00', '반납', TIMESTAMP '2026-11-18 12:00:00', TIMESTAMP '2026-11-22 17:30:00', 'test3 후기 페이지 이동 예시'),
    (30, 22, 4, TIMESTAMP '2026-09-28 09:00:00', TIMESTAMP '2026-09-29 09:00:00', TIMESTAMP '2026-10-03 18:00:00', '반납', TIMESTAMP '2026-09-28 12:00:00', TIMESTAMP '2026-10-03 17:30:00', 'test3 후기 페이지 이동 예시'),
    (31, 24, 4, TIMESTAMP '2026-07-23 09:00:00', TIMESTAMP '2026-07-24 09:00:00', TIMESTAMP '2026-07-30 18:00:00', '반납', TIMESTAMP '2026-07-23 12:00:00', TIMESTAMP '2026-07-30 17:30:00', 'test3 후기 페이지 이동 예시');

INSERT INTO review (member_id, item_id, rental_id, content, rating)
VALUES
    (4, 11, 21, '넓어서 가족끼리 편하게 사용했어요.', 5),
    (4, 12, 22, '구성품이 빠짐없이 들어 있었어요.', 5),
    (4, 14, 23, '불 조절이 쉬웠고 상태도 좋았어요.', 5),
    (4, 15, 24, '음료를 넉넉히 담기 좋았어요.', 4),
    (4, 16, 25, '짐을 한 번에 옮길 수 있어 편했어요.', 5),
    (4, 17, 26, '등산할 때 짐이 잘 정리됐어요.', 4),
    (4, 19, 27, '야외 활동을 기록하기 좋았어요.', 5),
    (4, 20, 28, '높이 조절이 쉽고 흔들림이 적었어요.', 5),
    (4, 21, 29, '화면 상태가 깔끔하고 충전도 잘 됐어요.', 4),
    (4, 22, 30, '외출하는 동안 충전 걱정을 덜었어요.', 5),
    (4, 24, 31, '손님이 왔을 때 편하게 사용했어요.', 4);

-- 12. test3 찜 목록 페이지 이동 예시 (기존 예시 물품 10개 추가)
INSERT INTO favorites (member_id, item_id)
VALUES (4, 11),
       (4, 12),
       (4, 14),
       (4, 15),
       (4, 16),
       (4, 17),
       (4, 19),
       (4, 20),
       (4, 21),
       (4, 22);

-- 13. test1, test2, test4, test5의 후기 예시 (계정별 총 12건)
INSERT INTO rental (rental_id, item_id, member_id, requested_at, rental_start_date, rental_end_date, rental_status, approved_at, returned_at, request_content)
VALUES
    -- test1
    (32, 12, 2, TIMESTAMP '2026-11-24 09:00:00', TIMESTAMP '2026-11-25 09:00:00', TIMESTAMP '2026-11-28 18:00:00', '반납', TIMESTAMP '2026-11-24 12:00:00', TIMESTAMP '2026-11-28 17:30:00', '이용을 마치고 반납했습니다.'),
    (33, 18, 2, TIMESTAMP '2026-10-07 09:00:00', TIMESTAMP '2026-10-08 09:00:00', TIMESTAMP '2026-10-12 18:00:00', '반납', TIMESTAMP '2026-10-07 12:00:00', TIMESTAMP '2026-10-12 17:30:00', '이용을 마치고 반납했습니다.'),
    (34, 24, 2, TIMESTAMP '2026-08-13 09:00:00', TIMESTAMP '2026-08-14 09:00:00', TIMESTAMP '2026-08-20 18:00:00', '반납', TIMESTAMP '2026-08-13 12:00:00', TIMESTAMP '2026-08-20 17:30:00', '이용을 마치고 반납했습니다.'),
    (35, 30, 2, TIMESTAMP '2026-04-12 09:00:00', TIMESTAMP '2026-04-13 09:00:00', TIMESTAMP '2026-04-14 18:00:00', '반납', TIMESTAMP '2026-04-12 12:00:00', TIMESTAMP '2026-04-14 17:30:00', '이용을 마치고 반납했습니다.'),
    (36, 37, 2, TIMESTAMP '2026-11-19 09:00:00', TIMESTAMP '2026-11-20 09:00:00', TIMESTAMP '2026-11-22 18:00:00', '반납', TIMESTAMP '2026-11-19 12:00:00', TIMESTAMP '2026-11-22 17:30:00', '이용을 마치고 반납했습니다.'),
    (37, 44, 2, TIMESTAMP '2026-09-29 09:00:00', TIMESTAMP '2026-09-30 09:00:00', TIMESTAMP '2026-10-03 18:00:00', '반납', TIMESTAMP '2026-09-29 12:00:00', TIMESTAMP '2026-10-03 17:30:00', '이용을 마치고 반납했습니다.'),
    (38, 13, 2, TIMESTAMP '2026-08-08 09:00:00', TIMESTAMP '2026-08-09 09:00:00', TIMESTAMP '2026-08-13 18:00:00', '반납', TIMESTAMP '2026-08-08 12:00:00', TIMESTAMP '2026-08-13 17:30:00', '이용을 마치고 반납했습니다.'),
    (39, 19, 2, TIMESTAMP '2026-04-07 09:00:00', TIMESTAMP '2026-04-08 09:00:00', TIMESTAMP '2026-04-14 18:00:00', '반납', TIMESTAMP '2026-04-07 12:00:00', TIMESTAMP '2026-04-14 17:30:00', '이용을 마치고 반납했습니다.'),
    (40, 25, 2, TIMESTAMP '2026-11-23 09:00:00', TIMESTAMP '2026-11-24 09:00:00', TIMESTAMP '2026-11-25 18:00:00', '반납', TIMESTAMP '2026-11-23 12:00:00', TIMESTAMP '2026-11-25 17:30:00', '이용을 마치고 반납했습니다.'),
    (41, 32, 2, TIMESTAMP '2026-09-21 09:00:00', TIMESTAMP '2026-09-22 09:00:00', TIMESTAMP '2026-09-24 18:00:00', '반납', TIMESTAMP '2026-09-21 12:00:00', TIMESTAMP '2026-09-24 17:30:00', '이용을 마치고 반납했습니다.'),
    (42, 38, 2, TIMESTAMP '2026-07-14 09:00:00', TIMESTAMP '2026-07-15 09:00:00', TIMESTAMP '2026-07-18 18:00:00', '반납', TIMESTAMP '2026-07-14 12:00:00', TIMESTAMP '2026-07-18 17:30:00', '이용을 마치고 반납했습니다.'),
    (43, 45, 2, TIMESTAMP '2026-04-19 09:00:00', TIMESTAMP '2026-04-20 09:00:00', TIMESTAMP '2026-04-24 18:00:00', '반납', TIMESTAMP '2026-04-19 12:00:00', TIMESTAMP '2026-04-24 17:30:00', '이용을 마치고 반납했습니다.'),
    -- test2
    (44, 13, 3, TIMESTAMP '2026-11-27 09:00:00', TIMESTAMP '2026-11-28 09:00:00', TIMESTAMP '2026-12-02 18:00:00', '반납', TIMESTAMP '2026-11-27 12:00:00', TIMESTAMP '2026-12-02 17:30:00', '이용을 마치고 반납했습니다.'),
    (45, 19, 3, TIMESTAMP '2026-10-18 09:00:00', TIMESTAMP '2026-10-19 09:00:00', TIMESTAMP '2026-10-25 18:00:00', '반납', TIMESTAMP '2026-10-18 12:00:00', TIMESTAMP '2026-10-25 17:30:00', '이용을 마치고 반납했습니다.'),
    (46, 25, 3, TIMESTAMP '2026-07-03 09:00:00', TIMESTAMP '2026-07-04 09:00:00', TIMESTAMP '2026-07-05 18:00:00', '반납', TIMESTAMP '2026-07-03 12:00:00', TIMESTAMP '2026-07-05 17:30:00', '이용을 마치고 반납했습니다.'),
    (47, 31, 3, TIMESTAMP '2026-05-22 09:00:00', TIMESTAMP '2026-05-23 09:00:00', TIMESTAMP '2026-05-25 18:00:00', '반납', TIMESTAMP '2026-05-22 12:00:00', TIMESTAMP '2026-05-25 17:30:00', '이용을 마치고 반납했습니다.'),
    (48, 39, 3, TIMESTAMP '2026-11-25 09:00:00', TIMESTAMP '2026-11-26 09:00:00', TIMESTAMP '2026-11-29 18:00:00', '반납', TIMESTAMP '2026-11-25 12:00:00', TIMESTAMP '2026-11-29 17:30:00', '이용을 마치고 반납했습니다.'),
    (49, 45, 3, TIMESTAMP '2026-10-10 09:00:00', TIMESTAMP '2026-10-11 09:00:00', TIMESTAMP '2026-10-15 18:00:00', '반납', TIMESTAMP '2026-10-10 12:00:00', TIMESTAMP '2026-10-15 17:30:00', '이용을 마치고 반납했습니다.'),
    (50, 14, 3, TIMESTAMP '2026-07-04 09:00:00', TIMESTAMP '2026-07-05 09:00:00', TIMESTAMP '2026-07-11 18:00:00', '반납', TIMESTAMP '2026-07-04 12:00:00', TIMESTAMP '2026-07-11 17:30:00', '이용을 마치고 반납했습니다.'),
    (51, 20, 3, TIMESTAMP '2026-05-17 09:00:00', TIMESTAMP '2026-05-18 09:00:00', TIMESTAMP '2026-05-19 18:00:00', '반납', TIMESTAMP '2026-05-17 12:00:00', TIMESTAMP '2026-05-19 17:30:00', '이용을 마치고 반납했습니다.'),
    (52, 26, 3, TIMESTAMP '2026-11-26 09:00:00', TIMESTAMP '2026-11-27 09:00:00', TIMESTAMP '2026-11-29 18:00:00', '반납', TIMESTAMP '2026-11-26 12:00:00', TIMESTAMP '2026-11-29 17:30:00', '이용을 마치고 반납했습니다.'),
    (53, 33, 3, TIMESTAMP '2026-10-02 09:00:00', TIMESTAMP '2026-10-03 09:00:00', TIMESTAMP '2026-10-06 18:00:00', '반납', TIMESTAMP '2026-10-02 12:00:00', TIMESTAMP '2026-10-06 17:30:00', '이용을 마치고 반납했습니다.'),
    (54, 40, 3, TIMESTAMP '2026-08-09 09:00:00', TIMESTAMP '2026-08-10 09:00:00', TIMESTAMP '2026-08-14 18:00:00', '반납', TIMESTAMP '2026-08-09 12:00:00', TIMESTAMP '2026-08-14 17:30:00', '이용을 마치고 반납했습니다.'),
    -- test4
    (55, 13, 5, TIMESTAMP '2026-11-20 09:00:00', TIMESTAMP '2026-11-21 09:00:00', TIMESTAMP '2026-11-22 18:00:00', '반납', TIMESTAMP '2026-11-20 12:00:00', TIMESTAMP '2026-11-22 17:30:00', '이용을 마치고 반납했습니다.'),
    (56, 21, 5, TIMESTAMP '2026-10-25 09:00:00', TIMESTAMP '2026-10-26 09:00:00', TIMESTAMP '2026-10-28 18:00:00', '반납', TIMESTAMP '2026-10-25 12:00:00', TIMESTAMP '2026-10-28 17:30:00', '이용을 마치고 반납했습니다.'),
    (57, 27, 5, TIMESTAMP '2026-07-22 09:00:00', TIMESTAMP '2026-07-23 09:00:00', TIMESTAMP '2026-07-26 18:00:00', '반납', TIMESTAMP '2026-07-22 12:00:00', TIMESTAMP '2026-07-26 17:30:00', '이용을 마치고 반납했습니다.'),
    (58, 32, 5, TIMESTAMP '2026-05-08 09:00:00', TIMESTAMP '2026-05-09 09:00:00', TIMESTAMP '2026-05-13 18:00:00', '반납', TIMESTAMP '2026-05-08 12:00:00', TIMESTAMP '2026-05-13 17:30:00', '이용을 마치고 반납했습니다.'),
    (59, 40, 5, TIMESTAMP '2026-11-21 09:00:00', TIMESTAMP '2026-11-22 09:00:00', TIMESTAMP '2026-11-28 18:00:00', '반납', TIMESTAMP '2026-11-21 12:00:00', TIMESTAMP '2026-11-28 17:30:00', '이용을 마치고 반납했습니다.'),
    (60, 47, 5, TIMESTAMP '2026-10-17 09:00:00', TIMESTAMP '2026-10-18 09:00:00', TIMESTAMP '2026-10-19 18:00:00', '반납', TIMESTAMP '2026-10-17 12:00:00', TIMESTAMP '2026-10-19 17:30:00', '이용을 마치고 반납했습니다.'),
    (61, 15, 5, TIMESTAMP '2026-07-14 09:00:00', TIMESTAMP '2026-07-15 09:00:00', TIMESTAMP '2026-07-17 18:00:00', '반납', TIMESTAMP '2026-07-14 12:00:00', TIMESTAMP '2026-07-17 17:30:00', '이용을 마치고 반납했습니다.'),
    (62, 22, 5, TIMESTAMP '2026-05-06 09:00:00', TIMESTAMP '2026-05-07 09:00:00', TIMESTAMP '2026-05-10 18:00:00', '반납', TIMESTAMP '2026-05-06 12:00:00', TIMESTAMP '2026-05-10 17:30:00', '이용을 마치고 반납했습니다.'),
    (63, 28, 5, TIMESTAMP '2026-11-25 09:00:00', TIMESTAMP '2026-11-26 09:00:00', TIMESTAMP '2026-11-30 18:00:00', '반납', TIMESTAMP '2026-11-25 12:00:00', TIMESTAMP '2026-11-30 17:30:00', '이용을 마치고 반납했습니다.'),
    (64, 33, 5, TIMESTAMP '2026-10-06 09:00:00', TIMESTAMP '2026-10-07 09:00:00', TIMESTAMP '2026-10-13 18:00:00', '반납', TIMESTAMP '2026-10-06 12:00:00', TIMESTAMP '2026-10-13 17:30:00', '이용을 마치고 반납했습니다.'),
    (65, 41, 5, TIMESTAMP '2026-06-22 09:00:00', TIMESTAMP '2026-06-23 09:00:00', TIMESTAMP '2026-06-24 18:00:00', '반납', TIMESTAMP '2026-06-22 12:00:00', TIMESTAMP '2026-06-24 17:30:00', '이용을 마치고 반납했습니다.'),
    -- test5
    (66, 14, 6, TIMESTAMP '2026-11-16 09:00:00', TIMESTAMP '2026-11-17 09:00:00', TIMESTAMP '2026-11-19 18:00:00', '반납', TIMESTAMP '2026-11-16 12:00:00', TIMESTAMP '2026-11-19 17:30:00', '이용을 마치고 반납했습니다.'),
    (67, 22, 6, TIMESTAMP '2026-09-21 09:00:00', TIMESTAMP '2026-09-22 09:00:00', TIMESTAMP '2026-09-25 18:00:00', '반납', TIMESTAMP '2026-09-21 12:00:00', TIMESTAMP '2026-09-25 17:30:00', '이용을 마치고 반납했습니다.'),
    (68, 28, 6, TIMESTAMP '2026-08-07 09:00:00', TIMESTAMP '2026-08-08 09:00:00', TIMESTAMP '2026-08-12 18:00:00', '반납', TIMESTAMP '2026-08-07 12:00:00', TIMESTAMP '2026-08-12 17:30:00', '이용을 마치고 반납했습니다.'),
    (69, 34, 6, TIMESTAMP '2026-04-27 09:00:00', TIMESTAMP '2026-04-28 09:00:00', TIMESTAMP '2026-05-04 18:00:00', '반납', TIMESTAMP '2026-04-27 12:00:00', TIMESTAMP '2026-05-04 17:30:00', '이용을 마치고 반납했습니다.'),
    (70, 41, 6, TIMESTAMP '2026-11-17 09:00:00', TIMESTAMP '2026-11-18 09:00:00', TIMESTAMP '2026-11-19 18:00:00', '반납', TIMESTAMP '2026-11-17 12:00:00', TIMESTAMP '2026-11-19 17:30:00', '이용을 마치고 반납했습니다.'),
    (71, 48, 6, TIMESTAMP '2026-10-21 09:00:00', TIMESTAMP '2026-10-22 09:00:00', TIMESTAMP '2026-10-24 18:00:00', '반납', TIMESTAMP '2026-10-21 12:00:00', TIMESTAMP '2026-10-24 17:30:00', '이용을 마치고 반납했습니다.'),
    (72, 16, 6, TIMESTAMP '2026-07-30 09:00:00', TIMESTAMP '2026-07-31 09:00:00', TIMESTAMP '2026-08-03 18:00:00', '반납', TIMESTAMP '2026-07-30 12:00:00', TIMESTAMP '2026-08-03 17:30:00', '이용을 마치고 반납했습니다.'),
    (73, 23, 6, TIMESTAMP '2026-04-22 09:00:00', TIMESTAMP '2026-04-23 09:00:00', TIMESTAMP '2026-04-27 18:00:00', '반납', TIMESTAMP '2026-04-22 12:00:00', TIMESTAMP '2026-04-27 17:30:00', '이용을 마치고 반납했습니다.'),
    (74, 29, 6, TIMESTAMP '2026-11-21 09:00:00', TIMESTAMP '2026-11-22 09:00:00', TIMESTAMP '2026-11-28 18:00:00', '반납', TIMESTAMP '2026-11-21 12:00:00', TIMESTAMP '2026-11-28 17:30:00', '이용을 마치고 반납했습니다.'),
    (75, 36, 6, TIMESTAMP '2026-10-13 09:00:00', TIMESTAMP '2026-10-14 09:00:00', TIMESTAMP '2026-10-15 18:00:00', '반납', TIMESTAMP '2026-10-13 12:00:00', TIMESTAMP '2026-10-15 17:30:00', '이용을 마치고 반납했습니다.');

INSERT INTO review (member_id, item_id, rental_id, content, rating)
VALUES
    -- test1
    (2, 12, 32, '상태가 깔끔하고 받아서 바로 사용할 수 있었어요.', 5),
    (2, 18, 33, '구성품이 잘 정리되어 있어서 쓰기 편했어요.', 4),
    (2, 24, 34, '설명에 나온 그대로였고 사용 중 불편함이 없었어요.', 5),
    (2, 30, 35, '빌리는 동안 잘 사용했어요. 다음에 필요하면 또 빌리고 싶어요.', 4),
    (2, 37, 36, '상태가 좋았고 짧게 사용하기에 적당했어요.', 5),
    (2, 44, 37, '받을 때 사용 방법을 알려주셔서 어렵지 않았어요.', 5),
    (2, 13, 38, '필요한 기간에 맞춰 쓸 수 있어서 좋았어요.', 4),
    (2, 19, 39, '사진과 실제 상태가 같았고 반납도 수월했어요.', 5),
    (2, 25, 40, '사용감은 조금 있었지만 기능에는 문제가 없었어요.', 3),
    (2, 32, 41, '포장이 잘 되어 있어서 이동할 때 편했어요.', 4),
    (2, 38, 42, '설명서를 보고 쉽게 사용할 수 있었어요.', 5),
    (2, 45, 43, '사용 전에 확인할 부분을 잘 안내해 주셨어요.', 4),
    -- test2
    (3, 13, 44, '빌리는 동안 잘 사용했어요. 다음에 필요하면 또 빌리고 싶어요.', 4),
    (3, 19, 45, '상태가 좋았고 짧게 사용하기에 적당했어요.', 5),
    (3, 25, 46, '받을 때 사용 방법을 알려주셔서 어렵지 않았어요.', 4),
    (3, 31, 47, '필요한 기간에 맞춰 쓸 수 있어서 좋았어요.', 5),
    (3, 39, 48, '사진과 실제 상태가 같았고 반납도 수월했어요.', 5),
    (3, 45, 49, '사용감은 조금 있었지만 기능에는 문제가 없었어요.', 4),
    (3, 14, 50, '포장이 잘 되어 있어서 이동할 때 편했어요.', 5),
    (3, 20, 51, '설명서를 보고 쉽게 사용할 수 있었어요.', 3),
    (3, 26, 52, '사용 전에 확인할 부분을 잘 안내해 주셨어요.', 4),
    (3, 33, 53, '상태가 깔끔하고 받아서 바로 사용할 수 있었어요.', 5),
    (3, 40, 54, '구성품이 잘 정리되어 있어서 쓰기 편했어요.', 4),
    -- test4
    (5, 13, 55, '필요한 기간에 맞춰 쓸 수 있어서 좋았어요.', 5),
    (5, 21, 56, '사진과 실제 상태가 같았고 반납도 수월했어요.', 4),
    (5, 27, 57, '사용감은 조금 있었지만 기능에는 문제가 없었어요.', 5),
    (5, 32, 58, '포장이 잘 되어 있어서 이동할 때 편했어요.', 5),
    (5, 40, 59, '설명서를 보고 쉽게 사용할 수 있었어요.', 4),
    (5, 47, 60, '사용 전에 확인할 부분을 잘 안내해 주셨어요.', 5),
    (5, 15, 61, '상태가 깔끔하고 받아서 바로 사용할 수 있었어요.', 3),
    (5, 22, 62, '구성품이 잘 정리되어 있어서 쓰기 편했어요.', 4),
    (5, 28, 63, '설명에 나온 그대로였고 사용 중 불편함이 없었어요.', 5),
    (5, 33, 64, '빌리는 동안 잘 사용했어요. 다음에 필요하면 또 빌리고 싶어요.', 4),
    (5, 41, 65, '상태가 좋았고 짧게 사용하기에 적당했어요.', 5),
    -- test5
    (6, 14, 66, '포장이 잘 되어 있어서 이동할 때 편했어요.', 4),
    (6, 22, 67, '설명서를 보고 쉽게 사용할 수 있었어요.', 5),
    (6, 28, 68, '사용 전에 확인할 부분을 잘 안내해 주셨어요.', 5),
    (6, 34, 69, '상태가 깔끔하고 받아서 바로 사용할 수 있었어요.', 4),
    (6, 41, 70, '구성품이 잘 정리되어 있어서 쓰기 편했어요.', 5),
    (6, 48, 71, '설명에 나온 그대로였고 사용 중 불편함이 없었어요.', 3),
    (6, 16, 72, '빌리는 동안 잘 사용했어요. 다음에 필요하면 또 빌리고 싶어요.', 4),
    (6, 23, 73, '상태가 좋았고 짧게 사용하기에 적당했어요.', 5),
    (6, 29, 74, '받을 때 사용 방법을 알려주셔서 어렵지 않았어요.', 4),
    (6, 36, 75, '필요한 기간에 맞춰 쓸 수 있어서 좋았어요.', 5);

-- 14. test1, test2, test4, test5의 찜 목록 예시 (계정별 총 12개)
INSERT INTO favorites (member_id, item_id)
VALUES
    -- test1
    (2, 12),
    (2, 18),
    (2, 24),
    (2, 30),
    (2, 37),
    (2, 44),
    (2, 13),
    (2, 19),
    (2, 25),
    (2, 32),
    (2, 38),
    -- test2
    (3, 13),
    (3, 19),
    (3, 25),
    (3, 31),
    (3, 39),
    (3, 45),
    (3, 14),
    (3, 20),
    (3, 26),
    (3, 33),
    -- test4
    (5, 13),
    (5, 21),
    (5, 27),
    (5, 32),
    (5, 40),
    (5, 47),
    (5, 15),
    (5, 22),
    (5, 28),
    (5, 33),
    (5, 41),
    -- test5
    (6, 14),
    (6, 22),
    (6, 28),
    (6, 34),
    (6, 41),
    (6, 48),
    (6, 16),
    (6, 23),
    (6, 29),
    (6, 36),
    (6, 42);

-- 15. 물품 후기 분포 확인용 계정 25개 (test6~test30, 기존 예시 계정과 동일한 비밀번호)
INSERT INTO member (id, username, password_hash, name, email, joined_at, member_role)
VALUES
    (7, 'test6', '$2a$10$CP/UAsL73DlaI/dAp1W96OYT4xgGVfPWPAdDW0OaSls/O0/cA5OR.', '김도윤', 'test6-rental@example.com', TIMESTAMP '2026-01-01 09:00:00', 'MEMBER'),
    (8, 'test7', '$2a$10$CP/UAsL73DlaI/dAp1W96OYT4xgGVfPWPAdDW0OaSls/O0/cA5OR.', '이서윤', 'test7-rental@example.com', TIMESTAMP '2026-01-01 09:00:00', 'MEMBER'),
    (9, 'test8', '$2a$10$CP/UAsL73DlaI/dAp1W96OYT4xgGVfPWPAdDW0OaSls/O0/cA5OR.', '박지민', 'test8-rental@example.com', TIMESTAMP '2026-01-01 09:00:00', 'MEMBER'),
    (10, 'test9', '$2a$10$CP/UAsL73DlaI/dAp1W96OYT4xgGVfPWPAdDW0OaSls/O0/cA5OR.', '최민서', 'test9-rental@example.com', TIMESTAMP '2026-01-01 09:00:00', 'MEMBER'),
    (11, 'test10', '$2a$10$CP/UAsL73DlaI/dAp1W96OYT4xgGVfPWPAdDW0OaSls/O0/cA5OR.', '정하준', 'test10-rental@example.com', TIMESTAMP '2026-01-01 09:00:00', 'MEMBER'),
    (12, 'test11', '$2a$10$CP/UAsL73DlaI/dAp1W96OYT4xgGVfPWPAdDW0OaSls/O0/cA5OR.', '윤지우', 'test11-rental@example.com', TIMESTAMP '2026-01-01 09:00:00', 'MEMBER'),
    (13, 'test12', '$2a$10$CP/UAsL73DlaI/dAp1W96OYT4xgGVfPWPAdDW0OaSls/O0/cA5OR.', '한서진', 'test12-rental@example.com', TIMESTAMP '2026-01-01 09:00:00', 'MEMBER'),
    (14, 'test13', '$2a$10$CP/UAsL73DlaI/dAp1W96OYT4xgGVfPWPAdDW0OaSls/O0/cA5OR.', '강예린', 'test13-rental@example.com', TIMESTAMP '2026-01-01 09:00:00', 'MEMBER'),
    (15, 'test14', '$2a$10$CP/UAsL73DlaI/dAp1W96OYT4xgGVfPWPAdDW0OaSls/O0/cA5OR.', '조현우', 'test14-rental@example.com', TIMESTAMP '2026-01-01 09:00:00', 'MEMBER'),
    (16, 'test15', '$2a$10$CP/UAsL73DlaI/dAp1W96OYT4xgGVfPWPAdDW0OaSls/O0/cA5OR.', '장수현', 'test15-rental@example.com', TIMESTAMP '2026-01-01 09:00:00', 'MEMBER'),
    (17, 'test16', '$2a$10$CP/UAsL73DlaI/dAp1W96OYT4xgGVfPWPAdDW0OaSls/O0/cA5OR.', '임다은', 'test16-rental@example.com', TIMESTAMP '2026-01-01 09:00:00', 'MEMBER'),
    (18, 'test17', '$2a$10$CP/UAsL73DlaI/dAp1W96OYT4xgGVfPWPAdDW0OaSls/O0/cA5OR.', '오세진', 'test17-rental@example.com', TIMESTAMP '2026-01-01 09:00:00', 'MEMBER'),
    (19, 'test18', '$2a$10$CP/UAsL73DlaI/dAp1W96OYT4xgGVfPWPAdDW0OaSls/O0/cA5OR.', '신유나', 'test18-rental@example.com', TIMESTAMP '2026-01-01 09:00:00', 'MEMBER'),
    (20, 'test19', '$2a$10$CP/UAsL73DlaI/dAp1W96OYT4xgGVfPWPAdDW0OaSls/O0/cA5OR.', '권태현', 'test19-rental@example.com', TIMESTAMP '2026-01-01 09:00:00', 'MEMBER'),
    (21, 'test20', '$2a$10$CP/UAsL73DlaI/dAp1W96OYT4xgGVfPWPAdDW0OaSls/O0/cA5OR.', '황지안', 'test20-rental@example.com', TIMESTAMP '2026-01-01 09:00:00', 'MEMBER'),
    (22, 'test21', '$2a$10$CP/UAsL73DlaI/dAp1W96OYT4xgGVfPWPAdDW0OaSls/O0/cA5OR.', '서민재', 'test21-rental@example.com', TIMESTAMP '2026-01-01 09:00:00', 'MEMBER'),
    (23, 'test22', '$2a$10$CP/UAsL73DlaI/dAp1W96OYT4xgGVfPWPAdDW0OaSls/O0/cA5OR.', '안채원', 'test22-rental@example.com', TIMESTAMP '2026-01-01 09:00:00', 'MEMBER'),
    (24, 'test23', '$2a$10$CP/UAsL73DlaI/dAp1W96OYT4xgGVfPWPAdDW0OaSls/O0/cA5OR.', '송시우', 'test23-rental@example.com', TIMESTAMP '2026-01-01 09:00:00', 'MEMBER'),
    (25, 'test24', '$2a$10$CP/UAsL73DlaI/dAp1W96OYT4xgGVfPWPAdDW0OaSls/O0/cA5OR.', '홍나연', 'test24-rental@example.com', TIMESTAMP '2026-01-01 09:00:00', 'MEMBER'),
    (26, 'test25', '$2a$10$CP/UAsL73DlaI/dAp1W96OYT4xgGVfPWPAdDW0OaSls/O0/cA5OR.', '전준혁', 'test25-rental@example.com', TIMESTAMP '2026-01-01 09:00:00', 'MEMBER'),
    (27, 'test26', '$2a$10$CP/UAsL73DlaI/dAp1W96OYT4xgGVfPWPAdDW0OaSls/O0/cA5OR.', '고하은', 'test26-rental@example.com', TIMESTAMP '2026-01-01 09:00:00', 'MEMBER'),
    (28, 'test27', '$2a$10$CP/UAsL73DlaI/dAp1W96OYT4xgGVfPWPAdDW0OaSls/O0/cA5OR.', '문도현', 'test27-rental@example.com', TIMESTAMP '2026-01-01 09:00:00', 'MEMBER'),
    (29, 'test28', '$2a$10$CP/UAsL73DlaI/dAp1W96OYT4xgGVfPWPAdDW0OaSls/O0/cA5OR.', '양수빈', 'test28-rental@example.com', TIMESTAMP '2026-01-01 09:00:00', 'MEMBER'),
    (30, 'test29', '$2a$10$CP/UAsL73DlaI/dAp1W96OYT4xgGVfPWPAdDW0OaSls/O0/cA5OR.', '백태연', 'test29-rental@example.com', TIMESTAMP '2026-01-01 09:00:00', 'MEMBER'),
    (31, 'test30', '$2a$10$CP/UAsL73DlaI/dAp1W96OYT4xgGVfPWPAdDW0OaSls/O0/cA5OR.', '유시온', 'test30-rental@example.com', TIMESTAMP '2026-01-01 09:00:00', 'MEMBER');

-- 16. 후기 예시와 연결할 반납 완료 대여 160건
INSERT INTO rental (rental_id, item_id, member_id, requested_at, rental_start_date, rental_end_date, rental_status, approved_at, returned_at, request_content)
VALUES
    -- test6
    (76, 24, 7, TIMESTAMP '2026-05-16 09:00:00', TIMESTAMP '2026-05-17 09:00:00', TIMESTAMP '2026-05-19 18:00:00', '반납', TIMESTAMP '2026-05-16 12:00:00', TIMESTAMP '2026-05-19 17:30:00', '필요한 기간 동안 물품을 빌리고 싶어요.'),
    (77, 50, 7, TIMESTAMP '2026-11-21 09:00:00', TIMESTAMP '2026-11-22 09:00:00', TIMESTAMP '2026-11-26 18:00:00', '반납', TIMESTAMP '2026-11-21 12:00:00', TIMESTAMP '2026-11-26 17:30:00', '필요한 기간 동안 물품을 빌리고 싶어요.'),
    (78, 75, 7, TIMESTAMP '2026-09-29 09:00:00', TIMESTAMP '2026-09-30 09:00:00', TIMESTAMP '2026-10-01 18:00:00', '반납', TIMESTAMP '2026-09-29 12:00:00', TIMESTAMP '2026-10-01 17:30:00', '필요한 기간 동안 물품을 빌리고 싶어요.'),
    -- test7
    (79, 96, 8, TIMESTAMP '2026-11-17 09:00:00', TIMESTAMP '2026-11-18 09:00:00', TIMESTAMP '2026-11-24 18:00:00', '반납', TIMESTAMP '2026-11-17 12:00:00', TIMESTAMP '2026-11-24 17:30:00', '필요한 기간 동안 물품을 빌리고 싶어요.'),
    (80, 11, 8, TIMESTAMP '2026-10-11 09:00:00', TIMESTAMP '2026-10-12 09:00:00', TIMESTAMP '2026-10-14 18:00:00', '반납', TIMESTAMP '2026-10-11 12:00:00', TIMESTAMP '2026-10-14 17:30:00', '필요한 기간 동안 물품을 빌리고 싶어요.'),
    (81, 65, 8, TIMESTAMP '2026-08-17 09:00:00', TIMESTAMP '2026-08-18 09:00:00', TIMESTAMP '2026-08-22 18:00:00', '반납', TIMESTAMP '2026-08-17 12:00:00', TIMESTAMP '2026-08-22 17:30:00', '필요한 기간 동안 물품을 빌리고 싶어요.'),
    -- test8
    (82, 94, 9, TIMESTAMP '2026-10-08 09:00:00', TIMESTAMP '2026-10-09 09:00:00', TIMESTAMP '2026-10-12 18:00:00', '반납', TIMESTAMP '2026-10-08 12:00:00', TIMESTAMP '2026-10-12 17:30:00', '필요한 기간 동안 물품을 빌리고 싶어요.'),
    (83, 48, 9, TIMESTAMP '2026-07-11 09:00:00', TIMESTAMP '2026-07-12 09:00:00', TIMESTAMP '2026-07-18 18:00:00', '반납', TIMESTAMP '2026-07-11 12:00:00', TIMESTAMP '2026-07-18 17:30:00', '필요한 기간 동안 물품을 빌리고 싶어요.'),
    (84, 51, 9, TIMESTAMP '2026-05-12 09:00:00', TIMESTAMP '2026-05-13 09:00:00', TIMESTAMP '2026-05-15 18:00:00', '반납', TIMESTAMP '2026-05-12 12:00:00', TIMESTAMP '2026-05-15 17:30:00', '필요한 기간 동안 물품을 빌리고 싶어요.'),
    -- test9
    (85, 33, 10, TIMESTAMP '2026-08-13 09:00:00', TIMESTAMP '2026-08-14 09:00:00', TIMESTAMP '2026-08-15 18:00:00', '반납', TIMESTAMP '2026-08-13 12:00:00', TIMESTAMP '2026-08-15 17:30:00', '필요한 기간 동안 물품을 빌리고 싶어요.'),
    (86, 46, 10, TIMESTAMP '2026-05-11 09:00:00', TIMESTAMP '2026-05-12 09:00:00', TIMESTAMP '2026-05-15 18:00:00', '반납', TIMESTAMP '2026-05-11 12:00:00', TIMESTAMP '2026-05-15 17:30:00', '필요한 기간 동안 물품을 빌리고 싶어요.'),
    (87, 8, 10, TIMESTAMP '2026-11-25 09:00:00', TIMESTAMP '2026-11-26 09:00:00', TIMESTAMP '2026-12-02 18:00:00', '반납', TIMESTAMP '2026-11-25 12:00:00', TIMESTAMP '2026-12-02 17:30:00', '필요한 기간 동안 물품을 빌리고 싶어요.'),
    -- test10
    (88, 49, 11, TIMESTAMP '2026-04-17 09:00:00', TIMESTAMP '2026-04-18 09:00:00', TIMESTAMP '2026-04-22 18:00:00', '반납', TIMESTAMP '2026-04-17 12:00:00', TIMESTAMP '2026-04-22 17:30:00', '필요한 기간 동안 물품을 빌리고 싶어요.'),
    (89, 27, 11, TIMESTAMP '2026-11-24 09:00:00', TIMESTAMP '2026-11-25 09:00:00', TIMESTAMP '2026-11-26 18:00:00', '반납', TIMESTAMP '2026-11-24 12:00:00', TIMESTAMP '2026-11-26 17:30:00', '필요한 기간 동안 물품을 빌리고 싶어요.'),
    (90, 85, 11, TIMESTAMP '2026-09-29 09:00:00', TIMESTAMP '2026-09-30 09:00:00', TIMESTAMP '2026-10-03 18:00:00', '반납', TIMESTAMP '2026-09-29 12:00:00', TIMESTAMP '2026-10-03 17:30:00', '필요한 기간 동안 물품을 빌리고 싶어요.'),
    -- test11
    (91, 16, 12, TIMESTAMP '2026-11-17 09:00:00', TIMESTAMP '2026-11-18 09:00:00', TIMESTAMP '2026-11-20 18:00:00', '반납', TIMESTAMP '2026-11-17 12:00:00', TIMESTAMP '2026-11-20 17:30:00', '필요한 기간 동안 물품을 빌리고 싶어요.'),
    (92, 86, 12, TIMESTAMP '2026-10-16 09:00:00', TIMESTAMP '2026-10-17 09:00:00', TIMESTAMP '2026-10-21 18:00:00', '반납', TIMESTAMP '2026-10-16 12:00:00', TIMESTAMP '2026-10-21 17:30:00', '필요한 기간 동안 물품을 빌리고 싶어요.'),
    (93, 6, 12, TIMESTAMP '2026-07-19 09:00:00', TIMESTAMP '2026-07-20 09:00:00', TIMESTAMP '2026-07-21 18:00:00', '반납', TIMESTAMP '2026-07-19 12:00:00', TIMESTAMP '2026-07-21 17:30:00', '필요한 기간 동안 물품을 빌리고 싶어요.'),
    (94, 97, 12, TIMESTAMP '2026-04-15 09:00:00', TIMESTAMP '2026-04-16 09:00:00', TIMESTAMP '2026-04-19 18:00:00', '반납', TIMESTAMP '2026-04-15 12:00:00', TIMESTAMP '2026-04-19 17:30:00', '필요한 기간 동안 물품을 빌리고 싶어요.'),
    (95, 10, 12, TIMESTAMP '2026-11-27 09:00:00', TIMESTAMP '2026-11-28 09:00:00', TIMESTAMP '2026-12-04 18:00:00', '반납', TIMESTAMP '2026-11-27 12:00:00', TIMESTAMP '2026-12-04 17:30:00', '필요한 기간 동안 물품을 빌리고 싶어요.'),
    -- test12
    (96, 95, 13, TIMESTAMP '2026-09-25 09:00:00', TIMESTAMP '2026-09-26 09:00:00', TIMESTAMP '2026-09-28 18:00:00', '반납', TIMESTAMP '2026-09-25 12:00:00', TIMESTAMP '2026-09-28 17:30:00', '필요한 기간 동안 물품을 빌리고 싶어요.'),
    (97, 77, 13, TIMESTAMP '2026-07-04 09:00:00', TIMESTAMP '2026-07-05 09:00:00', TIMESTAMP '2026-07-09 18:00:00', '반납', TIMESTAMP '2026-07-04 12:00:00', TIMESTAMP '2026-07-09 17:30:00', '필요한 기간 동안 물품을 빌리고 싶어요.'),
    (98, 82, 13, TIMESTAMP '2026-05-15 09:00:00', TIMESTAMP '2026-05-16 09:00:00', TIMESTAMP '2026-05-17 18:00:00', '반납', TIMESTAMP '2026-05-15 12:00:00', TIMESTAMP '2026-05-17 17:30:00', '필요한 기간 동안 물품을 빌리고 싶어요.'),
    (99, 10, 13, TIMESTAMP '2026-11-19 09:00:00', TIMESTAMP '2026-11-20 09:00:00', TIMESTAMP '2026-11-23 18:00:00', '반납', TIMESTAMP '2026-11-19 12:00:00', TIMESTAMP '2026-11-23 17:30:00', '필요한 기간 동안 물품을 빌리고 싶어요.'),
    (100, 36, 13, TIMESTAMP '2026-09-28 09:00:00', TIMESTAMP '2026-09-29 09:00:00', TIMESTAMP '2026-10-05 18:00:00', '반납', TIMESTAMP '2026-09-28 12:00:00', TIMESTAMP '2026-10-05 17:30:00', '필요한 기간 동안 물품을 빌리고 싶어요.'),
    -- test13
    (101, 92, 14, TIMESTAMP '2026-07-13 09:00:00', TIMESTAMP '2026-07-14 09:00:00', TIMESTAMP '2026-07-16 18:00:00', '반납', TIMESTAMP '2026-07-13 12:00:00', TIMESTAMP '2026-07-16 17:30:00', '필요한 기간 동안 물품을 빌리고 싶어요.'),
    (102, 35, 14, TIMESTAMP '2026-04-26 09:00:00', TIMESTAMP '2026-04-27 09:00:00', TIMESTAMP '2026-05-01 18:00:00', '반납', TIMESTAMP '2026-04-26 12:00:00', TIMESTAMP '2026-05-01 17:30:00', '필요한 기간 동안 물품을 빌리고 싶어요.'),
    (103, 66, 14, TIMESTAMP '2026-11-23 09:00:00', TIMESTAMP '2026-11-24 09:00:00', TIMESTAMP '2026-11-25 18:00:00', '반납', TIMESTAMP '2026-11-23 12:00:00', TIMESTAMP '2026-11-25 17:30:00', '필요한 기간 동안 물품을 빌리고 싶어요.'),
    (104, 10, 14, TIMESTAMP '2026-10-24 09:00:00', TIMESTAMP '2026-10-25 09:00:00', TIMESTAMP '2026-10-28 18:00:00', '반납', TIMESTAMP '2026-10-24 12:00:00', TIMESTAMP '2026-10-28 17:30:00', '필요한 기간 동안 물품을 빌리고 싶어요.'),
    (105, 41, 14, TIMESTAMP '2026-07-16 09:00:00', TIMESTAMP '2026-07-17 09:00:00', TIMESTAMP '2026-07-23 18:00:00', '반납', TIMESTAMP '2026-07-16 12:00:00', TIMESTAMP '2026-07-23 17:30:00', '필요한 기간 동안 물품을 빌리고 싶어요.'),
    -- test14
    (106, 60, 15, TIMESTAMP '2026-05-05 09:00:00', TIMESTAMP '2026-05-06 09:00:00', TIMESTAMP '2026-05-08 18:00:00', '반납', TIMESTAMP '2026-05-05 12:00:00', TIMESTAMP '2026-05-08 17:30:00', '필요한 기간 동안 물품을 빌리고 싶어요.'),
    (107, 10, 15, TIMESTAMP '2026-11-16 09:00:00', TIMESTAMP '2026-11-17 09:00:00', TIMESTAMP '2026-11-18 18:00:00', '반납', TIMESTAMP '2026-11-16 12:00:00', TIMESTAMP '2026-11-18 17:30:00', '필요한 기간 동안 물품을 빌리고 싶어요.'),
    (108, 69, 15, TIMESTAMP '2026-10-01 09:00:00', TIMESTAMP '2026-10-02 09:00:00', TIMESTAMP '2026-10-03 18:00:00', '반납', TIMESTAMP '2026-10-01 12:00:00', TIMESTAMP '2026-10-03 17:30:00', '필요한 기간 동안 물품을 빌리고 싶어요.'),
    (109, 45, 15, TIMESTAMP '2026-06-22 09:00:00', TIMESTAMP '2026-06-23 09:00:00', TIMESTAMP '2026-06-26 18:00:00', '반납', TIMESTAMP '2026-06-22 12:00:00', TIMESTAMP '2026-06-26 17:30:00', '필요한 기간 동안 물품을 빌리고 싶어요.'),
    (110, 57, 15, TIMESTAMP '2026-04-07 09:00:00', TIMESTAMP '2026-04-08 09:00:00', TIMESTAMP '2026-04-14 18:00:00', '반납', TIMESTAMP '2026-04-07 12:00:00', TIMESTAMP '2026-04-14 17:30:00', '필요한 기간 동안 물품을 빌리고 싶어요.'),
    -- test15
    (111, 60, 16, TIMESTAMP '2026-11-25 09:00:00', TIMESTAMP '2026-11-26 09:00:00', TIMESTAMP '2026-11-28 18:00:00', '반납', TIMESTAMP '2026-11-25 12:00:00', TIMESTAMP '2026-11-28 17:30:00', '필요한 기간 동안 물품을 빌리고 싶어요.'),
    (112, 90, 16, TIMESTAMP '2026-10-16 09:00:00', TIMESTAMP '2026-10-17 09:00:00', TIMESTAMP '2026-10-21 18:00:00', '반납', TIMESTAMP '2026-10-16 12:00:00', TIMESTAMP '2026-10-21 17:30:00', '필요한 기간 동안 물품을 빌리고 싶어요.'),
    (113, 91, 16, TIMESTAMP '2026-07-30 09:00:00', TIMESTAMP '2026-07-31 09:00:00', TIMESTAMP '2026-08-01 18:00:00', '반납', TIMESTAMP '2026-07-30 12:00:00', TIMESTAMP '2026-08-01 17:30:00', '필요한 기간 동안 물품을 빌리고 싶어요.'),
    (114, 34, 16, TIMESTAMP '2026-04-13 09:00:00', TIMESTAMP '2026-04-14 09:00:00', TIMESTAMP '2026-04-17 18:00:00', '반납', TIMESTAMP '2026-04-13 12:00:00', TIMESTAMP '2026-04-17 17:30:00', '필요한 기간 동안 물품을 빌리고 싶어요.'),
    (115, 10, 16, TIMESTAMP '2026-11-23 09:00:00', TIMESTAMP '2026-11-24 09:00:00', TIMESTAMP '2026-11-25 18:00:00', '반납', TIMESTAMP '2026-11-23 12:00:00', TIMESTAMP '2026-11-25 17:30:00', '필요한 기간 동안 물품을 빌리고 싶어요.'),
    -- test16
    (116, 97, 17, TIMESTAMP '2026-09-19 09:00:00', TIMESTAMP '2026-09-20 09:00:00', TIMESTAMP '2026-09-22 18:00:00', '반납', TIMESTAMP '2026-09-19 12:00:00', TIMESTAMP '2026-09-22 17:30:00', '필요한 기간 동안 물품을 빌리고 싶어요.'),
    (117, 44, 17, TIMESTAMP '2026-08-14 09:00:00', TIMESTAMP '2026-08-15 09:00:00', TIMESTAMP '2026-08-19 18:00:00', '반납', TIMESTAMP '2026-08-14 12:00:00', TIMESTAMP '2026-08-19 17:30:00', '필요한 기간 동안 물품을 빌리고 싶어요.'),
    (118, 99, 17, TIMESTAMP '2026-05-18 09:00:00', TIMESTAMP '2026-05-19 09:00:00', TIMESTAMP '2026-05-20 18:00:00', '반납', TIMESTAMP '2026-05-18 12:00:00', TIMESTAMP '2026-05-20 17:30:00', '필요한 기간 동안 물품을 빌리고 싶어요.'),
    (119, 23, 17, TIMESTAMP '2026-11-18 09:00:00', TIMESTAMP '2026-11-19 09:00:00', TIMESTAMP '2026-11-22 18:00:00', '반납', TIMESTAMP '2026-11-18 12:00:00', TIMESTAMP '2026-11-22 17:30:00', '필요한 기간 동안 물품을 빌리고 싶어요.'),
    (120, 30, 17, TIMESTAMP '2026-10-06 09:00:00', TIMESTAMP '2026-10-07 09:00:00', TIMESTAMP '2026-10-13 18:00:00', '반납', TIMESTAMP '2026-10-06 12:00:00', TIMESTAMP '2026-10-13 17:30:00', '필요한 기간 동안 물품을 빌리고 싶어요.'),
    (121, 63, 17, TIMESTAMP '2026-07-02 09:00:00', TIMESTAMP '2026-07-03 09:00:00', TIMESTAMP '2026-07-05 18:00:00', '반납', TIMESTAMP '2026-07-02 12:00:00', TIMESTAMP '2026-07-05 17:30:00', '필요한 기간 동안 물품을 빌리고 싶어요.'),
    -- test17
    (122, 73, 18, TIMESTAMP '2026-08-08 09:00:00', TIMESTAMP '2026-08-09 09:00:00', TIMESTAMP '2026-08-12 18:00:00', '반납', TIMESTAMP '2026-08-08 12:00:00', TIMESTAMP '2026-08-12 17:30:00', '필요한 기간 동안 물품을 빌리고 싶어요.'),
    (123, 10, 18, TIMESTAMP '2026-05-21 09:00:00', TIMESTAMP '2026-05-22 09:00:00', TIMESTAMP '2026-05-28 18:00:00', '반납', TIMESTAMP '2026-05-21 12:00:00', TIMESTAMP '2026-05-28 17:30:00', '필요한 기간 동안 물품을 빌리고 싶어요.'),
    (124, 7, 18, TIMESTAMP '2026-11-23 09:00:00', TIMESTAMP '2026-11-24 09:00:00', TIMESTAMP '2026-11-26 18:00:00', '반납', TIMESTAMP '2026-11-23 12:00:00', TIMESTAMP '2026-11-26 17:30:00', '필요한 기간 동안 물품을 빌리고 싶어요.'),
    (125, 30, 18, TIMESTAMP '2026-10-13 09:00:00', TIMESTAMP '2026-10-14 09:00:00', TIMESTAMP '2026-10-18 18:00:00', '반납', TIMESTAMP '2026-10-13 12:00:00', TIMESTAMP '2026-10-18 17:30:00', '필요한 기간 동안 물품을 빌리고 싶어요.'),
    (126, 8, 18, TIMESTAMP '2026-06-30 09:00:00', TIMESTAMP '2026-07-01 09:00:00', TIMESTAMP '2026-07-02 18:00:00', '반납', TIMESTAMP '2026-06-30 12:00:00', TIMESTAMP '2026-07-02 17:30:00', '필요한 기간 동안 물품을 빌리고 싶어요.'),
    (127, 61, 18, TIMESTAMP '2026-05-14 09:00:00', TIMESTAMP '2026-05-15 09:00:00', TIMESTAMP '2026-05-18 18:00:00', '반납', TIMESTAMP '2026-05-14 12:00:00', TIMESTAMP '2026-05-18 17:30:00', '필요한 기간 동안 물품을 빌리고 싶어요.'),
    -- test18
    (128, 100, 19, TIMESTAMP '2026-04-27 09:00:00', TIMESTAMP '2026-04-28 09:00:00', TIMESTAMP '2026-05-02 18:00:00', '반납', TIMESTAMP '2026-04-27 12:00:00', TIMESTAMP '2026-05-02 17:30:00', '필요한 기간 동안 물품을 빌리고 싶어요.'),
    (129, 89, 19, TIMESTAMP '2026-11-22 09:00:00', TIMESTAMP '2026-11-23 09:00:00', TIMESTAMP '2026-11-24 18:00:00', '반납', TIMESTAMP '2026-11-22 12:00:00', TIMESTAMP '2026-11-24 17:30:00', '필요한 기간 동안 물품을 빌리고 싶어요.'),
    (130, 54, 19, TIMESTAMP '2026-09-26 09:00:00', TIMESTAMP '2026-09-27 09:00:00', TIMESTAMP '2026-09-30 18:00:00', '반납', TIMESTAMP '2026-09-26 12:00:00', TIMESTAMP '2026-09-30 17:30:00', '필요한 기간 동안 물품을 빌리고 싶어요.'),
    (131, 52, 19, TIMESTAMP '2026-08-08 09:00:00', TIMESTAMP '2026-08-09 09:00:00', TIMESTAMP '2026-08-15 18:00:00', '반납', TIMESTAMP '2026-08-08 12:00:00', TIMESTAMP '2026-08-15 17:30:00', '필요한 기간 동안 물품을 빌리고 싶어요.'),
    (132, 44, 19, TIMESTAMP '2026-04-28 09:00:00', TIMESTAMP '2026-04-29 09:00:00', TIMESTAMP '2026-05-01 18:00:00', '반납', TIMESTAMP '2026-04-28 12:00:00', TIMESTAMP '2026-05-01 17:30:00', '필요한 기간 동안 물품을 빌리고 싶어요.'),
    (133, 62, 19, TIMESTAMP '2026-11-17 09:00:00', TIMESTAMP '2026-11-18 09:00:00', TIMESTAMP '2026-11-22 18:00:00', '반납', TIMESTAMP '2026-11-17 12:00:00', TIMESTAMP '2026-11-22 17:30:00', '필요한 기간 동안 물품을 빌리고 싶어요.'),
    -- test19
    (134, 10, 20, TIMESTAMP '2026-11-25 09:00:00', TIMESTAMP '2026-11-26 09:00:00', TIMESTAMP '2026-11-27 18:00:00', '반납', TIMESTAMP '2026-11-25 12:00:00', TIMESTAMP '2026-11-27 17:30:00', '필요한 기간 동안 물품을 빌리고 싶어요.'),
    (135, 78, 20, TIMESTAMP '2026-09-19 09:00:00', TIMESTAMP '2026-09-20 09:00:00', TIMESTAMP '2026-09-22 18:00:00', '반납', TIMESTAMP '2026-09-19 12:00:00', TIMESTAMP '2026-09-22 17:30:00', '필요한 기간 동안 물품을 빌리고 싶어요.'),
    (136, 70, 20, TIMESTAMP '2026-06-30 09:00:00', TIMESTAMP '2026-07-01 09:00:00', TIMESTAMP '2026-07-05 18:00:00', '반납', TIMESTAMP '2026-06-30 12:00:00', TIMESTAMP '2026-07-05 17:30:00', '필요한 기간 동안 물품을 빌리고 싶어요.'),
    (137, 69, 20, TIMESTAMP '2026-05-14 09:00:00', TIMESTAMP '2026-05-15 09:00:00', TIMESTAMP '2026-05-16 18:00:00', '반납', TIMESTAMP '2026-05-14 12:00:00', TIMESTAMP '2026-05-16 17:30:00', '필요한 기간 동안 물품을 빌리고 싶어요.'),
    (138, 31, 20, TIMESTAMP '2026-11-19 09:00:00', TIMESTAMP '2026-11-20 09:00:00', TIMESTAMP '2026-11-23 18:00:00', '반납', TIMESTAMP '2026-11-19 12:00:00', TIMESTAMP '2026-11-23 17:30:00', '필요한 기간 동안 물품을 빌리고 싶어요.'),
    (139, 30, 20, TIMESTAMP '2026-10-25 09:00:00', TIMESTAMP '2026-10-26 09:00:00', TIMESTAMP '2026-11-01 18:00:00', '반납', TIMESTAMP '2026-10-25 12:00:00', TIMESTAMP '2026-11-01 17:30:00', '필요한 기간 동안 물품을 빌리고 싶어요.'),
    -- test20
    (140, 28, 21, TIMESTAMP '2026-09-18 09:00:00', TIMESTAMP '2026-09-19 09:00:00', TIMESTAMP '2026-09-20 18:00:00', '반납', TIMESTAMP '2026-09-18 12:00:00', TIMESTAMP '2026-09-20 17:30:00', '필요한 기간 동안 물품을 빌리고 싶어요.'),
    (141, 44, 21, TIMESTAMP '2026-07-21 09:00:00', TIMESTAMP '2026-07-22 09:00:00', TIMESTAMP '2026-07-25 18:00:00', '반납', TIMESTAMP '2026-07-21 12:00:00', TIMESTAMP '2026-07-25 17:30:00', '필요한 기간 동안 물품을 빌리고 싶어요.'),
    (142, 37, 21, TIMESTAMP '2026-04-30 09:00:00', TIMESTAMP '2026-05-01 09:00:00', TIMESTAMP '2026-05-07 18:00:00', '반납', TIMESTAMP '2026-04-30 12:00:00', TIMESTAMP '2026-05-07 17:30:00', '필요한 기간 동안 물품을 빌리고 싶어요.'),
    (143, 70, 21, TIMESTAMP '2026-11-27 09:00:00', TIMESTAMP '2026-11-28 09:00:00', TIMESTAMP '2026-11-30 18:00:00', '반납', TIMESTAMP '2026-11-27 12:00:00', TIMESTAMP '2026-11-30 17:30:00', '필요한 기간 동안 물품을 빌리고 싶어요.'),
    (144, 67, 21, TIMESTAMP '2026-10-19 09:00:00', TIMESTAMP '2026-10-20 09:00:00', TIMESTAMP '2026-10-24 18:00:00', '반납', TIMESTAMP '2026-10-19 12:00:00', TIMESTAMP '2026-10-24 17:30:00', '필요한 기간 동안 물품을 빌리고 싶어요.'),
    (145, 43, 21, TIMESTAMP '2026-08-15 09:00:00', TIMESTAMP '2026-08-16 09:00:00', TIMESTAMP '2026-08-17 18:00:00', '반납', TIMESTAMP '2026-08-15 12:00:00', TIMESTAMP '2026-08-17 17:30:00', '필요한 기간 동안 물품을 빌리고 싶어요.'),
    -- test21
    (146, 18, 22, TIMESTAMP '2026-08-11 09:00:00', TIMESTAMP '2026-08-12 09:00:00', TIMESTAMP '2026-08-14 18:00:00', '반납', TIMESTAMP '2026-08-11 12:00:00', TIMESTAMP '2026-08-14 17:30:00', '필요한 기간 동안 물품을 빌리고 싶어요.'),
    (147, 77, 22, TIMESTAMP '2026-05-14 09:00:00', TIMESTAMP '2026-05-15 09:00:00', TIMESTAMP '2026-05-19 18:00:00', '반납', TIMESTAMP '2026-05-14 12:00:00', TIMESTAMP '2026-05-19 17:30:00', '필요한 기간 동안 물품을 빌리고 싶어요.'),
    (148, 30, 22, TIMESTAMP '2026-11-26 09:00:00', TIMESTAMP '2026-11-27 09:00:00', TIMESTAMP '2026-11-28 18:00:00', '반납', TIMESTAMP '2026-11-26 12:00:00', TIMESTAMP '2026-11-28 17:30:00', '필요한 기간 동안 물품을 빌리고 싶어요.'),
    (149, 20, 22, TIMESTAMP '2026-09-19 09:00:00', TIMESTAMP '2026-09-20 09:00:00', TIMESTAMP '2026-09-23 18:00:00', '반납', TIMESTAMP '2026-09-19 12:00:00', TIMESTAMP '2026-09-23 17:30:00', '필요한 기간 동안 물품을 빌리고 싶어요.'),
    (150, 9, 22, TIMESTAMP '2026-08-12 09:00:00', TIMESTAMP '2026-08-13 09:00:00', TIMESTAMP '2026-08-19 18:00:00', '반납', TIMESTAMP '2026-08-12 12:00:00', TIMESTAMP '2026-08-19 17:30:00', '필요한 기간 동안 물품을 빌리고 싶어요.'),
    (151, 37, 22, TIMESTAMP '2026-05-16 09:00:00', TIMESTAMP '2026-05-17 09:00:00', TIMESTAMP '2026-05-19 18:00:00', '반납', TIMESTAMP '2026-05-16 12:00:00', TIMESTAMP '2026-05-19 17:30:00', '필요한 기간 동안 물품을 빌리고 싶어요.'),
    (152, 71, 22, TIMESTAMP '2026-11-21 09:00:00', TIMESTAMP '2026-11-22 09:00:00', TIMESTAMP '2026-11-26 18:00:00', '반납', TIMESTAMP '2026-11-21 12:00:00', TIMESTAMP '2026-11-26 17:30:00', '필요한 기간 동안 물품을 빌리고 싶어요.'),
    (153, 95, 22, TIMESTAMP '2026-10-14 09:00:00', TIMESTAMP '2026-10-15 09:00:00', TIMESTAMP '2026-10-16 18:00:00', '반납', TIMESTAMP '2026-10-14 12:00:00', TIMESTAMP '2026-10-16 17:30:00', '필요한 기간 동안 물품을 빌리고 싶어요.'),
    -- test22
    (154, 18, 23, TIMESTAMP '2026-04-10 09:00:00', TIMESTAMP '2026-04-11 09:00:00', TIMESTAMP '2026-04-17 18:00:00', '반납', TIMESTAMP '2026-04-10 12:00:00', TIMESTAMP '2026-04-17 17:30:00', '필요한 기간 동안 물품을 빌리고 싶어요.'),
    (155, 37, 23, TIMESTAMP '2026-11-24 09:00:00', TIMESTAMP '2026-11-25 09:00:00', TIMESTAMP '2026-11-27 18:00:00', '반납', TIMESTAMP '2026-11-24 12:00:00', TIMESTAMP '2026-11-27 17:30:00', '필요한 기간 동안 물품을 빌리고 싶어요.'),
    (156, 50, 23, TIMESTAMP '2026-10-14 09:00:00', TIMESTAMP '2026-10-15 09:00:00', TIMESTAMP '2026-10-19 18:00:00', '반납', TIMESTAMP '2026-10-14 12:00:00', TIMESTAMP '2026-10-19 17:30:00', '필요한 기간 동안 물품을 빌리고 싶어요.'),
    (157, 38, 23, TIMESTAMP '2026-08-20 09:00:00', TIMESTAMP '2026-08-21 09:00:00', TIMESTAMP '2026-08-22 18:00:00', '반납', TIMESTAMP '2026-08-20 12:00:00', TIMESTAMP '2026-08-22 17:30:00', '필요한 기간 동안 물품을 빌리고 싶어요.'),
    (158, 89, 23, TIMESTAMP '2026-04-16 09:00:00', TIMESTAMP '2026-04-17 09:00:00', TIMESTAMP '2026-04-20 18:00:00', '반납', TIMESTAMP '2026-04-16 12:00:00', TIMESTAMP '2026-04-20 17:30:00', '필요한 기간 동안 물품을 빌리고 싶어요.'),
    (159, 1, 23, TIMESTAMP '2026-11-16 09:00:00', TIMESTAMP '2026-11-17 09:00:00', TIMESTAMP '2026-11-23 18:00:00', '반납', TIMESTAMP '2026-11-16 12:00:00', TIMESTAMP '2026-11-23 17:30:00', '필요한 기간 동안 물품을 빌리고 싶어요.'),
    (160, 84, 23, TIMESTAMP '2026-09-22 09:00:00', TIMESTAMP '2026-09-23 09:00:00', TIMESTAMP '2026-09-25 18:00:00', '반납', TIMESTAMP '2026-09-22 12:00:00', TIMESTAMP '2026-09-25 17:30:00', '필요한 기간 동안 물품을 빌리고 싶어요.'),
    (161, 52, 23, TIMESTAMP '2026-06-23 09:00:00', TIMESTAMP '2026-06-24 09:00:00', TIMESTAMP '2026-06-28 18:00:00', '반납', TIMESTAMP '2026-06-23 12:00:00', TIMESTAMP '2026-06-28 17:30:00', '필요한 기간 동안 물품을 빌리고 싶어요.'),
    -- test23
    (162, 5, 24, TIMESTAMP '2026-11-25 09:00:00', TIMESTAMP '2026-11-26 09:00:00', TIMESTAMP '2026-11-29 18:00:00', '반납', TIMESTAMP '2026-11-25 12:00:00', TIMESTAMP '2026-11-29 17:30:00', '필요한 기간 동안 물품을 빌리고 싶어요.'),
    (163, 76, 24, TIMESTAMP '2026-09-19 09:00:00', TIMESTAMP '2026-09-20 09:00:00', TIMESTAMP '2026-09-26 18:00:00', '반납', TIMESTAMP '2026-09-19 12:00:00', TIMESTAMP '2026-09-26 17:30:00', '필요한 기간 동안 물품을 빌리고 싶어요.'),
    (164, 44, 24, TIMESTAMP '2026-06-20 09:00:00', TIMESTAMP '2026-06-21 09:00:00', TIMESTAMP '2026-06-23 18:00:00', '반납', TIMESTAMP '2026-06-20 12:00:00', TIMESTAMP '2026-06-23 17:30:00', '필요한 기간 동안 물품을 빌리고 싶어요.'),
    (165, 2, 24, TIMESTAMP '2026-05-09 09:00:00', TIMESTAMP '2026-05-10 09:00:00', TIMESTAMP '2026-05-14 18:00:00', '반납', TIMESTAMP '2026-05-09 12:00:00', TIMESTAMP '2026-05-14 17:30:00', '필요한 기간 동안 물품을 빌리고 싶어요.'),
    (166, 37, 24, TIMESTAMP '2026-11-17 09:00:00', TIMESTAMP '2026-11-18 09:00:00', TIMESTAMP '2026-11-19 18:00:00', '반납', TIMESTAMP '2026-11-17 12:00:00', TIMESTAMP '2026-11-19 17:30:00', '필요한 기간 동안 물품을 빌리고 싶어요.'),
    (167, 39, 24, TIMESTAMP '2026-10-20 09:00:00', TIMESTAMP '2026-10-21 09:00:00', TIMESTAMP '2026-10-24 18:00:00', '반납', TIMESTAMP '2026-10-20 12:00:00', TIMESTAMP '2026-10-24 17:30:00', '필요한 기간 동안 물품을 빌리고 싶어요.'),
    (168, 59, 24, TIMESTAMP '2026-06-29 09:00:00', TIMESTAMP '2026-06-30 09:00:00', TIMESTAMP '2026-07-06 18:00:00', '반납', TIMESTAMP '2026-06-29 12:00:00', TIMESTAMP '2026-07-06 17:30:00', '필요한 기간 동안 물품을 빌리고 싶어요.'),
    (169, 51, 24, TIMESTAMP '2026-04-26 09:00:00', TIMESTAMP '2026-04-27 09:00:00', TIMESTAMP '2026-04-29 18:00:00', '반납', TIMESTAMP '2026-04-26 12:00:00', TIMESTAMP '2026-04-29 17:30:00', '필요한 기간 동안 물품을 빌리고 싶어요.'),
    -- test24
    (170, 98, 25, TIMESTAMP '2026-09-20 09:00:00', TIMESTAMP '2026-09-21 09:00:00', TIMESTAMP '2026-09-22 18:00:00', '반납', TIMESTAMP '2026-09-20 12:00:00', TIMESTAMP '2026-09-22 17:30:00', '필요한 기간 동안 물품을 빌리고 싶어요.'),
    (171, 79, 25, TIMESTAMP '2026-07-16 09:00:00', TIMESTAMP '2026-07-17 09:00:00', TIMESTAMP '2026-07-20 18:00:00', '반납', TIMESTAMP '2026-07-16 12:00:00', TIMESTAMP '2026-07-20 17:30:00', '필요한 기간 동안 물품을 빌리고 싶어요.'),
    (172, 2, 25, TIMESTAMP '2026-05-14 09:00:00', TIMESTAMP '2026-05-15 09:00:00', TIMESTAMP '2026-05-21 18:00:00', '반납', TIMESTAMP '2026-05-14 12:00:00', TIMESTAMP '2026-05-21 17:30:00', '필요한 기간 동안 물품을 빌리고 싶어요.'),
    (173, 30, 25, TIMESTAMP '2026-11-21 09:00:00', TIMESTAMP '2026-11-22 09:00:00', TIMESTAMP '2026-11-24 18:00:00', '반납', TIMESTAMP '2026-11-21 12:00:00', TIMESTAMP '2026-11-24 17:30:00', '필요한 기간 동안 물품을 빌리고 싶어요.'),
    (174, 44, 25, TIMESTAMP '2026-10-08 09:00:00', TIMESTAMP '2026-10-09 09:00:00', TIMESTAMP '2026-10-13 18:00:00', '반납', TIMESTAMP '2026-10-08 12:00:00', TIMESTAMP '2026-10-13 17:30:00', '필요한 기간 동안 물품을 빌리고 싶어요.'),
    (175, 29, 25, TIMESTAMP '2026-07-22 09:00:00', TIMESTAMP '2026-07-23 09:00:00', TIMESTAMP '2026-07-24 18:00:00', '반납', TIMESTAMP '2026-07-22 12:00:00', TIMESTAMP '2026-07-24 17:30:00', '필요한 기간 동안 물품을 빌리고 싶어요.'),
    (176, 93, 25, TIMESTAMP '2026-04-13 09:00:00', TIMESTAMP '2026-04-14 09:00:00', TIMESTAMP '2026-04-17 18:00:00', '반납', TIMESTAMP '2026-04-13 12:00:00', TIMESTAMP '2026-04-17 17:30:00', '필요한 기간 동안 물품을 빌리고 싶어요.'),
    (177, 58, 25, TIMESTAMP '2026-11-25 09:00:00', TIMESTAMP '2026-11-26 09:00:00', TIMESTAMP '2026-12-02 18:00:00', '반납', TIMESTAMP '2026-11-25 12:00:00', TIMESTAMP '2026-12-02 17:30:00', '필요한 기간 동안 물품을 빌리고 싶어요.'),
    -- test25
    (178, 74, 26, TIMESTAMP '2026-08-19 09:00:00', TIMESTAMP '2026-08-20 09:00:00', TIMESTAMP '2026-08-24 18:00:00', '반납', TIMESTAMP '2026-08-19 12:00:00', TIMESTAMP '2026-08-24 17:30:00', '필요한 기간 동안 물품을 빌리고 싶어요.'),
    (179, 59, 26, TIMESTAMP '2026-04-26 09:00:00', TIMESTAMP '2026-04-27 09:00:00', TIMESTAMP '2026-04-28 18:00:00', '반납', TIMESTAMP '2026-04-26 12:00:00', TIMESTAMP '2026-04-28 17:30:00', '필요한 기간 동안 물품을 빌리고 싶어요.'),
    (180, 30, 26, TIMESTAMP '2026-11-16 09:00:00', TIMESTAMP '2026-11-17 09:00:00', TIMESTAMP '2026-11-20 18:00:00', '반납', TIMESTAMP '2026-11-16 12:00:00', TIMESTAMP '2026-11-20 17:30:00', '필요한 기간 동안 물품을 빌리고 싶어요.'),
    (181, 5, 26, TIMESTAMP '2026-10-16 09:00:00', TIMESTAMP '2026-10-17 09:00:00', TIMESTAMP '2026-10-23 18:00:00', '반납', TIMESTAMP '2026-10-16 12:00:00', TIMESTAMP '2026-10-23 17:30:00', '필요한 기간 동안 물품을 빌리고 싶어요.'),
    (182, 67, 26, TIMESTAMP '2026-06-23 09:00:00', TIMESTAMP '2026-06-24 09:00:00', TIMESTAMP '2026-06-26 18:00:00', '반납', TIMESTAMP '2026-06-23 12:00:00', TIMESTAMP '2026-06-26 17:30:00', '필요한 기간 동안 물품을 빌리고 싶어요.'),
    (183, 1, 26, TIMESTAMP '2026-04-21 09:00:00', TIMESTAMP '2026-04-22 09:00:00', TIMESTAMP '2026-04-26 18:00:00', '반납', TIMESTAMP '2026-04-21 12:00:00', TIMESTAMP '2026-04-26 17:30:00', '필요한 기간 동안 물품을 빌리고 싶어요.'),
    (184, 80, 26, TIMESTAMP '2026-11-20 09:00:00', TIMESTAMP '2026-11-21 09:00:00', TIMESTAMP '2026-11-22 18:00:00', '반납', TIMESTAMP '2026-11-20 12:00:00', TIMESTAMP '2026-11-22 17:30:00', '필요한 기간 동안 물품을 빌리고 싶어요.'),
    (185, 55, 26, TIMESTAMP '2026-10-04 09:00:00', TIMESTAMP '2026-10-05 09:00:00', TIMESTAMP '2026-10-08 18:00:00', '반납', TIMESTAMP '2026-10-04 12:00:00', TIMESTAMP '2026-10-08 17:30:00', '필요한 기간 동안 물품을 빌리고 싶어요.'),
    -- test26
    (186, 37, 27, TIMESTAMP '2026-04-09 09:00:00', TIMESTAMP '2026-04-10 09:00:00', TIMESTAMP '2026-04-12 18:00:00', '반납', TIMESTAMP '2026-04-09 12:00:00', TIMESTAMP '2026-04-12 17:30:00', '필요한 기간 동안 물품을 빌리고 싶어요.'),
    (187, 1, 27, TIMESTAMP '2026-11-23 09:00:00', TIMESTAMP '2026-11-24 09:00:00', TIMESTAMP '2026-11-28 18:00:00', '반납', TIMESTAMP '2026-11-23 12:00:00', TIMESTAMP '2026-11-28 17:30:00', '필요한 기간 동안 물품을 빌리고 싶어요.'),
    (188, 4, 27, TIMESTAMP '2026-10-24 09:00:00', TIMESTAMP '2026-10-25 09:00:00', TIMESTAMP '2026-10-26 18:00:00', '반납', TIMESTAMP '2026-10-24 12:00:00', TIMESTAMP '2026-10-26 17:30:00', '필요한 기간 동안 물품을 빌리고 싶어요.'),
    (189, 5, 27, TIMESTAMP '2026-08-17 09:00:00', TIMESTAMP '2026-08-18 09:00:00', TIMESTAMP '2026-08-21 18:00:00', '반납', TIMESTAMP '2026-08-17 12:00:00', TIMESTAMP '2026-08-21 17:30:00', '필요한 기간 동안 물품을 빌리고 싶어요.'),
    (190, 2, 27, TIMESTAMP '2026-04-26 09:00:00', TIMESTAMP '2026-04-27 09:00:00', TIMESTAMP '2026-05-03 18:00:00', '반납', TIMESTAMP '2026-04-26 12:00:00', TIMESTAMP '2026-05-03 17:30:00', '필요한 기간 동안 물품을 빌리고 싶어요.'),
    (191, 72, 27, TIMESTAMP '2026-11-21 09:00:00', TIMESTAMP '2026-11-22 09:00:00', TIMESTAMP '2026-11-24 18:00:00', '반납', TIMESTAMP '2026-11-21 12:00:00', TIMESTAMP '2026-11-24 17:30:00', '필요한 기간 동안 물품을 빌리고 싶어요.'),
    (192, 18, 27, TIMESTAMP '2026-10-18 09:00:00', TIMESTAMP '2026-10-19 09:00:00', TIMESTAMP '2026-10-23 18:00:00', '반납', TIMESTAMP '2026-10-18 12:00:00', TIMESTAMP '2026-10-23 17:30:00', '필요한 기간 동안 물품을 빌리고 싶어요.'),
    (193, 98, 27, TIMESTAMP '2026-08-04 09:00:00', TIMESTAMP '2026-08-05 09:00:00', TIMESTAMP '2026-08-06 18:00:00', '반납', TIMESTAMP '2026-08-04 12:00:00', TIMESTAMP '2026-08-06 17:30:00', '필요한 기간 동안 물품을 빌리고 싶어요.'),
    (194, 68, 27, TIMESTAMP '2026-04-17 09:00:00', TIMESTAMP '2026-04-18 09:00:00', TIMESTAMP '2026-04-21 18:00:00', '반납', TIMESTAMP '2026-04-17 12:00:00', TIMESTAMP '2026-04-21 17:30:00', '필요한 기간 동안 물품을 빌리고 싶어요.'),
    (195, 81, 27, TIMESTAMP '2026-11-16 09:00:00', TIMESTAMP '2026-11-17 09:00:00', TIMESTAMP '2026-11-23 18:00:00', '반납', TIMESTAMP '2026-11-16 12:00:00', TIMESTAMP '2026-11-23 17:30:00', '필요한 기간 동안 물품을 빌리고 싶어요.'),
    -- test27
    (196, 56, 28, TIMESTAMP '2026-11-20 09:00:00', TIMESTAMP '2026-11-21 09:00:00', TIMESTAMP '2026-11-23 18:00:00', '반납', TIMESTAMP '2026-11-20 12:00:00', TIMESTAMP '2026-11-23 17:30:00', '필요한 기간 동안 물품을 빌리고 싶어요.'),
    (197, 1, 28, TIMESTAMP '2026-10-02 09:00:00', TIMESTAMP '2026-10-03 09:00:00', TIMESTAMP '2026-10-07 18:00:00', '반납', TIMESTAMP '2026-10-02 12:00:00', TIMESTAMP '2026-10-07 17:30:00', '필요한 기간 동안 물품을 빌리고 싶어요.'),
    (198, 5, 28, TIMESTAMP '2026-08-21 09:00:00', TIMESTAMP '2026-08-22 09:00:00', TIMESTAMP '2026-08-23 18:00:00', '반납', TIMESTAMP '2026-08-21 12:00:00', TIMESTAMP '2026-08-23 17:30:00', '필요한 기간 동안 물품을 빌리고 싶어요.'),
    (199, 35, 28, TIMESTAMP '2026-05-17 09:00:00', TIMESTAMP '2026-05-18 09:00:00', TIMESTAMP '2026-05-21 18:00:00', '반납', TIMESTAMP '2026-05-17 12:00:00', TIMESTAMP '2026-05-21 17:30:00', '필요한 기간 동안 물품을 빌리고 싶어요.'),
    (200, 68, 28, TIMESTAMP '2026-11-24 09:00:00', TIMESTAMP '2026-11-25 09:00:00', TIMESTAMP '2026-12-01 18:00:00', '반납', TIMESTAMP '2026-11-24 12:00:00', TIMESTAMP '2026-12-01 17:30:00', '필요한 기간 동안 물품을 빌리고 싶어요.'),
    (201, 3, 28, TIMESTAMP '2026-09-28 09:00:00', TIMESTAMP '2026-09-29 09:00:00', TIMESTAMP '2026-10-01 18:00:00', '반납', TIMESTAMP '2026-09-28 12:00:00', TIMESTAMP '2026-10-01 17:30:00', '필요한 기간 동안 물품을 빌리고 싶어요.'),
    (202, 18, 28, TIMESTAMP '2026-08-19 09:00:00', TIMESTAMP '2026-08-20 09:00:00', TIMESTAMP '2026-08-24 18:00:00', '반납', TIMESTAMP '2026-08-19 12:00:00', TIMESTAMP '2026-08-24 17:30:00', '필요한 기간 동안 물품을 빌리고 싶어요.'),
    (203, 44, 28, TIMESTAMP '2026-04-08 09:00:00', TIMESTAMP '2026-04-09 09:00:00', TIMESTAMP '2026-04-10 18:00:00', '반납', TIMESTAMP '2026-04-08 12:00:00', TIMESTAMP '2026-04-10 17:30:00', '필요한 기간 동안 물품을 빌리고 싶어요.'),
    (204, 88, 28, TIMESTAMP '2026-11-16 09:00:00', TIMESTAMP '2026-11-17 09:00:00', TIMESTAMP '2026-11-20 18:00:00', '반납', TIMESTAMP '2026-11-16 12:00:00', TIMESTAMP '2026-11-20 17:30:00', '필요한 기간 동안 물품을 빌리고 싶어요.'),
    (205, 2, 28, TIMESTAMP '2026-10-23 09:00:00', TIMESTAMP '2026-10-24 09:00:00', TIMESTAMP '2026-10-30 18:00:00', '반납', TIMESTAMP '2026-10-23 12:00:00', TIMESTAMP '2026-10-30 17:30:00', '필요한 기간 동안 물품을 빌리고 싶어요.'),
    -- test28
    (206, 88, 29, TIMESTAMP '2026-10-22 09:00:00', TIMESTAMP '2026-10-23 09:00:00', TIMESTAMP '2026-10-25 18:00:00', '반납', TIMESTAMP '2026-10-22 12:00:00', TIMESTAMP '2026-10-25 17:30:00', '필요한 기간 동안 물품을 빌리고 싶어요.'),
    (207, 1, 29, TIMESTAMP '2026-08-03 09:00:00', TIMESTAMP '2026-08-04 09:00:00', TIMESTAMP '2026-08-08 18:00:00', '반납', TIMESTAMP '2026-08-03 12:00:00', TIMESTAMP '2026-08-08 17:30:00', '필요한 기간 동안 물품을 빌리고 싶어요.'),
    (208, 18, 29, TIMESTAMP '2026-04-17 09:00:00', TIMESTAMP '2026-04-18 09:00:00', TIMESTAMP '2026-04-19 18:00:00', '반납', TIMESTAMP '2026-04-17 12:00:00', TIMESTAMP '2026-04-19 17:30:00', '필요한 기간 동안 물품을 빌리고 싶어요.'),
    (209, 80, 29, TIMESTAMP '2026-11-27 09:00:00', TIMESTAMP '2026-11-28 09:00:00', TIMESTAMP '2026-12-01 18:00:00', '반납', TIMESTAMP '2026-11-27 12:00:00', TIMESTAMP '2026-12-01 17:30:00', '필요한 기간 동안 물품을 빌리고 싶어요.'),
    (210, 37, 29, TIMESTAMP '2026-10-11 09:00:00', TIMESTAMP '2026-10-12 09:00:00', TIMESTAMP '2026-10-18 18:00:00', '반납', TIMESTAMP '2026-10-11 12:00:00', TIMESTAMP '2026-10-18 17:30:00', '필요한 기간 동안 물품을 빌리고 싶어요.'),
    (211, 17, 29, TIMESTAMP '2026-08-15 09:00:00', TIMESTAMP '2026-08-16 09:00:00', TIMESTAMP '2026-08-18 18:00:00', '반납', TIMESTAMP '2026-08-15 12:00:00', TIMESTAMP '2026-08-18 17:30:00', '필요한 기간 동안 물품을 빌리고 싶어요.'),
    (212, 93, 29, TIMESTAMP '2026-04-30 09:00:00', TIMESTAMP '2026-05-01 09:00:00', TIMESTAMP '2026-05-05 18:00:00', '반납', TIMESTAMP '2026-04-30 12:00:00', TIMESTAMP '2026-05-05 17:30:00', '필요한 기간 동안 물품을 빌리고 싶어요.'),
    (213, 5, 29, TIMESTAMP '2026-11-22 09:00:00', TIMESTAMP '2026-11-23 09:00:00', TIMESTAMP '2026-11-24 18:00:00', '반납', TIMESTAMP '2026-11-22 12:00:00', TIMESTAMP '2026-11-24 17:30:00', '필요한 기간 동안 물품을 빌리고 싶어요.'),
    (214, 53, 29, TIMESTAMP '2026-10-11 09:00:00', TIMESTAMP '2026-10-12 09:00:00', TIMESTAMP '2026-10-15 18:00:00', '반납', TIMESTAMP '2026-10-11 12:00:00', TIMESTAMP '2026-10-15 17:30:00', '필요한 기간 동안 물품을 빌리고 싶어요.'),
    (215, 2, 29, TIMESTAMP '2026-07-29 09:00:00', TIMESTAMP '2026-07-30 09:00:00', TIMESTAMP '2026-08-05 18:00:00', '반납', TIMESTAMP '2026-07-29 12:00:00', TIMESTAMP '2026-08-05 17:30:00', '필요한 기간 동안 물품을 빌리고 싶어요.'),
    -- test29
    (216, 2, 30, TIMESTAMP '2026-08-05 09:00:00', TIMESTAMP '2026-08-06 09:00:00', TIMESTAMP '2026-08-08 18:00:00', '반납', TIMESTAMP '2026-08-05 12:00:00', TIMESTAMP '2026-08-08 17:30:00', '필요한 기간 동안 물품을 빌리고 싶어요.'),
    (217, 65, 30, TIMESTAMP '2026-04-28 09:00:00', TIMESTAMP '2026-04-29 09:00:00', TIMESTAMP '2026-05-03 18:00:00', '반납', TIMESTAMP '2026-04-28 12:00:00', TIMESTAMP '2026-05-03 17:30:00', '필요한 기간 동안 물품을 빌리고 싶어요.'),
    (218, 37, 30, TIMESTAMP '2026-11-22 09:00:00', TIMESTAMP '2026-11-23 09:00:00', TIMESTAMP '2026-11-24 18:00:00', '반납', TIMESTAMP '2026-11-22 12:00:00', TIMESTAMP '2026-11-24 17:30:00', '필요한 기간 동안 물품을 빌리고 싶어요.'),
    (219, 5, 30, TIMESTAMP '2026-10-23 09:00:00', TIMESTAMP '2026-10-24 09:00:00', TIMESTAMP '2026-10-27 18:00:00', '반납', TIMESTAMP '2026-10-23 12:00:00', TIMESTAMP '2026-10-27 17:30:00', '필요한 기간 동안 물품을 빌리고 싶어요.'),
    (220, 64, 30, TIMESTAMP '2026-06-24 09:00:00', TIMESTAMP '2026-06-25 09:00:00', TIMESTAMP '2026-07-01 18:00:00', '반납', TIMESTAMP '2026-06-24 12:00:00', TIMESTAMP '2026-07-01 17:30:00', '필요한 기간 동안 물품을 빌리고 싶어요.'),
    (221, 47, 30, TIMESTAMP '2026-05-19 09:00:00', TIMESTAMP '2026-05-20 09:00:00', TIMESTAMP '2026-05-22 18:00:00', '반납', TIMESTAMP '2026-05-19 12:00:00', TIMESTAMP '2026-05-22 17:30:00', '필요한 기간 동안 물품을 빌리고 싶어요.'),
    (222, 42, 30, TIMESTAMP '2026-11-16 09:00:00', TIMESTAMP '2026-11-17 09:00:00', TIMESTAMP '2026-11-21 18:00:00', '반납', TIMESTAMP '2026-11-16 12:00:00', TIMESTAMP '2026-11-21 17:30:00', '필요한 기간 동안 물품을 빌리고 싶어요.'),
    (223, 18, 30, TIMESTAMP '2026-10-12 09:00:00', TIMESTAMP '2026-10-13 09:00:00', TIMESTAMP '2026-10-14 18:00:00', '반납', TIMESTAMP '2026-10-12 12:00:00', TIMESTAMP '2026-10-14 17:30:00', '필요한 기간 동안 물품을 빌리고 싶어요.'),
    (224, 9, 30, TIMESTAMP '2026-08-19 09:00:00', TIMESTAMP '2026-08-20 09:00:00', TIMESTAMP '2026-08-23 18:00:00', '반납', TIMESTAMP '2026-08-19 12:00:00', TIMESTAMP '2026-08-23 17:30:00', '필요한 기간 동안 물품을 빌리고 싶어요.'),
    (225, 1, 30, TIMESTAMP '2026-05-03 09:00:00', TIMESTAMP '2026-05-04 09:00:00', TIMESTAMP '2026-05-10 18:00:00', '반납', TIMESTAMP '2026-05-03 12:00:00', TIMESTAMP '2026-05-10 17:30:00', '필요한 기간 동안 물품을 빌리고 싶어요.'),
    -- test30
    (226, 1, 31, TIMESTAMP '2026-05-10 09:00:00', TIMESTAMP '2026-05-11 09:00:00', TIMESTAMP '2026-05-13 18:00:00', '반납', TIMESTAMP '2026-05-10 12:00:00', TIMESTAMP '2026-05-13 17:30:00', '필요한 기간 동안 물품을 빌리고 싶어요.'),
    (227, 42, 31, TIMESTAMP '2026-11-27 09:00:00', TIMESTAMP '2026-11-28 09:00:00', TIMESTAMP '2026-12-02 18:00:00', '반납', TIMESTAMP '2026-11-27 12:00:00', TIMESTAMP '2026-12-02 17:30:00', '필요한 기간 동안 물품을 빌리고 싶어요.'),
    (228, 30, 31, TIMESTAMP '2026-10-02 09:00:00', TIMESTAMP '2026-10-03 09:00:00', TIMESTAMP '2026-10-04 18:00:00', '반납', TIMESTAMP '2026-10-02 12:00:00', TIMESTAMP '2026-10-04 17:30:00', '필요한 기간 동안 물품을 빌리고 싶어요.'),
    (229, 44, 31, TIMESTAMP '2026-06-27 09:00:00', TIMESTAMP '2026-06-28 09:00:00', TIMESTAMP '2026-07-01 18:00:00', '반납', TIMESTAMP '2026-06-27 12:00:00', TIMESTAMP '2026-07-01 17:30:00', '필요한 기간 동안 물품을 빌리고 싶어요.'),
    (230, 87, 31, TIMESTAMP '2026-05-14 09:00:00', TIMESTAMP '2026-05-15 09:00:00', TIMESTAMP '2026-05-21 18:00:00', '반납', TIMESTAMP '2026-05-14 12:00:00', TIMESTAMP '2026-05-21 17:30:00', '필요한 기간 동안 물품을 빌리고 싶어요.'),
    (231, 5, 31, TIMESTAMP '2026-11-16 09:00:00', TIMESTAMP '2026-11-17 09:00:00', TIMESTAMP '2026-11-19 18:00:00', '반납', TIMESTAMP '2026-11-16 12:00:00', TIMESTAMP '2026-11-19 17:30:00', '필요한 기간 동안 물품을 빌리고 싶어요.'),
    (232, 2, 31, TIMESTAMP '2026-09-18 09:00:00', TIMESTAMP '2026-09-19 09:00:00', TIMESTAMP '2026-09-23 18:00:00', '반납', TIMESTAMP '2026-09-18 12:00:00', TIMESTAMP '2026-09-23 17:30:00', '필요한 기간 동안 물품을 빌리고 싶어요.'),
    (233, 83, 31, TIMESTAMP '2026-07-14 09:00:00', TIMESTAMP '2026-07-15 09:00:00', TIMESTAMP '2026-07-16 18:00:00', '반납', TIMESTAMP '2026-07-14 12:00:00', TIMESTAMP '2026-07-16 17:30:00', '필요한 기간 동안 물품을 빌리고 싶어요.'),
    (234, 18, 31, TIMESTAMP '2026-04-06 09:00:00', TIMESTAMP '2026-04-07 09:00:00', TIMESTAMP '2026-04-10 18:00:00', '반납', TIMESTAMP '2026-04-06 12:00:00', TIMESTAMP '2026-04-10 17:30:00', '필요한 기간 동안 물품을 빌리고 싶어요.'),
    (235, 26, 31, TIMESTAMP '2026-11-16 09:00:00', TIMESTAMP '2026-11-17 09:00:00', TIMESTAMP '2026-11-23 18:00:00', '반납', TIMESTAMP '2026-11-16 12:00:00', TIMESTAMP '2026-11-23 17:30:00', '필요한 기간 동안 물품을 빌리고 싶어요.');

-- 17. 물품 90개의 추가 후기 160건 (7건씩 8개, 2건씩 22개, 1건씩 60개)
INSERT INTO review (member_id, item_id, rental_id, content, rating)
VALUES
    -- test6
    (7, 24, 76, '필요한 작업이 있어서 며칠 빌렸어요. 필요한 기간만 빌려 쓸 수 있어서 부담이 적었어요.', 4),
    (7, 50, 77, '일정에 맞춰 며칠 빌렸어요. 사용 순서를 미리 알려주셔서 준비 시간을 아꼈어요.', 5),
    (7, 75, 78, '집 정리할 때 써봤어요. 받기 전에 크기와 구성품을 미리 확인하면 좋을 것 같아요.', 3),
    -- test7
    (8, 96, 79, '일정에 맞춰 며칠 빌렸어요. 처음에는 사용법을 익히는 데 시간이 조금 걸렸어요.', 3),
    (8, 11, 80, '야외에서 며칠 사용했어요. 구성품을 받는 자리에서 확인할 수 있어 편했어요.', 5),
    (8, 65, 81, '집에서 필요한 작업을 할 때 썼어요. 며칠 써 봤는데 작동이나 사용 상태에 문제 없었어요.', 5),
    -- test8
    (9, 94, 82, '외출 준비에 잠깐 사용했어요. 사용 순서를 미리 알려주셔서 준비 시간을 아꼈어요.', 4),
    (9, 48, 83, '주말에 필요해서 이용했어요. 받아 보니 관리 상태가 깔끔해서 바로 쓸 수 있었어요.', 5),
    (9, 51, 84, '주말 야외 일정에 챙겨 갔어요. 구성품을 받는 자리에서 확인할 수 있어 편했어요.', 5),
    -- test9
    (10, 33, 85, '운동할 때 며칠 빌려 썼어요. 받고 반납하는 시간이 잘 맞아서 일정에 지장이 없었어요.', 5),
    (10, 46, 86, '주말에 필요해서 이용했어요. 구성품을 받는 자리에서 확인할 수 있어 편했어요.', 5),
    (10, 8, 87, '주말에 취미로 조금씩 써봤어요. 받고 반납하는 시간이 잘 맞아서 일정에 지장이 없었어요.', 5),
    -- test10
    (11, 49, 88, '주말에 필요해서 이용했어요. 필요한 기간만 빌려 쓸 수 있어서 부담이 적었어요.', 4),
    (11, 27, 89, '필요한 작업이 있어서 며칠 빌렸어요. 며칠 써 봤는데 작동이나 사용 상태에 문제 없었어요.', 5),
    (11, 85, 90, '구매하기 전에 먼저 사용해 봤어요. 구성품을 받는 자리에서 확인할 수 있어 편했어요.', 4),
    -- test11
    (12, 16, 91, '야외에서 며칠 사용했어요. 받기 전에 크기와 구성품을 미리 확인하면 좋을 것 같아요.', 3),
    (12, 86, 92, '집에서 시간 날 때 사용했어요. 필요한 기간만 빌려 쓸 수 있어서 부담이 적었어요.', 5),
    (12, 6, 93, '처음 하는 운동에 써봤어요. 처음 써보는 물건인데 설명이 쉬워서 금방 익숙해졌어요.', 4),
    (12, 97, 94, '주말에 필요해서 이용했어요. 받아 보니 관리 상태가 깔끔해서 바로 쓸 수 있었어요.', 5),
    (12, 10, 95, '주말에 필요해서 이용했어요. 처음 써보는 물건인데 설명이 쉬워서 금방 익숙해졌어요.', 4),
    -- test12
    (13, 95, 96, '외출 준비에 잠깐 사용했어요. 구성품을 받는 자리에서 확인할 수 있어 편했어요.', 5),
    (13, 77, 97, '주말에 운동할 때 사용했어요. 받고 반납하는 시간이 잘 맞아서 일정에 지장이 없었어요.', 5),
    (13, 82, 98, '주말에 운동할 때 사용했어요. 구성품을 받는 자리에서 확인할 수 있어 편했어요.', 4),
    (13, 10, 99, '일정에 맞춰 며칠 빌렸어요. 며칠 써 봤는데 작동이나 사용 상태에 문제 없었어요.', 4),
    (13, 36, 100, '주말에 운동할 때 사용했어요. 구성품을 받는 자리에서 확인할 수 있어 편했어요.', 5),
    -- test13
    (14, 92, 101, '주말에 취미로 조금씩 써봤어요. 필요한 기간만 빌려 쓸 수 있어서 부담이 적었어요.', 5),
    (14, 35, 102, '주말에 운동할 때 사용했어요. 사용 순서를 미리 알려주셔서 준비 시간을 아꼈어요.', 5),
    (14, 66, 103, '사용 환경을 미리 확인하고 가져갔어요. 처음 써보는 물건인데 설명이 쉬워서 금방 익숙해졌어요.', 5),
    (14, 10, 104, '일정에 맞춰 며칠 빌렸어요. 사용 순서를 미리 알려주셔서 준비 시간을 아꼈어요.', 5),
    (14, 41, 105, '집에서 시간 날 때 사용했어요. 구성품을 받는 자리에서 확인할 수 있어 편했어요.', 5),
    -- test14
    (15, 60, 106, '집에서 필요한 작업을 할 때 썼어요. 필요한 기간만 빌려 쓸 수 있어서 부담이 적었어요.', 5),
    (15, 10, 107, '외출 준비에 잠깐 사용했어요. 사용 순서를 미리 알려주셔서 준비 시간을 아꼈어요.', 5),
    (15, 69, 108, '집에서 평소에 못 하던 작업을 마쳤어요. 필요한 기간만 빌려 쓸 수 있어서 부담이 적었어요.', 4),
    (15, 45, 109, '주말에 필요해서 이용했어요. 며칠 써 봤는데 작동이나 사용 상태에 문제 없었어요.', 4),
    (15, 57, 110, '주말 야외 일정에 챙겨 갔어요. 구성품을 받는 자리에서 확인할 수 있어 편했어요.', 4),
    -- test15
    (16, 60, 111, '사용 환경을 미리 확인하고 가져갔어요. 받고 반납하는 시간이 잘 맞아서 일정에 지장이 없었어요.', 5),
    (16, 90, 112, '집에서 시간 날 때 사용했어요. 처음 써보는 물건인데 설명이 쉬워서 금방 익숙해졌어요.', 5),
    (16, 91, 113, '집에서 시간 날 때 사용했어요. 처음 써보는 물건인데 설명이 쉬워서 금방 익숙해졌어요.', 5),
    (16, 34, 114, '주말에 운동할 때 사용했어요. 필요한 기간만 빌려 쓸 수 있어서 부담이 적었어요.', 4),
    (16, 10, 115, '외출 준비에 잠깐 사용했어요. 사용 순서를 미리 알려주셔서 준비 시간을 아꼈어요.', 4),
    -- test16
    (17, 97, 116, '일정에 맞춰 며칠 빌렸어요. 받아 보니 관리 상태가 깔끔해서 바로 쓸 수 있었어요.', 5),
    (17, 44, 117, '일정에 맞춰 며칠 빌렸어요. 처음 써보는 물건인데 설명이 쉬워서 금방 익숙해졌어요.', 5),
    (17, 99, 118, '외출 준비에 잠깐 사용했어요. 받고 반납하는 시간이 잘 맞아서 일정에 지장이 없었어요.', 4),
    (17, 23, 119, '사용 환경을 미리 확인하고 가져갔어요. 사용 순서를 미리 알려주셔서 준비 시간을 아꼈어요.', 5),
    (17, 30, 120, '처음 하는 운동에 써봤어요. 필요한 기간만 빌려 쓸 수 있어서 부담이 적었어요.', 5),
    (17, 63, 121, '주말에 잠깐 필요해서 빌렸어요. 필요한 기간만 빌려 쓸 수 있어서 부담이 적었어요.', 4),
    -- test17
    (18, 73, 122, '필요한 작업이 있어서 며칠 빌렸어요. 사용 순서를 미리 알려주셔서 준비 시간을 아꼈어요.', 5),
    (18, 10, 123, '외출 준비에 잠깐 사용했어요. 며칠 써 봤는데 작동이나 사용 상태에 문제 없었어요.', 5),
    (18, 7, 124, '야외에서 며칠 사용했어요. 사진에서 확인한 상태 그대로였고 필요한 기간 동안 잘 썼어요.', 5),
    (18, 30, 125, '처음 하는 운동에 써봤어요. 사진에서 확인한 상태 그대로였고 필요한 기간 동안 잘 썼어요.', 5),
    (18, 8, 126, '구매하기 전에 먼저 사용해 봤어요. 처음 써보는 물건인데 설명이 쉬워서 금방 익숙해졌어요.', 5),
    (18, 61, 127, '집에서 필요한 작업을 할 때 썼어요. 사용 순서를 미리 알려주셔서 준비 시간을 아꼈어요.', 5),
    -- test18
    (19, 100, 128, '외출 준비에 잠깐 사용했어요. 며칠 써 봤는데 작동이나 사용 상태에 문제 없었어요.', 4),
    (19, 89, 129, '집에서 시간 날 때 사용했어요. 필요한 기간만 빌려 쓸 수 있어서 부담이 적었어요.', 5),
    (19, 54, 130, '야외에서 며칠 사용했어요. 처음 써보는 물건인데 설명이 쉬워서 금방 익숙해졌어요.', 5),
    (19, 52, 131, '캠핑 준비에 써봤어요. 사용 순서를 미리 알려주셔서 준비 시간을 아꼈어요.', 5),
    (19, 44, 132, '일정에 맞춰 며칠 빌렸어요. 며칠 써 봤는데 작동이나 사용 상태에 문제 없었어요.', 5),
    (19, 62, 133, '주말에 잠깐 필요해서 빌렸어요. 받기 전에 크기와 구성품을 미리 확인하면 좋을 것 같아요.', 3),
    -- test19
    (20, 10, 134, '외출 준비에 잠깐 사용했어요. 구성품을 받는 자리에서 확인할 수 있어 편했어요.', 5),
    (20, 78, 135, '처음 하는 운동에 써봤어요. 받아 보니 관리 상태가 깔끔해서 바로 쓸 수 있었어요.', 4),
    (20, 70, 136, '집에서 평소에 못 하던 작업을 마쳤어요. 받아 보니 관리 상태가 깔끔해서 바로 쓸 수 있었어요.', 4),
    (20, 69, 137, '집 정리할 때 써봤어요. 처음 써보는 물건인데 설명이 쉬워서 금방 익숙해졌어요.', 4),
    (20, 31, 138, '처음 하는 운동에 써봤어요. 사진에서 확인한 상태 그대로였고 필요한 기간 동안 잘 썼어요.', 5),
    (20, 30, 139, '운동할 때 며칠 빌려 썼어요. 필요한 기간만 빌려 쓸 수 있어서 부담이 적었어요.', 5),
    -- test20
    (21, 28, 140, '집에서 평소에 못 하던 작업을 마쳤어요. 사진에서 확인한 상태 그대로였고 필요한 기간 동안 잘 썼어요.', 4),
    (21, 44, 141, '일정에 맞춰 며칠 빌렸어요. 사진에서 확인한 상태 그대로였고 필요한 기간 동안 잘 썼어요.', 5),
    (21, 37, 142, '구매하기 전에 먼저 사용해 봤어요. 처음 써보는 물건인데 설명이 쉬워서 금방 익숙해졌어요.', 5),
    (21, 70, 143, '집 정리할 때 써봤어요. 받고 반납하는 시간이 잘 맞아서 일정에 지장이 없었어요.', 5),
    (21, 67, 144, '사용 환경을 미리 확인하고 가져갔어요. 필요한 기간만 빌려 쓸 수 있어서 부담이 적었어요.', 5),
    (21, 43, 145, '구매하기 전에 먼저 사용해 봤어요. 구성품을 받는 자리에서 확인할 수 있어 편했어요.', 5),
    -- test21
    (22, 18, 146, '사용 환경을 미리 확인하고 가져갔어요. 받아 보니 관리 상태가 깔끔해서 바로 쓸 수 있었어요.', 5),
    (22, 77, 147, '주말에 운동할 때 사용했어요. 처음 써보는 물건인데 설명이 쉬워서 금방 익숙해졌어요.', 4),
    (22, 30, 148, '처음 하는 운동에 써봤어요. 사진에서 확인한 상태 그대로였고 필요한 기간 동안 잘 썼어요.', 4),
    (22, 20, 149, '집에서 필요한 작업을 할 때 썼어요. 필요한 기간만 빌려 쓸 수 있어서 부담이 적었어요.', 5),
    (22, 9, 150, '주말 야외 일정에 챙겨 갔어요. 처음 써보는 물건인데 설명이 쉬워서 금방 익숙해졌어요.', 5),
    (22, 37, 151, '주말에 취미로 조금씩 써봤어요. 사용 순서를 미리 알려주셔서 준비 시간을 아꼈어요.', 5),
    (22, 71, 152, '집 정리할 때 써봤어요. 필요한 기간만 빌려 쓸 수 있어서 부담이 적었어요.', 5),
    (22, 95, 153, '일정에 맞춰 며칠 빌렸어요. 사용감이 조금 있었지만 필요한 용도로 잘 썼어요.', 3),
    -- test22
    (23, 18, 154, '주말에 잠깐 필요해서 빌렸어요. 받고 반납하는 시간이 잘 맞아서 일정에 지장이 없었어요.', 4),
    (23, 37, 155, '주말에 취미로 조금씩 써봤어요. 사진에서 확인한 상태 그대로였고 필요한 기간 동안 잘 썼어요.', 5),
    (23, 50, 156, '외출 준비에 잠깐 사용했어요. 필요한 기간만 빌려 쓸 수 있어서 부담이 적었어요.', 5),
    (23, 38, 157, '주말에 취미로 조금씩 써봤어요. 처음 써보는 물건인데 설명이 쉬워서 금방 익숙해졌어요.', 4),
    (23, 89, 158, '집에서 시간 날 때 사용했어요. 처음 써보는 물건인데 설명이 쉬워서 금방 익숙해졌어요.', 5),
    (23, 1, 159, '주말 야외 일정에 챙겨 갔어요. 사진에서 확인한 상태 그대로였고 필요한 기간 동안 잘 썼어요.', 5),
    (23, 84, 160, '운동할 때 며칠 빌려 썼어요. 사진에서 확인한 상태 그대로였고 필요한 기간 동안 잘 썼어요.', 5),
    (23, 52, 161, '주말 야외 일정에 챙겨 갔어요. 구성품을 받는 자리에서 확인할 수 있어 편했어요.', 5),
    -- test23
    (24, 5, 162, '집 정리할 때 써봤어요. 사진에서 확인한 상태 그대로였고 필요한 기간 동안 잘 썼어요.', 5),
    (24, 76, 163, '집에서 평소에 못 하던 작업을 마쳤어요. 오래 쓰기에는 조금 아쉬웠지만 짧게 빌리기에는 충분했어요.', 3),
    (24, 44, 164, '일정에 맞춰 며칠 빌렸어요. 구성품을 받는 자리에서 확인할 수 있어 편했어요.', 5),
    (24, 2, 165, '주말에 잠깐 필요해서 빌렸어요. 받아 보니 관리 상태가 깔끔해서 바로 쓸 수 있었어요.', 5),
    (24, 37, 166, '주말에 취미로 조금씩 써봤어요. 사진에서 확인한 상태 그대로였고 필요한 기간 동안 잘 썼어요.', 4),
    (24, 39, 167, '구매하기 전에 먼저 사용해 봤어요. 필요한 기간만 빌려 쓸 수 있어서 부담이 적었어요.', 4),
    (24, 59, 168, '야외에서 며칠 사용했어요. 받고 반납하는 시간이 잘 맞아서 일정에 지장이 없었어요.', 5),
    (24, 51, 169, '야외에서 며칠 사용했어요. 사용 순서를 미리 알려주셔서 준비 시간을 아꼈어요.', 4),
    -- test24
    (25, 98, 170, '일정에 맞춰 며칠 빌렸어요. 사진에서 확인한 상태 그대로였고 필요한 기간 동안 잘 썼어요.', 5),
    (25, 79, 171, '운동할 때 며칠 빌려 썼어요. 받고 반납하는 시간이 잘 맞아서 일정에 지장이 없었어요.', 5),
    (25, 2, 172, '주말에 잠깐 필요해서 빌렸어요. 며칠 써 봤는데 작동이나 사용 상태에 문제 없었어요.', 5),
    (25, 30, 173, '처음 하는 운동에 써봤어요. 기대했던 것보다 무게감이 있었지만 쓰는 데는 괜찮았어요.', 3),
    (25, 44, 174, '주말에 필요해서 이용했어요. 구성품을 받는 자리에서 확인할 수 있어 편했어요.', 4),
    (25, 29, 175, '집 정리할 때 써봤어요. 필요한 기간만 빌려 쓸 수 있어서 부담이 적었어요.', 5),
    (25, 93, 176, '외출 준비에 잠깐 사용했어요. 받고 반납하는 시간이 잘 맞아서 일정에 지장이 없었어요.', 5),
    (25, 58, 177, '주말 야외 일정에 챙겨 갔어요. 사진에서 확인한 상태 그대로였고 필요한 기간 동안 잘 썼어요.', 5),
    -- test25
    (26, 74, 178, '집 정리할 때 써봤어요. 필요한 기간만 빌려 쓸 수 있어서 부담이 적었어요.', 4),
    (26, 59, 179, '주말 야외 일정에 챙겨 갔어요. 사진에서 확인한 상태 그대로였고 필요한 기간 동안 잘 썼어요.', 5),
    (26, 30, 180, '주말에 운동할 때 사용했어요. 받고 반납하는 시간이 잘 맞아서 일정에 지장이 없었어요.', 5),
    (26, 5, 181, '필요한 작업이 있어서 며칠 빌렸어요. 처음 써보는 물건인데 설명이 쉬워서 금방 익숙해졌어요.', 5),
    (26, 67, 182, '사용 환경을 미리 확인하고 가져갔어요. 처음 써보는 물건인데 설명이 쉬워서 금방 익숙해졌어요.', 5),
    (26, 1, 183, '캠핑 준비에 써봤어요. 필요한 기간만 빌려 쓸 수 있어서 부담이 적었어요.', 5),
    (26, 80, 184, '운동할 때 며칠 빌려 썼어요. 필요한 기간만 빌려 쓸 수 있어서 부담이 적었어요.', 4),
    (26, 55, 185, '캠핑 준비에 써봤어요. 받고 반납하는 시간이 잘 맞아서 일정에 지장이 없었어요.', 4),
    -- test26
    (27, 37, 186, '집에서 시간 날 때 사용했어요. 처음 써보는 물건인데 설명이 쉬워서 금방 익숙해졌어요.', 4),
    (27, 1, 187, '야외에서 며칠 사용했어요. 며칠 써 봤는데 작동이나 사용 상태에 문제 없었어요.', 5),
    (27, 4, 188, '집에서 평소에 못 하던 작업을 마쳤어요. 처음에는 사용법을 익히는 데 시간이 조금 걸렸어요.', 3),
    (27, 5, 189, '필요한 작업이 있어서 며칠 빌렸어요. 받아 보니 관리 상태가 깔끔해서 바로 쓸 수 있었어요.', 5),
    (27, 2, 190, '주말에 잠깐 필요해서 빌렸어요. 사용 순서를 미리 알려주셔서 준비 시간을 아꼈어요.', 4),
    (27, 72, 191, '필요한 작업이 있어서 며칠 빌렸어요. 며칠 써 봤는데 작동이나 사용 상태에 문제 없었어요.', 5),
    (27, 18, 192, '사용 환경을 미리 확인하고 가져갔어요. 필요한 기간만 빌려 쓸 수 있어서 부담이 적었어요.', 5),
    (27, 98, 193, '주말에 필요해서 이용했어요. 받고 반납하는 시간이 잘 맞아서 일정에 지장이 없었어요.', 5),
    (27, 68, 194, '주말에 잠깐 필요해서 빌렸어요. 사용 순서를 미리 알려주셔서 준비 시간을 아꼈어요.', 4),
    (27, 81, 195, '처음 하는 운동에 써봤어요. 사용감이 조금 있었지만 필요한 용도로 잘 썼어요.', 3),
    -- test27
    (28, 56, 196, '야외에서 며칠 사용했어요. 며칠 써 봤는데 작동이나 사용 상태에 문제 없었어요.', 4),
    (28, 1, 197, '주말 야외 일정에 챙겨 갔어요. 필요한 기간만 빌려 쓸 수 있어서 부담이 적었어요.', 4),
    (28, 5, 198, '집 정리할 때 써봤어요. 받아 보니 관리 상태가 깔끔해서 바로 쓸 수 있었어요.', 5),
    (28, 35, 199, '처음 하는 운동에 써봤어요. 며칠 써 봤는데 작동이나 사용 상태에 문제 없었어요.', 5),
    (28, 68, 200, '집에서 필요한 작업을 할 때 썼어요. 처음 써보는 물건인데 설명이 쉬워서 금방 익숙해졌어요.', 4),
    (28, 3, 201, '집에서 필요한 작업을 할 때 썼어요. 받기 전에 크기와 구성품을 미리 확인하면 좋을 것 같아요.', 3),
    (28, 18, 202, '집에서 필요한 작업을 할 때 썼어요. 받고 반납하는 시간이 잘 맞아서 일정에 지장이 없었어요.', 5),
    (28, 44, 203, '주말에 필요해서 이용했어요. 필요한 기간만 빌려 쓸 수 있어서 부담이 적었어요.', 5),
    (28, 88, 204, '구매하기 전에 먼저 사용해 봤어요. 구성품을 받는 자리에서 확인할 수 있어 편했어요.', 4),
    (28, 2, 205, '주말에 잠깐 필요해서 빌렸어요. 사진에서 확인한 상태 그대로였고 필요한 기간 동안 잘 썼어요.', 4),
    -- test28
    (29, 88, 206, '주말에 취미로 조금씩 써봤어요. 구성품을 받는 자리에서 확인할 수 있어 편했어요.', 5),
    (29, 1, 207, '주말 야외 일정에 챙겨 갔어요. 사진에서 확인한 상태 그대로였고 필요한 기간 동안 잘 썼어요.', 5),
    (29, 18, 208, '사용 환경을 미리 확인하고 가져갔어요. 처음 써보는 물건인데 설명이 쉬워서 금방 익숙해졌어요.', 5),
    (29, 80, 209, '운동할 때 며칠 빌려 썼어요. 처음 써보는 물건인데 설명이 쉬워서 금방 익숙해졌어요.', 4),
    (29, 37, 210, '집에서 시간 날 때 사용했어요. 구성품을 받는 자리에서 확인할 수 있어 편했어요.', 4),
    (29, 17, 211, '야외에서 며칠 사용했어요. 사진에서 확인한 상태 그대로였고 필요한 기간 동안 잘 썼어요.', 5),
    (29, 93, 212, '외출 준비에 잠깐 사용했어요. 처음 써보는 물건인데 설명이 쉬워서 금방 익숙해졌어요.', 4),
    (29, 5, 213, '집에서 평소에 못 하던 작업을 마쳤어요. 필요한 기간만 빌려 쓸 수 있어서 부담이 적었어요.', 4),
    (29, 53, 214, '캠핑 준비에 써봤어요. 받아 보니 관리 상태가 깔끔해서 바로 쓸 수 있었어요.', 4),
    (29, 2, 215, '사용 환경을 미리 확인하고 가져갔어요. 처음 써보는 물건인데 설명이 쉬워서 금방 익숙해졌어요.', 4),
    -- test29
    (30, 2, 216, '사용 환경을 미리 확인하고 가져갔어요. 며칠 써 봤는데 작동이나 사용 상태에 문제 없었어요.', 5),
    (30, 65, 217, '주말에 잠깐 필요해서 빌렸어요. 며칠 써 봤는데 작동이나 사용 상태에 문제 없었어요.', 5),
    (30, 37, 218, '집에서 시간 날 때 사용했어요. 받고 반납하는 시간이 잘 맞아서 일정에 지장이 없었어요.', 5),
    (30, 5, 219, '집 정리할 때 써봤어요. 받고 반납하는 시간이 잘 맞아서 일정에 지장이 없었어요.', 5),
    (30, 64, 220, '집에서 필요한 작업을 할 때 썼어요. 처음에는 사용법을 익히는 데 시간이 조금 걸렸어요.', 2),
    (30, 47, 221, '주말에 필요해서 이용했어요. 며칠 써 봤는데 작동이나 사용 상태에 문제 없었어요.', 4),
    (30, 42, 222, '구매하기 전에 먼저 사용해 봤어요. 처음 써보는 물건인데 설명이 쉬워서 금방 익숙해졌어요.', 4),
    (30, 18, 223, '집에서 필요한 작업을 할 때 썼어요. 필요한 기간만 빌려 쓸 수 있어서 부담이 적었어요.', 4),
    (30, 9, 224, '주말 야외 일정에 챙겨 갔어요. 사용감이 조금 있었지만 필요한 용도로 잘 썼어요.', 3),
    (30, 1, 225, '주말 야외 일정에 챙겨 갔어요. 받고 반납하는 시간이 잘 맞아서 일정에 지장이 없었어요.', 5),
    -- test30
    (31, 1, 226, '야외에서 며칠 사용했어요. 며칠 써 봤는데 작동이나 사용 상태에 문제 없었어요.', 4),
    (31, 42, 227, '집에서 시간 날 때 사용했어요. 사진에서 확인한 상태 그대로였고 필요한 기간 동안 잘 썼어요.', 5),
    (31, 30, 228, '운동할 때 며칠 빌려 썼어요. 받아 보니 관리 상태가 깔끔해서 바로 쓸 수 있었어요.', 5),
    (31, 44, 229, '주말에 필요해서 이용했어요. 며칠 써 봤는데 작동이나 사용 상태에 문제 없었어요.', 4),
    (31, 87, 230, '주말에 취미로 조금씩 써봤어요. 며칠 써 봤는데 작동이나 사용 상태에 문제 없었어요.', 5),
    (31, 5, 231, '집에서 평소에 못 하던 작업을 마쳤어요. 며칠 써 봤는데 작동이나 사용 상태에 문제 없었어요.', 5),
    (31, 2, 232, '주말에 잠깐 필요해서 빌렸어요. 필요한 기간만 빌려 쓸 수 있어서 부담이 적었어요.', 5),
    (31, 83, 233, '주말에 운동할 때 사용했어요. 사진에서 확인한 상태 그대로였고 필요한 기간 동안 잘 썼어요.', 4),
    (31, 18, 234, '사용 환경을 미리 확인하고 가져갔어요. 기대했던 것보다 무게감이 있었지만 쓰는 데는 괜찮았어요.', 3),
    (31, 26, 235, '필요한 작업이 있어서 며칠 빌렸어요. 사진에서 확인한 상태 그대로였고 필요한 기간 동안 잘 썼어요.', 5);

-- 데모 회원의 주소를 부평동 소재 아파트로 통일합니다. 상세주소는 입력하지 않습니다.
UPDATE member
SET postcode = '21357',
    road_address = '인천광역시 부평구 길주남로10번길 21',
    detail_address = '';

-- 예시 ID 다음 번호부터 실제 등록에 사용합니다.
ALTER TABLE member ALTER COLUMN id RESTART WITH 32;
ALTER TABLE category ALTER COLUMN category_id RESTART WITH 7;
ALTER TABLE item ALTER COLUMN item_id RESTART WITH 101;
ALTER TABLE rental ALTER COLUMN rental_id RESTART WITH 236;
