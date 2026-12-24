// 채팅 패널이 화면에 있을 때만 실행 (대기·대여불가 상태에는 id가 없어서 실행 안 함)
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

    // 2) 상태 기억용 변수
    const POLL_INTERVAL_MS = 3000; // 3초마다 새 메시지 확인
    let loading = false;           // 조회 요청 중복 방지
    let sending = false;           // 전송 요청 중복 방지 (Enter 연타 방지)
    let needReload = false;        // 조회 중에 전송이 끝나면 바로 한 번 더 조회
    let lastRenderKey = "";        // 직전에 그린 화면 상태 (변화 없으면 다시 안 그림)
    let pollTimer = null;          // 3초 자동 갱신 타이머 ID

    // -------------------------------------------------------------------------
    // [함수 1] 오류 문구 표시 / 숨김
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
    // [함수 2] 3초 자동 갱신 시작 / 중지
    // -------------------------------------------------------------------------
    function startPolling() {
        if (pollTimer !== null) return;
        pollTimer = setInterval(() => {
            // 다른 브라우저 탭을 보고 있을 때는 요청 안 보냄
            if (document.visibilityState === "visible") {
                loadMessages(false);
            }
        }, POLL_INTERVAL_MS);
    }

    function stopPolling() {
        if (pollTimer !== null) {
            clearInterval(pollTimer);
            pollTimer = null;
        }
    }

    // -------------------------------------------------------------------------
    // [함수 3] 날짜 문자열("2026-11-30T13:45:12") -> "11-30 13:45" 변환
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
    // [함수 4] 대여 상태에 따라 입력창 열기 / 닫기 + 자동 갱신 켜기 / 끄기
    // -------------------------------------------------------------------------
    function updateChatAvailability(canSend, rentalStatus) {
        if (canSend) {
            badge.textContent = "채팅 가능";
            form.hidden = false;
            closedBox.hidden = true;
            startPolling();
        } else {
            badge.textContent = "채팅 종료";
            form.hidden = true;
            closedBox.textContent = (rentalStatus === "반납")
                ? "반납이 완료되어 채팅이 종료되었습니다. 이전 대화 내역만 확인할 수 있습니다."
                : "취소된 대여 건은 채팅이 종료되었습니다. 이전 대화 내역만 확인할 수 있습니다.";
            closedBox.hidden = false;
            // 반납/취소 상태는 더 이상 새 메시지가 안 오므로 자동 갱신 중지
            stopPolling();
        }
    }

    // -------------------------------------------------------------------------
    // [함수 5] 메시지 목록을 화면에 그리기 (XSS 방지를 위해 textContent 사용)
    // -------------------------------------------------------------------------
    function renderMessages(messages, canSend) {
        messagesBox.innerHTML = "";

        // 대화가 0건이면 상태에 맞는 안내 문구 표시
        if (messages.length === 0) {
            const empty = document.createElement("p");
            empty.className = "muted rental-chat-empty";
            empty.textContent = canSend
                ? "아직 대화가 없습니다. 거래 장소나 시간을 편하게 물어보세요."
                : "이전 대화 내역이 없습니다.";
            messagesBox.appendChild(empty);
            return;
        }

        // 오래된 순서대로 말풍선 하나씩 생성해서 추가
        for (const msg of messages) {
            const row = document.createElement("div");
            row.className = msg.mine ? "rental-chat-row is-mine" : "rental-chat-row";

            const meta = document.createElement("div");
            meta.className = "rental-chat-meta";
            meta.textContent = `${msg.senderName} (${msg.senderRole}) · ${formatTime(msg.createdAt)}`;

            const bubble = document.createElement("div");
            bubble.className = "rental-chat-bubble";
            bubble.textContent = msg.content;

            row.appendChild(meta);
            row.appendChild(bubble);
            messagesBox.appendChild(row);
        }
    }

    // -------------------------------------------------------------------------
    // [함수 6] JSON 응답인지 확인 (세션 만료로 로그인 HTML이 돌아왔을 때 감지)
    // -------------------------------------------------------------------------
    function isJsonResponse(response) {
        const contentType = response.headers.get("content-type") || "";
        return !response.redirected && contentType.includes("application/json");
    }

    // -------------------------------------------------------------------------
    // [함수 7] 채팅 전체 조회 (GET /api/rental/{rentalId}/chat/messages)
    // -------------------------------------------------------------------------
    async function loadMessages(forceScroll) {
        if (loading) {
            if (forceScroll) needReload = true;
            return;
        }
        loading = true;

        try {
            const response = await fetch(`/api/rental/${rentalId}/chat/messages`, {
                headers: { Accept: "application/json" }
            });

            // 세션 만료·계정 정지 등으로 로그인 페이지 HTML이 온 경우 자동 갱신 중단
            if (!isJsonResponse(response)) {
                stopPolling();
                showError("로그인 상태가 만료되었습니다. 페이지를 새로고침해 주세요.");
                return;
            }

            const data = await response.json();
            if (!response.ok) {
                showError(data.message || "채팅 내역을 불러오지 못했습니다.");
                return;
            }

            clearError();

            // 지금 스크롤이 맨 아래 근처인지 미리 확인 (위쪽 대화 읽는 중이면 강제로 안 내림)
            const nearBottom = (messagesBox.scrollHeight - messagesBox.scrollTop - messagesBox.clientHeight) < 60;

            // 채팅 가능 여부(승인·대여중 vs 반납·취소) 반영
            updateChatAvailability(data.canSend, data.rentalStatus);

            const messages = data.messages || [];
            const lastId = messages.length > 0 ? messages[messages.length - 1].id : 0;
            const renderKey = `${data.canSend}:${messages.length}:${lastId}`;

            // 이전과 변화가 있을 때만 다시 그림 (변화 없으면 화면 안 건드림)
            if (renderKey !== lastRenderKey) {
                renderMessages(messages, data.canSend);
                lastRenderKey = renderKey;

                // 첫 로딩, 방금 전송, 맨 아래를 보고 있던 경우에만 스크롤을 맨 아래로 이동
                if (forceScroll || nearBottom) {
                    messagesBox.scrollTop = messagesBox.scrollHeight;
                }
            } else if (forceScroll) {
                messagesBox.scrollTop = messagesBox.scrollHeight;
            }
        } catch (error) {
            // 첫 로딩 실패 시에만 오류 문구 표시 (일시적 끊김은 다음 3초 갱신에서 복구)
            if (lastRenderKey === "") {
                showError("채팅 내역을 불러오지 못했습니다. 페이지를 새로고침해 주세요.");
            }
        } finally {
            loading = false;
            if (needReload) {
                needReload = false;
                loadMessages(true);
            }
        }
    }

    // -------------------------------------------------------------------------
    // [이벤트 1] 메시지 전송 (POST /api/rental/{rentalId}/chat/messages)
    // -------------------------------------------------------------------------
    form.addEventListener("submit", async event => {
        // 기본 폼 제출(페이지 새로고침) 막기
        event.preventDefault();
        if (sending) return;
        clearError();

        const content = input.value.trim();
        if (!content) {
            showError("메시지 내용을 입력해 주세요.");
            input.focus();
            return;
        }

        // Thymeleaf가 form 안에 자동으로 넣어 둔 CSRF 토큰 꺼내기
        const csrfInput = form.querySelector('input[name="_csrf"]');
        const csrfToken = csrfInput ? csrfInput.value : "";

        sending = true;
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

            if (!isJsonResponse(response)) {
                stopPolling();
                showError("로그인 상태가 만료되었습니다. 페이지를 새로고침해 주세요.");
                return;
            }

            const data = await response.json();
            if (!response.ok) {
                showError(data.message || "메시지를 전송하지 못했습니다.");
                // 방금 사이에 반납/취소돼서 409가 났으면 최신 상태로 갱신
                if (response.status === 409) {
                    loadMessages(false);
                }
                return;
            }

            // 전송 성공: 입력창 비우고 서버에서 최신 메시지 목록 바로 다시 불러오기
            input.value = "";
            await loadMessages(true);
            input.focus();
        } catch (error) {
            showError("네트워크 오류로 메시지를 보내지 못했습니다. 다시 시도해 주세요.");
        } finally {
            sending = false;
            submitButton.disabled = false;
        }
    });

    // -------------------------------------------------------------------------
    // [이벤트 2] Enter로 전송, Shift+Enter로 줄바꿈 (한글 조합 중 중복 전송 방지)
    // -------------------------------------------------------------------------
    input.addEventListener("keydown", event => {
        if (event.key === "Enter" && !event.shiftKey && !event.isComposing) {
            event.preventDefault();
            form.requestSubmit();
        }
    });

    // -------------------------------------------------------------------------
    // [시작] 처음 1회 전체 불러오기 (전송 가능한 상태면 loadMessages 안에서 3초 갱신 자동 시작)
    // -------------------------------------------------------------------------
    loadMessages(true);

    // 다른 탭 갔다 돌아오면 3초 안 기다리고 바로 갱신
    document.addEventListener("visibilitychange", () => {
        if (document.visibilityState === "visible" && pollTimer !== null) {
            loadMessages(false);
        }
    });
}