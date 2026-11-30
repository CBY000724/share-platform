// 채팅 패널이 화면에 있을 때만 실행 (대기·대여불가 상태에서는 패널이 없으므로 실행 안 함)
const chatPanel = document.getElementById("rental-chat-panel");

if (chatPanel) {
    // 1) HTML 요소와 대여 번호 가져오기
    const rentalId = chatPanel.dataset.rentalId;
    const messagesBox = document.getElementById("rental-chat-messages");
    const badge = document.getElementById("rental-chat-badge");
    const errorBox = document.getElementById("rental-chat-error");
    const closedBox = document.getElementById("rental-chat-closed");
    const form = document.getElementById("rental-chat-form");
    const input = document.getElementById("rental-chat-input");
    const submitButton = document.getElementById("rental-chat-submit");

    // 2) 상태 기억용 변수들
    let lastMessageId = null;          // 마지막으로 받은 메시지 번호 (?afterId= 에 사용)
    let loading = false;               // 이전 조회가 끝나기 전에 중복 요청 방지
    let initialized = false;           // 첫 로딩 완료 여부
    let pollTimer = null;              // 1초 폴링 타이머 ID
    const renderedIds = new Set();     // 이미 화면에 그린 메시지 ID 모음 (중복 말풍선 방지)

    // -------------------------------------------------------------------------
    // [함수 1] 오류 메시지 표시 / 숨김
    // -------------------------------------------------------------------------
    function showError(message) {
        errorBox.textContent = message;
        errorBox.hidden = false;
    }

    function clearError() {
        errorBox.textContent = "";
        errorBox.hidden = true;
    }

    // -------------------------------------------------------------------------
    // [함수 2] 날짜 문자열("2026-11-30T13:45:12") -> "11-30 13:45" 형태로 보기 좋게 변환
    // -------------------------------------------------------------------------
    function formatTime(isoString) {
        if (!isoString) return "";
        const date = new Date(isoString);
        if (Number.isNaN(date.getTime())) return "";
        const month = String(date.getMonth() + 1).padStart(2, "0");
        const day = String(date.getDate()).padStart(2, "0");
        const hours = String(date.getHours()).padStart(2, "0");
        const minutes = String(date.getMinutes()).padStart(2, "0");
        return `${month}-${day} ${hours}:${minutes}`;
    }

    // -------------------------------------------------------------------------
    // [함수 3] 대여 상태에 따라 입력창 열기 / 닫기 (반납·취소되면 실시간으로 잠금!)
    // -------------------------------------------------------------------------
    function updateChatAvailability(canSend, rentalStatus) {
        if (canSend) {
            badge.textContent = "채팅 가능";
            form.hidden = false;
            closedBox.hidden = true;
        } else {
            badge.textContent = "채팅 종료";
            form.hidden = true;
            closedBox.textContent = (rentalStatus === "반납")
                ? "반납이 완료되어 채팅이 종료되었습니다. 이전 대화 내역만 확인할 수 있습니다."
                : "취소된 대여 건은 채팅이 종료되었습니다. 이전 대화 내역만 확인할 수 있습니다.";
            closedBox.hidden = false;

            // 종료된 채팅방은 더 이상 새 메시지가 올 수 없으므로 1초 폴링 중지
            if (pollTimer !== null) {
                clearInterval(pollTimer);
                pollTimer = null;
            }
        }
    }

    // -------------------------------------------------------------------------
    // [함수 4] 말풍선 1개를 DOM 요소로 만들어 화면에 붙이기 (XSS 방지를 위해 textContent 사용!)
    // -------------------------------------------------------------------------
    function appendMessage(msg) {
        // 이미 그린 메시지 번호면 건너뜀 (전송과 폴링이 겹칠 때 중복 방지)
        if (renderedIds.has(msg.id)) return;
        renderedIds.add(msg.id);

        // "대화가 없습니다" 안내 문구가 있으면 지움
        const emptyNotice = messagesBox.querySelector(".rental-chat-empty");
        if (emptyNotice) {
            emptyNotice.remove();
        }

        // 말풍선 바깥 줄 (내가 보낸 글이면 오른쪽 정렬 클래스 추가)
        const row = document.createElement("div");
        row.className = msg.mine ? "rental-chat-row is-mine" : "rental-chat-row";

        // 보낸 사람 이름 + 역할 + 시간
        const meta = document.createElement("div");
        meta.className = "rental-chat-meta";
        meta.textContent = `${msg.senderName} (${msg.senderRole}) · ${formatTime(msg.createdAt)}`;

        // 말풍선 본문 (innerHTML 대신 textContent로 안전하게 출력)
        const bubble = document.createElement("div");
        bubble.className = "rental-chat-bubble";
        bubble.textContent = msg.content;

        row.appendChild(meta);
        row.appendChild(bubble);
        messagesBox.appendChild(row);

        // 마지막 메시지 번호 갱신 (다음 1초 폴링 때 ?afterId= 로 보냄)
        if (lastMessageId === null || msg.id > lastMessageId) {
            lastMessageId = msg.id;
        }
    }

    // -------------------------------------------------------------------------
    // [함수 5] 메시지 조회 (GET /api/rental/{rentalId}/chat/messages)
    // -------------------------------------------------------------------------
    async function loadMessages(forceScroll) {
        if (loading) return;
        loading = true;

        try {
            // 처음 열 때는 afterId 없이 전체 조회, 이후엔 ?afterId=마지막번호 로 새 글만 조회
            let url = `/api/rental/${rentalId}/chat/messages`;
            if (lastMessageId !== null) {
                url += `?afterId=${lastMessageId}`;
            }

            const response = await fetch(url, {
                headers: { Accept: "application/json" }
            });
            const data = await response.json();

            if (!response.ok) {
                showError(data.message || "채팅 내역을 불러오지 못했습니다.");
                return;
            }

            // 스크롤이 이미 맨 아래 근처였는지 미리 확인 (위를 읽고 있을 때 강제로 아래로 안 끌어내리기 위함)
            const nearBottom = (messagesBox.scrollHeight - messagesBox.scrollTop - messagesBox.clientHeight) < 60;

            // 첫 로딩 시 "불러오는 중..." 문구 제거
            if (!initialized) {
                messagesBox.innerHTML = "";
                initialized = true;
            }

            // 채팅 가능 여부(승인·대여중 vs 반납·취소) 반영
            updateChatAvailability(data.canSend, data.rentalStatus);

            // 받아온 메시지들을 말풍선으로 추가
            const messages = data.messages || [];
            messages.forEach(appendMessage);

            // 대화가 아직 0건이면 빈 상태 안내 표시
            if (renderedIds.size === 0 && !messagesBox.querySelector(".rental-chat-empty")) {
                const empty = document.createElement("p");
                empty.className = "muted rental-chat-empty";
                empty.textContent = "아직 대화가 없습니다. 거래 장소나 시간을 편하게 물어보세요.";
                messagesBox.appendChild(empty);
            }

            // 첫 로딩이거나, 내가 방금 보냈거나, 맨 아래를 보고 있었다면 스크롤을 맨 아래로 이동
            if (forceScroll || (messages.length > 0 && nearBottom)) {
                messagesBox.scrollTop = messagesBox.scrollHeight;
            }
        } catch (error) {
            // 일시적 네트워크 끊김 등
            if (!initialized) {
                showError("채팅 내역을 불러오지 못했습니다. 페이지를 새로고침해 주세요.");
            }
        } finally {
            loading = false;
        }
    }

    // -------------------------------------------------------------------------
    // [이벤트 1] 메시지 전송 (POST /api/rental/{rentalId}/chat/messages)
    // -------------------------------------------------------------------------
    form.addEventListener("submit", async event => {
        // 기본 폼 제출(페이지 새로고침) 막기
        event.preventDefault();
        clearError();

        const content = input.value.trim();
        if (!content) {
            showError("메시지 내용을 입력해 주세요.");
            input.focus();
            return;
        }

        // Thymeleaf가 form 안에 자동으로 넣어 준 _csrf 토큰 꺼내기
        const csrfInput = form.querySelector('input[name="_csrf"]');
        const csrfToken = csrfInput ? csrfInput.value : "";

        submitButton.disabled = true;
        try {
            const response = await fetch(`/api/rental/${rentalId}/chat/messages`, {
                method: "POST",
                headers: {
                    "Content-Type": "application/json",
                    "Accept": "application/json",
                    "X-CSRF-TOKEN": csrfToken
                },
                body: JSON.stringify({ content: content })
            });
            const data = await response.json();

            if (!response.ok) {
                showError(data.message || "메시지를 전송하지 못했습니다.");
                // 방금 사이에 반납/취소돼서 409가 났다면 화면 상태도 최신으로 동기화
                if (response.status === 409) {
                    loadMessages(false);
                }
                return;
            }

            // 전송 성공: 방금 저장된 말풍선 바로 화면에 붙이고 입력창 비우기
            appendMessage(data);
            input.value = "";
            messagesBox.scrollTop = messagesBox.scrollHeight;
            input.focus();
        } catch (error) {
            showError("네트워크 오류로 메시지를 보내지 못했습니다. 다시 시도해 주세요.");
        } finally {
            submitButton.disabled = false;
        }
    });

    // -------------------------------------------------------------------------
    // [이벤트 2] Enter로 전송, Shift+Enter로 줄바꿈 (한글 조합 중 중복 전송 방지 포함)
    // -------------------------------------------------------------------------
    input.addEventListener("keydown", event => {
        if (event.key === "Enter" && !event.shiftKey && !event.isComposing) {
            event.preventDefault();
            form.requestSubmit();
        }
    });

    // -------------------------------------------------------------------------
    // [시작] 처음 1회 전체 불러오기 + 1초(1000ms)마다 새 메시지 폴링 시작
    // -------------------------------------------------------------------------
    loadMessages(true);

    pollTimer = setInterval(() => {
        // 다른 탭을 보고 있을 때는 불필요한 요청을 쉬고, 현재 탭이 보일 때만 조회
        if (document.visibilityState === "visible") {
            loadMessages(false);
        }
    }, 1000);

    // 다른 탭 갔다가 다시 돌아오면 1초 안 기다리고 즉시 새로고침
    document.addEventListener("visibilitychange", () => {
        if (document.visibilityState === "visible" && pollTimer !== null) {
            loadMessages(false);
        }
    });
}