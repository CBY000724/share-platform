# 동네 빌림 | 이웃 간 물품 대여 서비스

[**AWS 배포 사이트 열기**](http://3.107.160.117:8082/) · [팀 통합 브랜치](https://github.com/CBY000724/share-platform/tree/develop) · [후기 작업 브랜치](https://github.com/CBY000724/share-platform/tree/feature/review-new)

캠핑용품이나 공구처럼 가끔만 쓰는 물건을 매번 사지 않고, 필요한 기간만큼 이웃에게 빌릴 수 있도록 만든 4인 팀 프로젝트입니다.

**이용 흐름:** 물품 검색 → 대여 신청 → 소유자 승인 → 결제 → 이용·반납 → 후기 작성

이 문서는 팀 전체 서비스 중 [문승현(`kbh31506-cmd`)](https://github.com/kbh31506-cmd)이 기여한 **후기·찜·토스페이먼츠 연동**을 중심으로 정리했습니다.

### 내 담당 코드 바로가기

[후기 작성](project/src/main/java/com/example/project/review/service/ReviewService.java) · [기간별 평점](project/src/main/resources/static/js/review/review-summary.js) · [테스트 결제](project/src/main/java/com/example/project/payment/service/RentalPaymentService.java) · [찜 목록 PR #130](https://github.com/CBY000724/share-platform/pull/130)

## 담당 기능

| 담당 | 구현 내용 | 변경 기록 |
| --- | --- | --- |
| 후기 작성과 권한 검사 | 본인이 빌려 반납한 건만 후기 작성이 가능하도록 확인했습니다. 작성자와 물품은 검증한 대여 기록에서 가져오고, 본인이 쓴 후기만 수정·삭제할 수 있게 했습니다. | [후기 작성·수정·삭제](https://github.com/CBY000724/share-platform/commit/bc2fab7c), [대여 건당 한 건 제한](https://github.com/CBY000724/share-platform/commit/97bccd2d) |
| 기간별 평점과 후기 목록 | 전체·최근 30일·최근 6개월의 평균 별점과 후기 수를 조회할 수 있도록 했습니다. 오래전에 반납한 물건의 후기를 오늘 썼더라도 최근 사용 상태에 반영하지 않도록, 작성일 대신 **실제 반납일**을 기준으로 삼았습니다. | [기간 조회 · PR #144](https://github.com/CBY000724/share-platform/pull/144) |
| 내 후기·찜 목록 | 물품별 후기와 내 후기의 진입 경로를 나누고 후기 목록에 페이지 이동을 추가했습니다. 찜은 카테고리별로 조회하며, 본인이 등록한 물품은 찜할 수 없게 했습니다. | [후기 페이지 이동](https://github.com/CBY000724/share-platform/commit/1800396a), [찜 제한](https://github.com/CBY000724/share-platform/commit/fe249e9c), [찜 화면 · PR #130](https://github.com/CBY000724/share-platform/pull/130) |
| 토스페이먼츠 테스트 결제 | 결제창을 연동하고, 카드 인증 후 서버가 주문번호와 금액을 확인해 승인 API를 호출하도록 구현했습니다. 승인 결과를 확인한 뒤 대여 상태를 바꿉니다. 로컬 발표용 시연 프로필은 별도로 추가했습니다. | [결제창·서버 승인 연동](https://github.com/CBY000724/share-platform/commit/2cedd106), [시연 모드 · PR #141](https://github.com/CBY000724/share-platform/pull/141) |

## 트러블슈팅

### 1. 마지막으로 고른 기간의 평점만 표시

**문제:** ‘최근 30일’을 누른 직후 ‘최근 6개월’을 누르면, 먼저 보낸 30일 응답이 늦게 도착해 6개월 결과를 덮을 수 있습니다. 선택된 버튼과 실제 별점·후기 수가 달라지는 경우입니다.

**해결:** 버튼을 누를 때마다 요청 번호를 증가시키고, 가장 최근에 보낸 요청의 응답만 화면에 반영했습니다. 오래된 응답은 성공이든 오류든 무시합니다. 평점과 후기 목록에 같은 방식으로 적용했습니다.

[평점 요약 코드](project/src/main/resources/static/js/review/review-summary.js) · [후기 목록 코드](project/src/main/resources/static/js/review/review-list.js)

### 2. 같은 대여 건에 후기가 두 번 저장되는 상황 방지

**문제:** 서버가 등록 전에 기존 후기를 조회하더라도, 거의 동시에 들어온 두 요청은 모두 ‘작성된 후기 없음’으로 판단할 수 있습니다.

**해결:** 서버의 사전 확인에 더해 후기 테이블의 `rental_id`에 유일 제약을 적용했습니다. 같은 대여 번호로 두 요청이 저장을 시도해도 DB에는 한 건만 남습니다.

[후기 작성 서비스](project/src/main/java/com/example/project/review/service/ReviewService.java) · [DB 유일 제약](project/src/main/java/com/example/project/review/entity/ReviewEntity.java)

### 3. 결제가 끝난 주문을 다른 탭에서 다시 처리하지 않음

**문제:** 같은 주문을 두 탭에 열면 한쪽에서 결제가 끝나도 다른 쪽에는 결제 버튼이 남을 수 있습니다. 같은 승인 요청이 다시 들어오는 경우도 있습니다.

**해결:** 결제창을 열기 전에 서버가 저장된 대여 상태를 다시 확인합니다. 이미 승인된 주문에 동일한 승인 요청이 들어오면 토스페이먼츠에 다시 보내지 않고 기존 완료 결과를 반환합니다. 같은 요청을 두 번 보내도 결제사 승인 호출이 한 번인지 확인하는 테스트 코드가 있습니다.

[결제 서비스](project/src/main/java/com/example/project/payment/service/RentalPaymentService.java) · [중복 승인 테스트 코드](project/src/test/java/com/example/project/payment/RentalPaymentTests.java)

## 기술 스택과 실행 환경

| 구분 | 기술 |
| --- | --- |
| 애플리케이션 | Java 25, Spring Boot, Spring MVC, Spring Security, Spring Data JPA |
| 화면 | Thymeleaf, HTML/CSS, JavaScript Fetch |
| 빌드·테스트 | Gradle Wrapper, JUnit, Spring 테스트 |
| 결제 연동 | 토스페이먼츠 테스트 결제창·승인 API |

- **AWS 배포:** [동네 빌림](http://3.107.160.117:8082/)의 공개 홈페이지에서 서비스를 확인할 수 있습니다.
- **Docker 배포 설정:** 팀 통합 브랜치에 [Dockerfile](https://github.com/CBY000724/share-platform/blob/develop/project/Dockerfile)이 있습니다. 이 파일은 Render 시연용으로 작성되었으며, Java 25로 애플리케이션을 빌드하고 H2로 실행합니다.
- **로컬 실행:** `feature/review-new`는 기본 `payment-demo` 프로필과 H2 인메모리 DB를 사용합니다. 아래 로컬 실행에는 Docker나 별도 DB 설치가 필요하지 않습니다.

## 팀 전체 기능

| 기능 | 할 수 있는 일 |
| --- | --- |
| 회원·마이페이지 | 회원가입과 로그인, 내 물품·대여 내역·후기·찜 확인 |
| 물품 | 키워드와 카테고리로 검색, 물품 등록·수정, 상세 정보 확인 |
| 대여·채팅 | 대여 기간 신청, 소유자의 승인·거절, 대여 건별 메시지, 반납 처리 |
| 후기·찜 | 반납한 물품에 후기 작성, 기간별 평점·후기 조회, 관심 물품 저장 |
| 결제 | 승인된 대여 건에서 토스페이먼츠 테스트 결제창 연동과 결제 완료 후 상태 변경 |
| 관리자 | 회원 검색·이용 정지 및 해제, 대여 내역 확인 |

## 로컬에서 실행

**JDK 25**가 필요합니다. 기존에 받아 둔 저장소가 없다면 작업 브랜치로 내려받습니다.

```text
git clone --branch feature/review-new https://github.com/CBY000724/share-platform.git
cd share-platform/project
```

Windows PowerShell:

```powershell
java -version
.\gradlew.bat bootRun
```

macOS / Linux:

```bash
java -version
bash ./gradlew bootRun
```

- 서버가 시작되면 [http://localhost:8080](http://localhost:8080)에서 사이트를 엽니다. 후기 확인은 물품 상세에서 ‘전체’, ‘최근 30일’, ‘최근 6개월’을 바꿔 보면 됩니다. 선택한 기간에 해당하는 후기가 없으면 ‘해당 기간 후기 없음’이 표시됩니다.
- H2 인메모리 DB는 앱을 재시작하면 초기 데이터로 돌아갑니다. 화면에서 작성한 데이터는 재시작 뒤 남지 않습니다.
- 이 브랜치의 기본 프로필은 `payment-demo`입니다. H2 인메모리 환경에서 결제 시연을 할 수 있으며 실제 카드 청구는 하지 않습니다.
- 테스트 실행 명령은 Windows에서 `.\gradlew.bat test`, macOS/Linux에서 `bash ./gradlew test`입니다.

팀의 브랜치·코딩 규칙은 기존 [협업 가이드](project/README.md)를 참고하세요.

<details>
<summary>후기 관련 조회 경로</summary>


| 경로 | 응답 |
| --- | --- |
| `GET /items/item/{id}` | 물품 상세 |
| `GET /reviews/items/{itemId}` | 물품 후기 전체 화면 |
| `GET /api/items/{itemId}/review-summary?period=DAYS_30` | 기간별 후기 수와 평균 별점(JSON) |
| `GET /api/items/{itemId}/reviews?period=MONTHS_6&page=1` | 기간별 후기 목록(HTML 조각) |
| `GET /reviews/my`, `GET /member/me/favorites` | 로그인한 회원의 후기와 찜 |

</details>

