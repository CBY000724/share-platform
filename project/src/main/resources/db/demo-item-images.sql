-- 기존 DB의 예시 물품에 생성 이미지를 연결합니다. 테이블과 회원·대여·후기를 삭제하지 않습니다.
-- 직접 등록한 사진을 유지하도록 이미지가 비어 있거나 기본 임시 이미지인 예시 물품만 갱신합니다.
-- data.sql 전체 재실행 대신 H2 콘솔에서 이 파일만 실행할 수 있습니다. 여러 번 실행해도 중복 등록되지 않습니다.

UPDATE item SET image_url = '/images/items/two-person-tent.png'
WHERE title = '2인용 텐트 주말 대여'
  AND member_id IN (SELECT id FROM member WHERE username IN ('test1', 'test2', 'test3', 'test4', 'test5'))
  AND (image_url IS NULL OR TRIM(image_url) = '' OR image_url LIKE 'https://placehold.co/%');

UPDATE item SET image_url = '/images/items/mirrorless-camera.png'
WHERE title = '미러리스 카메라 대여'
  AND member_id IN (SELECT id FROM member WHERE username IN ('test1', 'test2', 'test3', 'test4', 'test5'))
  AND (image_url IS NULL OR TRIM(image_url) = '' OR image_url LIKE 'https://placehold.co/%');

UPDATE item SET image_url = '/images/items/bluetooth-speaker.png'
WHERE title = '블루투스 스피커 빌려드려요'
  AND member_id IN (SELECT id FROM member WHERE username IN ('test1', 'test2', 'test3', 'test4', 'test5'))
  AND (image_url IS NULL OR TRIM(image_url) = '' OR image_url LIKE 'https://placehold.co/%');

UPDATE item SET image_url = '/images/items/wood-folding-table.png'
WHERE title = '원목 접이식 테이블 대여'
  AND member_id IN (SELECT id FROM member WHERE username IN ('test1', 'test2', 'test3', 'test4', 'test5'))
  AND (image_url IS NULL OR TRIM(image_url) = '' OR image_url LIKE 'https://placehold.co/%');

UPDATE item SET image_url = '/images/items/cordless-drill.png'
WHERE title = '전동 드릴 세트 빌려드려요'
  AND member_id IN (SELECT id FROM member WHERE username IN ('test1', 'test2', 'test3', 'test4', 'test5'))
  AND (image_url IS NULL OR TRIM(image_url) = '' OR image_url LIKE 'https://placehold.co/%');

UPDATE item SET image_url = '/images/items/bicycle-helmet.png'
WHERE title = '자전거 헬멧 대여'
  AND member_id IN (SELECT id FROM member WHERE username IN ('test1', 'test2', 'test3', 'test4', 'test5'))
  AND (image_url IS NULL OR TRIM(image_url) = '' OR image_url LIKE 'https://placehold.co/%');

UPDATE item SET image_url = '/images/items/camping-lantern.png'
WHERE title = '캠핑 랜턴 하루 대여'
  AND member_id IN (SELECT id FROM member WHERE username IN ('test1', 'test2', 'test3', 'test4', 'test5'))
  AND (image_url IS NULL OR TRIM(image_url) = '' OR image_url LIKE 'https://placehold.co/%');

UPDATE item SET image_url = '/images/items/baking-tools.png'
WHERE title = '홈베이킹 도구 세트 대여'
  AND member_id IN (SELECT id FROM member WHERE username IN ('test1', 'test2', 'test3', 'test4', 'test5'))
  AND (image_url IS NULL OR TRIM(image_url) = '' OR image_url LIKE 'https://placehold.co/%');

UPDATE item SET image_url = '/images/items/camping-chair.png'
WHERE title = '캠핑 의자 빌려드려요'
  AND member_id IN (SELECT id FROM member WHERE username IN ('test1', 'test2', 'test3', 'test4', 'test5'))
  AND (image_url IS NULL OR TRIM(image_url) = '' OR image_url LIKE 'https://placehold.co/%');

UPDATE item SET image_url = '/images/items/board-game.png'
WHERE title = '보드게임 주말 대여'
  AND member_id IN (SELECT id FROM member WHERE username IN ('test1', 'test2', 'test3', 'test4', 'test5'))
  AND (image_url IS NULL OR TRIM(image_url) = '' OR image_url LIKE 'https://placehold.co/%');

UPDATE item SET image_url = '/images/items/family-tent.png'
WHERE title = '4인용 가족 텐트 대여'
  AND member_id IN (SELECT id FROM member WHERE username IN ('test1', 'test2', 'test3', 'test4', 'test5'))
  AND (image_url IS NULL OR TRIM(image_url) = '' OR image_url LIKE 'https://placehold.co/%');

UPDATE item SET image_url = '/images/items/camping-tarp.png'
WHERE title = '캠핑 타프 세트 대여'
  AND member_id IN (SELECT id FROM member WHERE username IN ('test1', 'test2', 'test3', 'test4', 'test5'))
  AND (image_url IS NULL OR TRIM(image_url) = '' OR image_url LIKE 'https://placehold.co/%');

UPDATE item SET image_url = '/images/items/sleeping-bag-mat.png'
WHERE title = '침낭과 매트 세트 대여'
  AND member_id IN (SELECT id FROM member WHERE username IN ('test1', 'test2', 'test3', 'test4', 'test5'))
  AND (image_url IS NULL OR TRIM(image_url) = '' OR image_url LIKE 'https://placehold.co/%');

UPDATE item SET image_url = '/images/items/camping-stove.png'
WHERE title = '캠핑 버너 빌려드려요'
  AND member_id IN (SELECT id FROM member WHERE username IN ('test1', 'test2', 'test3', 'test4', 'test5'))
  AND (image_url IS NULL OR TRIM(image_url) = '' OR image_url LIKE 'https://placehold.co/%');

UPDATE item SET image_url = '/images/items/cooler-box.png'
WHERE title = '아이스박스 35L 대여'
  AND member_id IN (SELECT id FROM member WHERE username IN ('test1', 'test2', 'test3', 'test4', 'test5'))
  AND (image_url IS NULL OR TRIM(image_url) = '' OR image_url LIKE 'https://placehold.co/%');

UPDATE item SET image_url = '/images/items/camping-wagon.png'
WHERE title = '접이식 캠핑 웨건 대여'
  AND member_id IN (SELECT id FROM member WHERE username IN ('test1', 'test2', 'test3', 'test4', 'test5'))
  AND (image_url IS NULL OR TRIM(image_url) = '' OR image_url LIKE 'https://placehold.co/%');

UPDATE item SET image_url = '/images/items/hiking-backpack.png'
WHERE title = '등산 배낭 40L 대여'
  AND member_id IN (SELECT id FROM member WHERE username IN ('test1', 'test2', 'test3', 'test4', 'test5'))
  AND (image_url IS NULL OR TRIM(image_url) = '' OR image_url LIKE 'https://placehold.co/%');

UPDATE item SET image_url = '/images/items/mini-projector.png'
WHERE title = '휴대용 빔프로젝터 대여'
  AND member_id IN (SELECT id FROM member WHERE username IN ('test1', 'test2', 'test3', 'test4', 'test5'))
  AND (image_url IS NULL OR TRIM(image_url) = '' OR image_url LIKE 'https://placehold.co/%');

UPDATE item SET image_url = '/images/items/action-camera.png'
WHERE title = '액션 카메라 여행 대여'
  AND member_id IN (SELECT id FROM member WHERE username IN ('test1', 'test2', 'test3', 'test4', 'test5'))
  AND (image_url IS NULL OR TRIM(image_url) = '' OR image_url LIKE 'https://placehold.co/%');

UPDATE item SET image_url = '/images/items/camera-tripod.png'
WHERE title = '카메라 삼각대 빌려드려요'
  AND member_id IN (SELECT id FROM member WHERE username IN ('test1', 'test2', 'test3', 'test4', 'test5'))
  AND (image_url IS NULL OR TRIM(image_url) = '' OR image_url LIKE 'https://placehold.co/%');

UPDATE item SET image_url = '/images/items/tablet.png'
WHERE title = '태블릿 하루 대여'
  AND member_id IN (SELECT id FROM member WHERE username IN ('test1', 'test2', 'test3', 'test4', 'test5'))
  AND (image_url IS NULL OR TRIM(image_url) = '' OR image_url LIKE 'https://placehold.co/%');

UPDATE item SET image_url = '/images/items/power-bank.png'
WHERE title = '휴대용 보조배터리 대여'
  AND member_id IN (SELECT id FROM member WHERE username IN ('test1', 'test2', 'test3', 'test4', 'test5'))
  AND (image_url IS NULL OR TRIM(image_url) = '' OR image_url LIKE 'https://placehold.co/%');

UPDATE item SET image_url = '/images/items/wireless-microphones.png'
WHERE title = '무선 마이크 세트 대여'
  AND member_id IN (SELECT id FROM member WHERE username IN ('test1', 'test2', 'test3', 'test4', 'test5'))
  AND (image_url IS NULL OR TRIM(image_url) = '' OR image_url LIKE 'https://placehold.co/%');

UPDATE item SET image_url = '/images/items/folding-chairs.png'
WHERE title = '접이식 의자 2개 대여'
  AND member_id IN (SELECT id FROM member WHERE username IN ('test1', 'test2', 'test3', 'test4', 'test5'))
  AND (image_url IS NULL OR TRIM(image_url) = '' OR image_url LIKE 'https://placehold.co/%');

UPDATE item SET image_url = '/images/items/clothes-rack.png'
WHERE title = '행사용 이동식 행거 대여'
  AND member_id IN (SELECT id FROM member WHERE username IN ('test1', 'test2', 'test3', 'test4', 'test5'))
  AND (image_url IS NULL OR TRIM(image_url) = '' OR image_url LIKE 'https://placehold.co/%');

UPDATE item SET image_url = '/images/items/step-ladder.png'
WHERE title = '접이식 사다리 대여'
  AND member_id IN (SELECT id FROM member WHERE username IN ('test1', 'test2', 'test3', 'test4', 'test5'))
  AND (image_url IS NULL OR TRIM(image_url) = '' OR image_url LIKE 'https://placehold.co/%');

UPDATE item SET image_url = '/images/items/garment-steamer.png'
WHERE title = '스팀 다리미 빌려드려요'
  AND member_id IN (SELECT id FROM member WHERE username IN ('test1', 'test2', 'test3', 'test4', 'test5'))
  AND (image_url IS NULL OR TRIM(image_url) = '' OR image_url LIKE 'https://placehold.co/%');

UPDATE item SET image_url = '/images/items/carpet-cleaner.png'
WHERE title = '카펫 청소기 주말 대여'
  AND member_id IN (SELECT id FROM member WHERE username IN ('test1', 'test2', 'test3', 'test4', 'test5'))
  AND (image_url IS NULL OR TRIM(image_url) = '' OR image_url LIKE 'https://placehold.co/%');

UPDATE item SET image_url = '/images/items/household-toolbox.png'
WHERE title = '가정용 공구함 대여'
  AND member_id IN (SELECT id FROM member WHERE username IN ('test1', 'test2', 'test3', 'test4', 'test5'))
  AND (image_url IS NULL OR TRIM(image_url) = '' OR image_url LIKE 'https://placehold.co/%');

UPDATE item SET image_url = '/images/items/badminton-set.png'
WHERE title = '배드민턴 라켓 세트 대여'
  AND member_id IN (SELECT id FROM member WHERE username IN ('test1', 'test2', 'test3', 'test4', 'test5'))
  AND (image_url IS NULL OR TRIM(image_url) = '' OR image_url LIKE 'https://placehold.co/%');

UPDATE item SET image_url = '/images/items/tennis-racket.png'
WHERE title = '테니스 라켓 빌려드려요'
  AND member_id IN (SELECT id FROM member WHERE username IN ('test1', 'test2', 'test3', 'test4', 'test5'))
  AND (image_url IS NULL OR TRIM(image_url) = '' OR image_url LIKE 'https://placehold.co/%');

UPDATE item SET image_url = '/images/items/football-pump.png'
WHERE title = '축구공과 펌프 대여'
  AND member_id IN (SELECT id FROM member WHERE username IN ('test1', 'test2', 'test3', 'test4', 'test5'))
  AND (image_url IS NULL OR TRIM(image_url) = '' OR image_url LIKE 'https://placehold.co/%');

UPDATE item SET image_url = '/images/items/basketball.png'
WHERE title = '농구공 하루 대여'
  AND member_id IN (SELECT id FROM member WHERE username IN ('test1', 'test2', 'test3', 'test4', 'test5'))
  AND (image_url IS NULL OR TRIM(image_url) = '' OR image_url LIKE 'https://placehold.co/%');

UPDATE item SET image_url = '/images/items/yoga-set.png'
WHERE title = '요가 매트 세트 대여'
  AND member_id IN (SELECT id FROM member WHERE username IN ('test1', 'test2', 'test3', 'test4', 'test5'))
  AND (image_url IS NULL OR TRIM(image_url) = '' OR image_url LIKE 'https://placehold.co/%');

UPDATE item SET image_url = '/images/items/table-tennis-set.png'
WHERE title = '탁구 라켓 2개 세트 대여'
  AND member_id IN (SELECT id FROM member WHERE username IN ('test1', 'test2', 'test3', 'test4', 'test5'))
  AND (image_url IS NULL OR TRIM(image_url) = '' OR image_url LIKE 'https://placehold.co/%');

UPDATE item SET image_url = '/images/items/inline-skates.png'
WHERE title = '인라인 스케이트 대여'
  AND member_id IN (SELECT id FROM member WHERE username IN ('test1', 'test2', 'test3', 'test4', 'test5'))
  AND (image_url IS NULL OR TRIM(image_url) = '' OR image_url LIKE 'https://placehold.co/%');

UPDATE item SET image_url = '/images/items/acoustic-guitar.png'
WHERE title = '입문용 통기타 대여'
  AND member_id IN (SELECT id FROM member WHERE username IN ('test1', 'test2', 'test3', 'test4', 'test5'))
  AND (image_url IS NULL OR TRIM(image_url) = '' OR image_url LIKE 'https://placehold.co/%');

UPDATE item SET image_url = '/images/items/electronic-keyboard.png'
WHERE title = '전자 키보드 대여'
  AND member_id IN (SELECT id FROM member WHERE username IN ('test1', 'test2', 'test3', 'test4', 'test5'))
  AND (image_url IS NULL OR TRIM(image_url) = '' OR image_url LIKE 'https://placehold.co/%');

UPDATE item SET image_url = '/images/items/watercolor-set.png'
WHERE title = '수채화 도구 세트 대여'
  AND member_id IN (SELECT id FROM member WHERE username IN ('test1', 'test2', 'test3', 'test4', 'test5'))
  AND (image_url IS NULL OR TRIM(image_url) = '' OR image_url LIKE 'https://placehold.co/%');

UPDATE item SET image_url = '/images/items/sewing-machine.png'
WHERE title = '재봉틀 주말 대여'
  AND member_id IN (SELECT id FROM member WHERE username IN ('test1', 'test2', 'test3', 'test4', 'test5'))
  AND (image_url IS NULL OR TRIM(image_url) = '' OR image_url LIKE 'https://placehold.co/%');

UPDATE item SET image_url = '/images/items/history-books.png'
WHERE title = '한국사 도서 세트 대여'
  AND member_id IN (SELECT id FROM member WHERE username IN ('test1', 'test2', 'test3', 'test4', 'test5'))
  AND (image_url IS NULL OR TRIM(image_url) = '' OR image_url LIKE 'https://placehold.co/%');

UPDATE item SET image_url = '/images/items/telescope.png'
WHERE title = '천체 망원경 대여'
  AND member_id IN (SELECT id FROM member WHERE username IN ('test1', 'test2', 'test3', 'test4', 'test5'))
  AND (image_url IS NULL OR TRIM(image_url) = '' OR image_url LIKE 'https://placehold.co/%');

UPDATE item SET image_url = '/images/items/jigsaw-puzzle.png'
WHERE title = '퍼즐 1000피스 대여'
  AND member_id IN (SELECT id FROM member WHERE username IN ('test1', 'test2', 'test3', 'test4', 'test5'))
  AND (image_url IS NULL OR TRIM(image_url) = '' OR image_url LIKE 'https://placehold.co/%');

UPDATE item SET image_url = '/images/items/suitcase.png'
WHERE title = '여행용 캐리어 24인치 대여'
  AND member_id IN (SELECT id FROM member WHERE username IN ('test1', 'test2', 'test3', 'test4', 'test5'))
  AND (image_url IS NULL OR TRIM(image_url) = '' OR image_url LIKE 'https://placehold.co/%');

UPDATE item SET image_url = '/images/items/pet-carrier.png'
WHERE title = '반려동물 이동장 대여'
  AND member_id IN (SELECT id FROM member WHERE username IN ('test1', 'test2', 'test3', 'test4', 'test5'))
  AND (image_url IS NULL OR TRIM(image_url) = '' OR image_url LIKE 'https://placehold.co/%');

UPDATE item SET image_url = '/images/items/folding-hand-truck.png'
WHERE title = '행사용 접이식 카트 대여'
  AND member_id IN (SELECT id FROM member WHERE username IN ('test1', 'test2', 'test3', 'test4', 'test5'))
  AND (image_url IS NULL OR TRIM(image_url) = '' OR image_url LIKE 'https://placehold.co/%');

UPDATE item SET image_url = '/images/items/backdrop-stand.png'
WHERE title = '촬영 배경지 거치대 대여'
  AND member_id IN (SELECT id FROM member WHERE username IN ('test1', 'test2', 'test3', 'test4', 'test5'))
  AND (image_url IS NULL OR TRIM(image_url) = '' OR image_url LIKE 'https://placehold.co/%');

UPDATE item SET image_url = '/images/items/party-decoration.png'
WHERE title = '파티 장식 세트 대여'
  AND member_id IN (SELECT id FROM member WHERE username IN ('test1', 'test2', 'test3', 'test4', 'test5'))
  AND (image_url IS NULL OR TRIM(image_url) = '' OR image_url LIKE 'https://placehold.co/%');

UPDATE item SET image_url = '/images/items/display-easels.png'
WHERE title = '전시용 이젤 2개 대여'
  AND member_id IN (SELECT id FROM member WHERE username IN ('test1', 'test2', 'test3', 'test4', 'test5'))
  AND (image_url IS NULL OR TRIM(image_url) = '' OR image_url LIKE 'https://placehold.co/%');

UPDATE item SET image_url = '/images/items/picnic-mat.png'
WHERE title = '대형 돗자리 빌려드려요'
  AND member_id IN (SELECT id FROM member WHERE username IN ('test1', 'test2', 'test3', 'test4', 'test5'))
  AND (image_url IS NULL OR TRIM(image_url) = '' OR image_url LIKE 'https://placehold.co/%');
