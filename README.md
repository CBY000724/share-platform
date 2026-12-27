# 📦 동네빌림 | 대여 관리

동네빌림은 가까운 이웃끼리 필요한 물품을 빌리고 빌려주는 서비스입니다. 대여 관리 기능은 **대여자의 신청부터 물품 소유자의 승인·거절, 결제 이후 반납까지** 이어지는 거래 흐름을 담당합니다.

4인 팀 프로젝트에서 **대여 관리와 거래 채팅**을 구현했습니다.

## 🧭 주요 기능

| 구분 | 기능 |
| --- | --- |
| 대여자 | 대여 신청, 대기 중 신청 수정·삭제, 승인된 신청의 조건부 취소 |
| 소유자 | 내 물품에 들어온 신청 조회, 승인·거절, 반납 처리 |
| 내역 조회 | 대여자·소유자별 목록과 상세 화면, 상태와 신청일 기준 필터 |
| 거래 채팅 | 대여 상세에서 양쪽 참여자가 일정과 전달 방법을 조율 |

## 🖼️ 대표 화면

<table>
  <thead>
    <tr>
      <th width="50%">대여 신청</th>
      <th width="50%">대여 내역</th>
    </tr>
  </thead>
  <tbody>
    <tr>
      <td width="50%" valign="top">
        <img src="https://raw.githubusercontent.com/DIDI-422/DONGNE-BILLIM/main/docs/images/rental-request.png" alt="대여 기간과 신청 내용을 입력하는 대여 신청 화면" width="100%" />
      </td>
      <td width="50%" valign="top">
        <img src="https://raw.githubusercontent.com/DIDI-422/DONGNE-BILLIM/main/docs/images/rentals.png" alt="상태와 신청 기간으로 조회하는 대여자 내역 화면" width="100%" />
      </td>
    </tr>
    <tr>
      <td>대여 기간과 신청 내용을 입력하고 예상 금액을 확인합니다.</td>
      <td>신청 상태와 기간으로 내역을 조회하고 상세 화면으로 이동합니다.</td>
    </tr>
  </tbody>
</table>

## 🔄 대여 상태 흐름

기본 흐름은 **신청 → 대기 → 승인 → 결제 완료 → 대여중 → 반납**입니다.

| 상태 | 처리 기준 |
| --- | --- |
| **대기** | 대여자는 신청을 수정하거나 삭제할 수 있고, 소유자는 승인하거나 거절할 수 있습니다. |
| **승인** | 소유자가 신청을 승인한 상태입니다. 결제 키가 등록되기 전까지 대여자가 취소할 수 있습니다. |
| **대여중** | 결제 완료가 반영된 상태입니다. 소유자가 반납을 처리할 수 있습니다. |
| **반납** | 소유자가 반납을 처리해 대여가 종료된 상태입니다. |
| **대여불가** | 소유자가 거절했거나, 같은 물품의 기간이 겹치는 다른 신청이 승인된 상태입니다. |
| **취소** | 대여자가 승인된 신청을 취소한 상태입니다. |

결제는 팀원이 담당한 **Toss Payments 연동**을 사용합니다. 대여 관리에서는 승인 시 결제에 필요한 정보를 생성하고, 결제 완료 후 `대여중` 상태로 이어집니다.

## 🛠️ 핵심 구현

- **신청과 승인에서 기간 검증** — 신청·수정 시 시작일과 종료일, 물품의 대여 가능 기간, 기존 예약과의 중복을 검증합니다. 승인할 때도 대여 가능 기간과 이미 승인됐거나 대여 중인 예약을 다시 확인합니다. 마지막 날이 겹치는 경우도 중복으로 처리합니다.
- **같은 물품의 중복 승인 방지** — 같은 물품에 여러 건의 신청이 대기할 수 있습니다. 승인 시 물품과 신청을 잠근 뒤 상태와 예약 기간을 확인합니다. 한 건을 승인하면 기간이 겹치는 다른 대기 신청은 같은 트랜잭션에서 `대여불가`로 변경합니다.
- **대여자와 소유자 권한 확인** — 서버에서 로그인 사용자와 대여자·물품 소유자를 대조합니다. 대여자는 자신의 신청을, 소유자는 자신의 물품에 들어온 신청을 조회하고 처리할 수 있습니다.
- **상태에 따른 거래 채팅** — 대여자와 소유자만 접근할 수 있습니다. `승인`·`대여중`에는 조회와 전송이 가능하고, `반납`·`취소` 이후에는 기존 메시지만 조회할 수 있습니다.

## 🧩 코드 구조

| 구분 | 주요 파일 |
| --- | --- |
| 화면 요청 | [`RentalController`](project/src/main/java/com/example/project/rental/controller/RentalController.java) · 대여 신청, 목록, 상세 화면 |
| 신청 처리 | [`RentalRequestService`](project/src/main/java/com/example/project/rental/service/RentalRequestService.java) · 신청 저장, 수정, 삭제, 취소 |
| 내역 조회 | [`RentalSelectService`](project/src/main/java/com/example/project/rental/service/RentalSelectService.java) · 대여자·소유자별 내역과 필터 |
| 상태 관리 | [`RentalStatusService`](project/src/main/java/com/example/project/rental/service/RentalStatusService.java) · 승인, 거절, 반납 |
| 검증 | [`RentalValidator`](project/src/main/java/com/example/project/rental/service/RentalValidator.java) · 신청 기간과 사용자 권한 확인 |
| 채팅 API | [`RentalChatApiController`](project/src/main/java/com/example/project/rental/controller/RentalChatApiController.java) · 메시지 조회·전송 요청 처리 |
| 채팅 로직 | [`RentalChatService`](project/src/main/java/com/example/project/rental/service/RentalChatService.java) · 참여자 권한, 대여 상태, 메시지 내용 검증 |
| 메시지 저장 | [`RentalChatMessageEntity`](project/src/main/java/com/example/project/rental/entity/RentalChatMessageEntity.java), [`RentalChatMessageRepository`](project/src/main/java/com/example/project/rental/repository/RentalChatMessageRepository.java) · 대여 건별 메시지 저장·조회 |
| 채팅 화면 | [`chat.html`](project/src/main/resources/templates/rental/chat.html), [`chat.js`](project/src/main/resources/static/js/rental/chat.js) · 대여 상세의 채팅 패널, 메시지 전송과 3초 간격 조회 |

## 🔗 관련 문서

- [동네빌림 서비스 소개 및 전체 화면](https://github.com/DIDI-422/DONGNE-BILLIM)
- [대여 관리·거래 채팅 상세 구현 및 흐름도](https://app.notion.com/p/DONGNE-BILLIM-43ff2aca4cb1804e8f61cc86753f3082)
