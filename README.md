# 동네 빌림
### 필요한 물건을 이웃과 빌리고 나누는 물품 공유 서비스

회원이 보유한 물품을 등록하고, 필요한 사람이 일정 기간 대여할 수 있는 팀 프로젝트입니다. 물품 탐색부터 신청, 소유자 승인, 결제, 반납, 후기까지 하나의 서비스에서 관리합니다.

![Java](https://img.shields.io/badge/Java-25-ED8B00?logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-4.1.2-6DB33F?logo=springboot&logoColor=white)
![Spring Security](https://img.shields.io/badge/Spring_Security-6DB33F?logo=springsecurity&logoColor=white)
![JPA](https://img.shields.io/badge/Data_Access-Spring_Data_JPA-59666C)
![H2](https://img.shields.io/badge/Database-H2-09476B)
![Docker](https://img.shields.io/badge/Docker-2496ED?logo=docker&logoColor=white)

[서비스 접속 · AWS](http://3.107.160.117:8082) · [서비스 접속 · Render](https://share-platform-q2z0.onrender.com) · [팀 개발 규칙](project/README.md)

> 배포 주소는 시연용이며 운영 상황에 따라 접속이 제한될 수 있습니다. 시연 계정: **test1 / Test1234!**  
> 기본 설정은 시연용 인메모리 DB입니다. 서버 재시작 시 입력한 데이터가 유지되지 않으므로 실제 개인정보는 입력하지 마세요.

## 목차
- [프로젝트 소개](#프로젝트-소개)
- [시연 영상](#시연-영상)
- [주요 기능](#주요-기능)
- [팀 구성과 역할](#팀-구성과-역할)
- [구조와 기술](#구조와-기술)
- [로컬 실행](#로컬-실행)
- [Docker 실행](#docker-실행)
- [서비스 화면](#서비스-화면)
- [주요 문제 해결](#주요-문제-해결)
- [협업 방식과 개선 과제](#협업-방식과-개선-과제)

## 프로젝트 소개

| 구분 | 내용 |
| --- | --- |
| **기획 의도** | 가끔 필요한 물건을 매번 구매해야 하는 비용과 보관 부담에서 출발했습니다.<br>필요한 사람은 일정 기간 빌리고, 소유자는 사용 빈도가 낮은 물품을 공유할 수 있는 서비스를 기획했습니다. |
| **다른 서비스와의 차이점** | **물건을 사고파는 중고 매매 방식과 달리, 빌린 뒤 돌려주는 개인 간 대여에 초점**을 맞췄습니다.<br>개인이 보유한 다양한 물품을 등록하고, 대여 신청부터 소유자 승인·결제·반납·후기까지 한곳에서 관리하도록 구성했습니다. |
| **기대 효과** | **빌리는 사람:** 가끔 필요한 물건의 구매 비용과 보관 부담 완화<br>**물품 소유자:** 사용하지 않는 물품의 활용 기회와 대여 수입 기대<br>**활용 예시:** 캠핑·야외 활동, 생활 공구·가구 조립, 취미·모임·행사 준비 |

*기대 효과는 서비스 기획상의 목표이며, 실제 이용 성과를 측정한 결과는 아닙니다.*

## 시연 영상


![동네 빌림 서비스 시연 — 자동 재생 GIF](assets/demo/dongne-billim-preview.gif)

**[▶ 시연 영상 보기 / MP4 다운로드](https://github.com/CBY000724/share-platform/raw/refs/heads/main/assets/demo/dongne-billim-demo-2x.mp4)**

회원가입 입력 검사 → 테스트 계정 로그인 → 물품 목록·무한 스크롤 → 카테고리 → 물품 상세·신청 화면 → 대여 관리 → 후기·찜 → 마이페이지 순서로 구성했습니다. 화면에 등장하는 이름·이메일·주소는 시연용 가상 정보입니다.


## 주요 기능
| 영역 | 구현 내용 |
| --- | --- |
| 회원 | 회원가입·로그인·로그아웃, 아이디 중복 확인, BCrypt 비밀번호 해시, 세션 기반 인증 |
| 마이페이지 | 회원 정보 조회·수정, 프로필 이미지 관리, 비밀번호 변경 전 재확인 |
| 주소 검색 | Kakao 우편번호 서비스 연결, 우편번호·도로명주소 자동 입력, 가입 지역 검사 |
| 물품 | 등록·조회·수정·삭제, 이미지 업로드, 제목 검색, 카테고리 필터, 무한 스크롤 |
| 대여 | 신청·수정·취소, 소유자 승인·거절, 기간 중복 검사, 반납 및 상태 관리 |
| 거래 채팅 | 대여 건에 연결된 메시지 조회·전송 |
| 후기·찜 | 후기 작성·조회·수정·삭제, 평점·후기 요약, 찜 등록·해제와 목록 |
| 결제 | 서버 주문·금액 검증, 시연 결제 및 Toss Payments 테스트 연동 코드 |
| 관리자 | 회원 관리와 접근 제어 |

**결제 범위:** 기본 `payment-demo` 프로필에서는 시연용 결제 완료 처리를 사용하며 외부 결제 승인 호출은 차단합니다. 별도 프로필과 테스트 키를 사용하는 승인·조회 코드도 포함되어 있으나, 실제 상용 결제 운영을 의미하지 않습니다.

## 팀 구성과 역할
| 이름 | 역할 | 담당 |
| --- | --- | --- |
| [최병연](https://github.com/CBY000724) | 팀장 | 회원가입·로그인·마이페이지·관리자, 인증 및 접근 제어, GitHub 병합 관리, AWS EC2 수동 배포 |
| [기유라](https://github.com/dbfdl) | 팀원 | 물품 등록·조회·수정·삭제, 이미지 업로드, 검색·카테고리 필터, 무한 스크롤 |
| [문승현](https://github.com/kbh31506-cmd) | 팀원 | 후기·평점·요약, 찜 기능, 결제 연동 |
| [백다솔](https://github.com/DIDI-422) | 팀원 | 대여 신청·수정·취소, 승인·거절·반납, 대여 상태와 거래 채팅 |


## 구조와 기술
| 구분 | 사용 기술 |
| --- | --- |
| 서버 | Java 25, Spring Boot 4.1.2, Spring MVC |
| 인증 | Spring Security, BCrypt, HTTP 세션 |
| 데이터 | Spring Data JPA, Hibernate, H2 |
| 화면 | Thymeleaf, HTML, CSS, JavaScript |
| 외부 연동 | Kakao 우편번호 서비스, Toss Payments 테스트 API |
| 빌드·협업·배포 | Gradle Wrapper, Git·GitHub, Docker, AWS EC2, Render |

```text
share-platform/
├── README.md
└── project/
    ├── README.md                 # 팀 개발 규칙
    ├── build.gradle
    ├── Dockerfile
    └── src/
        ├── main/
        │   ├── java/com/example/project/
        │   │   ├── member/       # 회원
        │   │   ├── item/         # 물품·카테고리
        │   │   ├── rental/       # 대여·채팅
        │   │   ├── review/       # 후기
        │   │   ├── favorite/     # 찜
        │   │   ├── payment/      # 결제
        │   │   ├── admin/        # 관리자
        │   │   ├── home/         # 홈
        │   │   └── config/       # 공통 설정
        │   └── resources/
        │       ├── templates/    # Thymeleaf 화면
        │       ├── static/       # CSS·JS·이미지
        │       ├── application.properties
        │       └── data.sql      # 시연 데이터
        └── test/                 # 검증 코드
```

기능별로 코드를 나누고, 요청을 받는 Controller, 검증·처리를 담당하는 Service, DB에 접근하는 Repository로 역할을 구분했습니다.

- **일반 화면 요청:** 브라우저 → Spring Security → Controller → Service → Repository → 화면 구성 또는 이동
- **API 요청:** JavaScript → Controller → Service → Repository → JSON 응답 → 화면 반영
- **주요 데이터:** 회원, 물품, 카테고리, 대여, 대여 채팅, 후기, 찜, 결제

## 로컬 실행
**준비:** JDK 25, Git. Gradle은 저장소에 포함된 Wrapper를 사용합니다.

```bash
git clone https://github.com/CBY000724/share-platform.git
cd share-platform/project
```

### Windows PowerShell
```powershell
.\gradlew.bat bootRun
```

### macOS / Linux
```bash
sh gradlew bootRun
```

실행 후 **http://localhost:8080** 에 접속합니다. 로그에서 서버 시작 여부와 실제 포트를 확인할 수 있습니다.

### DB와 시연 데이터
| 항목 | 현재 동작 |
| --- | --- |
| 기본 프로필 | `payment-demo` |
| 기본 DB | `jdbc:h2:mem:share-platform-payment-demo` |
| 테이블 관리 | `ddl-auto=update` |
| 초기 데이터 | `APP_DEMO_DATA_ENABLED=true`일 때 회원·카테고리가 모두 비어 있으면 등록 |
| 재시작 | 인메모리 DB이므로 이전 입력 데이터 소멸 |

`application.properties`에 파일 DB 주소도 있지만, 기본 활성화되는 `application-payment-demo.properties`가 메모리 DB 주소로 덮어씁니다. `ddl-auto=update`만으로 메모리 DB의 데이터가 보존되지는 않습니다.

### 주요 환경 변수
| 이름 | 용도 |
| --- | --- |
| `SPRING_PROFILES_ACTIVE` | 실행 프로필 선택. 기본값은 `payment-demo` |
| `SPRING_DATASOURCE_URL` | 사용할 DB 주소 지정 |
| `APP_DEMO_DATA_ENABLED` | 빈 DB에 시연 데이터 등록 여부 |
| `SPRING_H2_CONSOLE_ENABLED` | H2 콘솔 사용 여부 |
| `TOSS_PAYMENTS_CLIENT_KEY` | 결제창용 테스트 클라이언트 키 |
| `TOSS_PAYMENTS_SECRET_KEY` | 서버 승인·조회용 테스트 시크릿 키 |

시크릿 키는 개인 환경 변수로 설정하고 GitHub에 올리지 않습니다. 현재 설정에는 Toss 공개 문서용 샌드박스 예시 키가 포함되어 있습니다.

### 테스트
```powershell
# Windows
.\gradlew.bat test
```
```bash
# macOS / Linux
sh gradlew test
```

회원 인증·주소 검증 등 테스트 코드가 포함되어 있습니다. 실행 환경에 따라 결과를 직접 확인해야 하며, 이 README 작성 과정에서는 전체 테스트를 실행하지 않았습니다.

## Docker 실행
저장소 루트의 `project` 폴더에서 실행합니다.

```bash
docker build -t share-platform .
docker run -d --name share-platform -p 8082:10000 share-platform
```

**http://localhost:8082** 로 접속합니다.

- Dockerfile은 Java 25 환경에서 JAR를 빌드한 뒤 실행 이미지로 복사합니다.
- 컨테이너 내부 포트는 기본 10000이며 `PORT` 환경 변수로 변경할 수 있습니다.
- 이미지 빌드는 `bootJar -x test`를 사용하므로 테스트는 별도로 실행해야 합니다.
- 기본 Docker 설정도 메모리 DB를 사용합니다. 볼륨을 연결하는 것만으로 메모리 DB가 저장되지는 않습니다.
- AWS EC2에는 SSH로 접속하여 이미지 빌드, 컨테이너 실행, 포트 연결을 수동으로 진행했습니다. CI/CD 자동 배포 완료를 의미하지 않습니다.

## 서비스 화면

최근 AWS 배포 사이트에서 캡처한 주요 화면입니다. 화면 속 회원 정보와 거래 내역은 시연용 가상 데이터입니다.

### 메인과 물품 탐색
| 메인 | 물품 목록 |
| :---: | :---: |
| ![메인](assets/screens/home.png) | ![물품 목록](assets/screens/items.png) |
| 검색·카테고리와 최근 등록 물품 확인 | 제목 검색·카테고리 필터·무한 스크롤 |

### 회원가입과 마이페이지
| 회원가입 | 마이페이지 |
| :---: | :---: |
| ![회원가입](assets/screens/signup.png) | ![마이페이지](assets/screens/mypage.png) |
| 아이디 중복 확인·비밀번호 조건 검사·주소 검색 | 회원 정보 확인과 수정, 대여·등록 물품·후기 메뉴 연결 |

### 물품 상세와 이용 후기
| 물품 상세 | 이용 후기 |
| :---: | :---: |
| ![물품 상세](assets/screens/item-detail.png) | ![이용 후기](assets/screens/reviews.png) |
| 물품 사진·대여료·가능 기간 확인, 신청·찜 연결 | 평점과 이용 후기, 기간별 조회 |

### 대여자와 소유자 관리
| 내가 빌린 물품 | 내 물품 대여 관리 |
| :---: | :---: |
| ![내가 빌린 물품](assets/screens/borrower.png) | ![내 물품 대여 관리](assets/screens/lender.png) |
| 신청 상태·기간·금액 확인, 상세 조회와 신청 관리 | 받은 신청 확인, 승인·거절과 대여 상태 관리 |

## 주요 문제 해결
### 1. 아이디 중복 저장 방지
중복 확인 이후 다른 사용자가 같은 아이디로 먼저 가입할 가능성을 고려했습니다.

- 화면의 중복 확인은 입력 중 안내를 담당
- 가입 요청에서는 서버가 중복 여부를 다시 검사
- DB의 `username` UNIQUE 제약으로 최종 중복 저장 차단
- 저장 단계의 중복 오류를 가입 화면에 안내

### 2. 비밀번호 재확인 기록의 유효성 검사
이전에 비밀번호를 확인했다는 이유만으로 계속 변경을 허용하지 않도록 처리했습니다.

- 세션에 회원 번호, 확인 시각, 당시 비밀번호 해시를 기록
- 화면 진입과 변경 요청에서 5분 제한 및 현재 비밀번호와의 일치 여부 검사
- 만료되거나 유효하지 않은 기록은 삭제하고 재확인 안내

### 3. 물품 이미지 경로 전달 누락 보완
물품 생성 과정에서 이미지 URL이 Entity에 반영되도록 생성자의 매개변수와 필드 할당, Service의 전달 과정을 연결했습니다.

### 4. 대여 검증 중복과 오류 후 화면 복원
반복되는 검증은 `RentalValidator`로 분리하고, 상태 변경은 API 요청으로 처리했습니다. 신청·수정 오류 후 화면을 다시 표시할 때도 기존 예약 기간을 함께 전달하여 기간 중복 안내를 유지하도록 보완했습니다.

## 협업 방식과 개선 과제
### 협업 방식
- 기능별 `feature/*` 브랜치에서 작업
- `develop` 대상으로 PR을 만들어 코드 통합과 연결 확인
- 확인한 버전을 `main`에 병합
- 공통 파일·DB 구조·URL 변경 시 담당자 간 공유
- 세부 규칙은 [팀 개발 규칙](project/README.md) 참고

### 개선 과제
- 시연용 메모리 DB를 대체할 데이터 보존 구성
- HTTPS와 컨테이너 자동 복구, 배포 자동화
- 마이페이지 URL 및 공통 UI 기준 정리
- 미반납·파손 대응을 위한 보증금, 신고, 관리자 확인 절차 검토
- 주소 선택 제한과 별개인 실제 거주 확인 방안 검토

이 문서는 현재 코드와 시연 범위를 기준으로 작성했습니다. 향후 개선 과제는 아직 구현이 완료된 기능과 구분합니다.
