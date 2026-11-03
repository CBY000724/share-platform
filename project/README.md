## 1. URL 작성 규칙 (kebab-case)

**URL은 소문자와 하이픈(-)을 사용해 주세요.**

- ❌ `/member/listFom` (오탈자와 camelCase 사용)
- ❌ `/member/listForm`
- ❌ `/member/list_form`
- ❌ `/member/ListForm`
- ✅ `/member/list-form`

예시:
- 회원 목록: `/member/list`
- 회원 등록 페이지: `/member/insert-form`
- 회원 상세 조회: `/member/detail/{id}`
- 상품 등록 페이지: `/item/insert-form`
- 리뷰 목록: `/review/list`
- 리뷰 작성 페이지: `/review/write-form`

**추가 규칙**
- URL에 대문자 사용 금지
- 단어 구분은 하이픈(-) 사용
- 기능별 기본 경로 통일 (`/member`, `/item`, `/rental`, `/review`)
- 다른 팀원이 사용하는 URL과 중복되지 않도록 주의
- 기존 URL 변경 시 관련 팀원에게 공유

## 2. Java 클래스 및 변수명 규칙

**클래스명은 PascalCase, 변수명과 메서드명은 camelCase를 사용해 주세요.**

| 구분 | 올바른 예시 |
|---|---|
| Controller | `MemberController` |
| Service | `MemberService` |
| Repository | `MemberRepository` |
| Entity | `MemberEntity` |
| DTO | `MemberCreateRequest` |
| 메서드 | `findMemberById()` |
| 변수 | `memberId` |
| 상수 | `MAX_UPLOAD_SIZE` |

- 클래스명은 대문자로 시작
- 변수와 메서드는 소문자로 시작
- 메서드는 기능이 드러나는 이름 사용
- 의미 없는 이름(`data1`, `test2`, `abc`) 지양

## 3. 패키지 및 파일 구조

기능별로 패키지를 구분해 주세요.

```text
com.example.project
├── member
│   ├── controller
│   ├── service
│   ├── repository
│   ├── entity
│   └── dto
├── item
├── rental
└── review
```

- 본인 담당 기능의 패키지에서 작업
- 다른 팀원 패키지 수정이 필요하면 먼저 공유
- 공통 기능은 팀원들과 협의 후 작성
- 기존 파일을 임의로 삭제하거나 이름 변경하지 않기

## 4. Controller 작성 규칙

**Controller는 요청과 응답을 처리하고, 실제 비즈니스 로직은 Service에 작성해 주세요.**

```java
@Controller
@RequestMapping("/member")
@RequiredArgsConstructor
public class MemberController {

    private final MemberService memberService;

    @GetMapping("/list")
    public String memberList() {
        return "member/list";
    }
}
```

- 기능별 `@RequestMapping` 기본 경로 지정
- 조회는 주로 `@GetMapping`
- 등록은 `@PostMapping`
- 수정은 `@PutMapping`, `@PatchMapping` 또는 폼 처리 방식에 맞는 `@PostMapping`
- 삭제는 `@DeleteMapping` 또는 폼 처리 방식에 맞는 `@PostMapping`
- Controller에서 DB 직접 접근 지양
- 같은 HTTP 메서드와 URL이 중복되지 않도록 확인

## 5. Thymeleaf 및 HTML 규칙

**HTML 파일은 기능별 폴더에 넣어 주세요.**

```text
templates/
├── member/
│   ├── list.html
│   ├── detail.html
│   └── insert-form.html
├── item/
├── rental/
└── review/
```

예시:

```java
return "member/insert-form";
```

- HTML 파일명은 소문자와 하이픈(-) 사용
- `return` 경로와 실제 HTML 파일 위치 일치시키기
- CSS, JS 등 공통 파일을 임의로 수정하지 않기
- 공통 Header/Footer 수정 시 팀원들에게 알리기
- 화면 이동 링크는 약속된 URL 사용
- Thymeleaf 링크는 `th:href="@{/member/list}"`, 폼 전송 경로는 `th:action="@{/member/insert}"`처럼 작성
- 폼 필드는 DTO와 이름을 맞추고 `th:object`, `th:field`로 바인딩
- 사용자 입력 출력은 기본적으로 `th:text` 사용. 검증되지 않은 입력에 `th:utext` 사용 금지

## 6. DB 및 Entity 규칙

**테이블명과 컬럼명은 소문자 snake_case를 사용해 주세요.**

| 구분 | 예시 |
|---|---|
| 테이블 | `members` |
| 테이블 | `rental_orders` |
| 컬럼 | `member_id` |
| 컬럼 | `created_at` |
| 컬럼 | `profile_image_url` |

- PK는 가급적 `id`로 통일
- FK는 `member_id`, `item_id`처럼 대상이 드러나도록 작성
- Entity 필드명은 Java 규칙에 따라 camelCase 사용
- 다른 팀원이 사용하는 Entity 필드를 임의로 삭제하거나 변경하지 않기
- DB 구조 변경 시 팀원들에게 공유
- 테이블 생성 및 초기 데이터 설정 방법 통일
- 테이블명은 복수형으로 통일하고, Java 필드와 DB 컬럼명이 다르면 `@Column(name = "member_id")` 등으로 명확히 매핑
- 회원·상품·대여 ID의 타입, 날짜 형식, 필수 값과 응답 DTO는 연동 전에 합의

## 7. GitHub 브랜치 및 PR 규칙

**각자 자신의 feature 브랜치에서 작업해 주세요.**

- `main`: 최종 안정 버전
- `develop`: 팀원 코드 통합 버전
- `feature/member`: 회원 담당
- `feature/item`: 상품 담당
- `feature/rental`: 대여 담당
- `feature/review-new`: 리뷰 담당

**작업 순서**

1. 자기 feature 브랜치 선택
2. 코드 작성 및 테스트
3. Commit
4. Push origin
5. GitHub에서 `develop` 대상으로 PR 생성
6. PR 본문에 변경 내용, 테스트 결과, DB·설정 변경 사항을 작성하고 다른 팀원에게 리뷰 요청
7. 리뷰어가 변경 파일과 충돌 여부 확인
8. 리뷰 승인 및 필요한 검사 통과 후 Merge pull request
9. 다른 팀원들은 최신 `develop`을 자기 브랜치에 반영

**주의 사항**
- `main`, `develop`에 직접 작업하지 않기
- PR의 base 브랜치가 `develop`인지 확인
- 충돌 발생 시 임의로 한쪽 코드 전체 선택하지 않기
- 다른 팀원 파일이 삭제되는 변경이 없는지 확인
- 오래된 불필요한 PR은 변경 내용이 이미 반영되었는지 확인한 후 Close
- `Close pull request`는 변경 사항을 병합하지 않고 PR만 닫는 작업이며, 브랜치 삭제와는 별개
- `Force push`, `Reset hard`는 팀원들과 협의 없이 사용하지 않기

## 8. Commit 메시지 규칙

**어떤 작업을 했는지 알 수 있도록 작성해 주세요.**

```text
feat: 회원가입 기능 구현
fix: 로그인 오류 수정
refactor: 회원 서비스 코드 정리
style: 회원가입 페이지 CSS 수정
docs: README 수정
chore: Gradle 설정 변경
```

- `feat`: 새로운 기능
- `fix`: 오류 수정
- `refactor`: 기능 변경 없는 코드 개선
- `style`: 화면 스타일 수정
- `docs`: 문서 수정
- `chore`: 설정 및 기타 작업

가능하면 기능 단위로 Commit해 주세요.

## 9. 공통 설정 파일 관리

아래 파일은 팀원 전체에게 영향을 줄 수 있으므로 수정 전 공유해 주세요.

- `build.gradle`
- `settings.gradle`
- `application.properties`
- `.gitignore`
- 공통 CSS 및 JS
- 공통 Entity
- Spring Security 설정

특히 개인 DB 경로, 비밀번호, API 키 등을 공통 설정 파일에 직접 작성하지 않도록 주의해 주세요.

- 비밀 값은 환경 변수 또는 Git 추적에서 제외한 개인 설정 파일로 관리
- 공유용 예제 설정 파일에는 실제 비밀 값 대신 자리표시자 사용
- 로컬 설정, 로그, 빌드 결과물은 `.gitignore` 정책에 따라 제외
- 공용 DB에서 테이블 삭제, 데이터 초기화, `ddl-auto=create` 사용 전 팀원들과 협의
- 의존성이나 설정 변경 후에는 프로젝트 빌드 및 관련 기능 실행 확인

## 10. PR 병합 전 확인 사항

- [ ] 본인 기능이 정상 실행되는가?
- [ ] Java 컴파일 오류가 없는가?
- [ ] URL이 다른 기능과 중복되지 않는가?
- [ ] Controller와 HTML 경로가 일치하는가?
- [ ] 다른 팀원 파일을 실수로 수정하거나 삭제하지 않았는가?
- [ ] DB 및 Entity 변경 사항을 공유했는가?
- [ ] PR 대상이 `develop`인가?
- [ ] 충돌이 해결되었고 변경 내용을 검토했는가?

---

### ⭐ 가장 중요한 공통 원칙

**1. URL은 소문자 + 하이픈(-)**

**2. Java 클래스는 PascalCase, 변수와 메서드는 camelCase**

**3. DB 테이블과 컬럼은 snake_case**

**4. HTML은 기능별 폴더로 분리**

**5. 다른 팀원 코드 수정 전 반드시 공유**

**6. 각자 feature 브랜치에서 작업하고 develop에 PR**

**7. 병합 전에 변경 파일과 실행 여부 확인**

**8. 공통 설정 파일은 협의 없이 변경하지 않기**

규칙을 통일해서 불필요한 충돌을 줄이고, 각자 개발한 기능이 정상적으로 연결될 수 있도록 해주세요.

