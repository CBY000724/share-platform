# Rental 영역 REST API 및 JavaScript fetch 연동 대화 기록

> **대화 세션 ID**: c1f11bde-5beb-45b7-9de3-e9d8bcf50cb9  
> **원본 파일 위치**: ~/.gemini/antigravity-acp/brain/c1f11bde-5beb-45b7-9de3-e9d8bcf50cb9/.system_generated/logs/transcript_full.jsonl  
> **관련 대상 파일**: project/src/main/resources/templates/rental/lenderList.html

---

## 💬 질문 1

rental 영역에서 REST로 fetch가 이용된 부분을 제대로 알려주고 설명 좀해줘/C:/Users/TJ-BU-706-019PC/Documents/GitHub/share-platform/project/src/main/resources/templates/rental/lenderList.html

## 🤖 답변

요청하신 [lenderList.html](file:///C:/Users/TJ-BU-706-019PC/Documents/GitHub/share-platform/project/src/main/resources/templates/rental/lenderList.html) 파일 및 백엔드 연동 코드에서 **RESTful API와 JavaScript `fetch`가 적용된 부분**과 그 동작 방식을 상세히 정리해 드립니다.

---

### 1. `fetch`가 사용된 위치 ([lenderList.html 147~173행](file:///C:/Users/TJ-BU-706-019PC/Documents/GitHub/share-platform/project/src/main/resources/templates/rental/lenderList.html#L147-L173))

```javascript
<script>
    document.querySelectorAll(".rental-status-form").forEach(form => {
        form.addEventListener("submit", event => {
            event.preventDefault(); // 1. 브라우저의 기본 Form 제출(동기식 화면 이동) 방지
            const rentalId = form.dataset.rentalId; // 2. HTML data-* 속성에서 대여 ID 추출
            const status = form.dataset.status;     // 3. 변경할 목표 상태값 추출

            const url = `/api/rental/${rentalId}/status`; // 4. RESTful URL 구성

            const csrfToken = form.querySelector('input[name="_csrf"]').value; // 5. Spring Security CSRF 토큰 추출

            // 6. 비동기 HTTP PATCH 요청 전송
            fetch(url, {
                method: "PATCH",
                headers: {
                    "Content-Type": "application/json",
                    "X-CSRF-TOKEN": csrfToken
                },
                body: JSON.stringify({ status: status }) // 7. 요청 데이터를 JSON 문자열로 변환하여 전송
            })
                .then(response => response.text()) // 8. 서버로부터 응답 메시지(Text) 수신
                .then(message => {
                    alert(message);
                    location.reload(); // 9. 안내 후 화면 새로고침
                });
        });
    });
</script>
```

---

### 2. 화면(HTML)의 어떤 버튼들과 연동되는가?

HTML 코드 내의 `<form class="rental-status-form">` 태그들이 이 `fetch` 스크립트를 공유합니다.  
각 Form에 지정된 `data-rental-id`와 `data-status` 속성을 읽어 공통 스크립트가 처리합니다.

1. **승인 버튼** ([59~68행](file:///C:/Users/TJ-BU-706-019PC/Documents/GitHub/share-platform/project/src/main/resources/templates/rental/lenderList.html#L59-L68))
   - `data-status="승인"`
   - 대기 상태의 대여 건을 승인 처리할 때 사용
2. **대여불가 버튼** ([69~78행](file:///C:/Users/TJ-BU-706-019PC/Documents/GitHub/share-platform/project/src/main/resources/templates/rental/lenderList.html#L69-L78))
   - `data-status="대여불가"`
   - 대기 상태의 신청을 거절/대여불가 처리할 때 사용
3. **대여 시작 버튼** ([121~130행](file:///C:/Users/TJ-BU-706-019PC/Documents/GitHub/share-platform/project/src/main/resources/templates/rental/lenderList.html#L121-L130))
   - `data-status="대여중"`
   - 승인된 대여 건에 대해 실제 물품 전달 및 대여 시작 처리
4. **반납 버튼** ([131~141행](file:///C:/Users/TJ-BU-706-019PC/Documents/GitHub/share-platform/project/src/main/resources/templates/rental/lenderList.html#L131-L141))
   - `data-status="반납"`
   - 대여중인 물품의 반납 완료 처리

---

### 3. REST 관점에서 눈여겨볼 핵심 포인트

1. **동기식 Form 전송 가로채기 (`event.preventDefault()`)**
   - `<form>` 태그에 `action="..."`과 `method="post"`가 걸려 있어도, 자바스크립트에서 이벤트를 가로채어 페이지 전체를 새로고침/이동하지 않고 비동기 API 통신을 수행합니다.
2. **RESTful HTTP Method (`PATCH`) 사용**
   - 전체 리소스를 덮어쓰는 `PUT` 대신, 대여 건의 특정 필드(`status`)만 부분 변경하므로 **`PATCH`** 메서드를 규격에 맞게 사용했습니다.
3. **URI 설계 (`/api/rental/{rentalId}/status`)**
   - 어떤 리소스(`rental/{rentalId}`)의 어떤 하위 속성(`status`)을 수정하는지 URI만 보고도 의도를 파악할 수 있는 표준 RESTful URI 구조입니다.
4. **JSON Payload 전송**
   - `headers: { "Content-Type": "application/json" }`과 `JSON.stringify({ status: status })`를 통해 표준 JSON 포맷으로 본문 데이터를 전달합니다.
5. **보안 연동 (Spring Security CSRF)**
   - Thymeleaf가 Form 안에 자동 생성해 둔 `<input type="hidden" name="_csrf" ...>` 값을 읽어 HTTP 요청 헤더 `X-CSRF-TOKEN`에 실어 보냄으로써 Spring Security의 CSRF 방어를 통과합니다.

---

### 4. 백엔드 REST Controller 연동 ([RentalApiController.java](file:///C:/Users/TJ-BU-706-019PC/Documents/GitHub/share-platform/project/src/main/java/com/example/project/rental/controller/RentalApiController.java#L11-L47))

프론트엔드의 `fetch` 요청을 받는 서버 측 코드는 다음과 같이 매핑되어 있습니다:

```java
@RestController
@RequestMapping("/api/rental")
@RequiredArgsConstructor
public class RentalApiController {
    private final RentalStatusService rentalStatusService;

    @PatchMapping("/{rentalId}/status")
    public String updateStatus(
            @PathVariable Long rentalId,
            @RequestBody RentalStatusUpdateRequest request, // JSON -> DTO 변환
            Principal principal) {

        if ("승인".equals(request.getStatus())) {
            rentalStatusService.approveRental(rentalId, principal.getName());
            return "대여 신청을 승인했습니다.";
        } else if ("대여불가".equals(request.getStatus())) {
            rentalStatusService.rejectRental(rentalId, principal.getName());
            return "대여 신청을 대여불가 처리했습니다.";
        } else if ("대여중".equals(request.getStatus())) {
            rentalStatusService.startRental(rentalId, principal.getName());
            return "대여를 시작했습니다.";
        } else if ("반납".equals(request.getStatus())) {
            rentalStatusService.returnRental(rentalId, principal.getName());
            return "반납 완료했습니다.";
        }

        return "처리할 수 없는 상태입니다.";
    }
}
```

- `@RestController`를 통해 결과를 HTML 뷰가 아닌 순수 데이터/문자열(Text)로 반환합니다.
- 프론트엔드의 `fetch`에서 보낸 JSON `{ "status": "..." }`은 [`RentalStatusUpdateRequest`](file:///C:/Users/TJ-BU-706-019PC/Documents/GitHub/share-platform/project/src/main/java/com/example/project/rental/dto/RentalStatusUpdateRequest.java#L8-L20) 객체로 바인딩되어 서비스 로직을 실행한 후 결과 메시지를 돌려줍니다.

---

## 💬 질문 2

이 REST API는 보통 이렇게 JS에서 받는다는거지?/C:/Users/TJ-BU-706-019PC/Documents/GitHub/share-platform/project/src/main/resources/templates/rental/lenderList.html

## 🤖 답변

**네, 정확히 맞습니다! 바로 그 점이 REST API의 가장 대표적이고 핵심적인 사용 방식입니다.**

기존 방식(전통적인 MVC)과 현재 적용된 **REST API + JS(`fetch`)** 방식의 차이를 비교해 보시면 왜 이렇게 사용하는지 훨씬 명확히 이해하실 수 있습니다.

---

### 1. 기존 방식 vs REST API 방식 비교

| 구분 | 기존 방식 (전통적 Form 전송) | 현재 방식 (REST API + `fetch`) |
| :--- | :--- | :--- |
| **요청 주체** | HTML `<form>` 태그 자체 | 자바스크립트 (`fetch`) |
| **화면 전환** | 페이지 전체가 깜빡이며 새로고침/이동됨 | **화면 깜빡임 없이 백그라운드에서 비동기 통신** |
| **서버 응답** | 완성된 새로운 **HTML 웹페이지** (`redirect:...` 등) | 순수한 **데이터** (JSON, 단순 텍스트, 성공/실패 코드) |
| **후속 처리** | 브라우저가 새 페이지를 통째로 다시 그림 | **JS가 서버 응답을 받아서** 알림(`alert`), 화면 부분 수정 등을 직접 제어 |

---

### 2. 현재 코드의 처리 흐름

현재 [lenderList.html](file:///C:/Users/TJ-BU-706-019PC/Documents/GitHub/share-platform/project/src/main/resources/templates/rental/lenderList.html#L148-L172)에서는 전형적인 REST 연동 절차를 따르고 있습니다:

```mermaid
sequenceDiagram
    participant User as 사용자
    participant JS as 브라우저 JS (fetch)
    participant API as 백엔드 (RentalApiController)
    participant DB as DB / Service

    User->>JS: 승인/반납 버튼 클릭
    Note over JS: event.preventDefault()로<br/>페이지 이동 차단
    JS->>API: PATCH /api/rental/1/status (JSON 바디 전송)
    API->>DB: 대여 상태 변경 로직 실행
    DB-->>API: 처리 완료
    API-->>JS: "대여 신청을 승인했습니다." (응답 텍스트 반환)
    Note over JS: response.text()로 응답 수신 후<br/>alert() 안내 및 화면 새로고침
```

1. 사용자가 버튼을 눌렀을 때 페이지가 즉시 넘어가지 않도록 막고(`event.preventDefault()`)
2. 자바스크립트가 서버의 REST API(`@PatchMapping("/api/rental/{rentalId}/status")`)로 비동기 요청을 보냅니다.
3. 서버가 일을 마친 뒤 결과 메시지를 문자열(데이터)로 돌려주면,
4. 자바스크립트가 그 결과를 받아서(`then(message => ...)`), `alert(message)`를 띄우고 다음 동작을 수행합니다.

---

### 3. 실무에서는 여기서 한 걸음 더 나아가기도 합니다 (참고 팁)

현재 코드는 응답을 받은 뒤 `location.reload();`로 화면 전체를 새로고침하고 있습니다.  
실무나 모던 웹(React, Vue 또는 고급 JS)에서는 **페이지 새로고침조차 하지 않고**, 아래처럼 **화면의 해당 부분만 즉시 바꾸는 방식**으로 발전합니다:

1. **DOM 부분 갱신 (진정한 비동기 UX)**
   - 새로고침(`reload()`) 대신, 성공 응답이 오면 자바스크립트로 해당 카드의 뱃지 텍스트를 `"승인"`이나 `"대여중"`으로 즉시 바꾸고 버튼만 숨기거나 교체합니다. (화면 깜빡임 0%)
2. **응답을 JSON 객체로 통일**
   - 현재는 서버가 단순 텍스트(`"대여를 시작했습니다."`)를 반환하지만, 실무에서는 다음과 같이 상태 코드와 데이터를 담은 JSON으로 반환하는 경우가 많습니다:
     ```json
     {
       "success": true,
       "message": "대여 신청을 승인했습니다.",
       "newStatus": "승인"
     }
     ```
   - 이렇게 하면 프론트엔드 자바스크립트에서 성공/실패 여부를 `if (data.success)` 조건문으로 나누어 정교하게 에러 핸들링을 할 수 있습니다.

> **결론:**  
> 백엔드는 화면을 만들지 않고 **순수 데이터(REST API)**만 다루고, 브라우저의 **자바스크립트(`fetch`)**가 그 API를 호출해서 데이터를 받아 화면을 조작하는 것이 현대 웹 개발의 표준적인 방식이 맞습니다.

---

