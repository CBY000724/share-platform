// 이 스크립트는 대여 상세 화면과 토스 인증에서 돌아온 결제 확인 화면이 함께 사용합니다.
// 결제 확인 화면에서는 서버가 만든 폼을 제출해 인증 정보를 승인 요청으로 넘깁니다.
const confirmation = document.getElementById("payment-confirm");
if (confirmation) {
    confirmation.requestSubmit();
}

// 주의사항 팝업이 렌더링된 대여 상세 화면에서만 아래 버튼과 폼을 연결합니다.
const notice = document.getElementById("payment-notice");
if (notice) {
    // 팝업 안의 폼에는 결제 준비 주소와 금액, 서버가 발급한 CSRF 토큰이 들어 있습니다.
    const form = notice.querySelector("form");
    // 상세의 결제하기 버튼, 팝업의 확인 버튼, 오류를 보여줄 영역을 각각 찾습니다.
    const openButton = document.getElementById("payment-open");
    const submitButton = form.querySelector("button[type='submit']");
    const errorMessage = document.getElementById("payment-notice-error");
    // 상세에서 결제하기를 누르면 주의사항을 엽니다. 돌아가기는 창을 닫고 요청을 보내지 않습니다.
    openButton.addEventListener("click", () => notice.showModal());
    document.getElementById("payment-close").addEventListener("click", () => notice.close());
    // 목록의 결제하기 링크에 붙은 #payment로 들어오면 상세에서 같은 팝업을 바로 엽니다.
    if (location.hash === "#payment") {
        notice.showModal();
    }

    form.addEventListener("submit", async event => {
        // 폼을 제출해 페이지를 이동하는 대신, 현재 화면에서 결제 준비 요청을 보냅니다.
        event.preventDefault();
        // 응답을 받기 전에 확인 버튼을 여러 번 누르지 못하도록 잠그고 이전 오류를 숨깁니다.
        submitButton.disabled = true;
        errorMessage.hidden = true;
        try {
            // 외부 SDK가 로드되지 않았으면 SDK 호출 전에 팝업으로 이유를 안내합니다.
            if (typeof TossPayments !== "function") {
                throw new Error("결제창을 불러오지 못했습니다. 다시 시도해 주세요.");
            }
            // 기존 HTML 폼과 같은 방식으로 금액과 CSRF 토큰을 POST합니다. 응답은 결제 주문 JSON입니다.
            const response = await fetch(form.action, {
                method: "POST",
                body: new URLSearchParams(new FormData(form)),
                headers: { Accept: "application/json" }
            });
            const checkout = await response.json();
            // 승인 상태, 가격, 키 설정 등에 문제가 있으면 서버가 보낸 안내를 보여줍니다.
            if (!response.ok) {
                throw new Error(checkout.message || "결제 준비에 실패했습니다. 상세 페이지를 새로고침해 주세요.");
            }
            // 서버가 준비하는 동안 사용자가 팝업을 닫았다면 뒤늦게 결제창을 열지 않습니다.
            if (!notice.open) return;
            // 금액과 주문번호는 서버 응답값을 쓰고, 콜백 주소는 토스에 보낼 수 있게 절대 URL로 만듭니다.
            const amount = { currency: "KRW", value: checkout.amount };
            const request = {
                orderId: checkout.orderId,
                // 토스의 주문명 길이 제한에 맞추고 제목이 비어 있으면 기본 이름을 사용합니다.
                orderName: form.dataset.itemTitle.slice(0, 100) || "물품 대여",
                successUrl: new URL(form.dataset.successUrl, location.origin).href,
                failUrl: new URL(form.dataset.failUrl, location.origin).href
            };
            // 자체 팝업을 닫은 다음 토스 결제창을 엽니다. 열려 있는 동안 상세 버튼도 잠급니다.
            notice.close();
            openButton.disabled = true;
            await openPaymentWindow(checkout.clientKey, amount, request, checkout.demo);
        } catch (error) {
            showError(error);
        } finally {
            // 준비 요청이 끝나면 팝업의 확인 버튼을 다시 사용할 수 있도록 합니다.
            submitButton.disabled = false;
        }
    });

    // 실제 토스페이먼츠 결제창을 띄우는 함수입니다.
    async function openPaymentWindow(clientKey, amount, request, demo) {
        // 공개 키로 결제창 SDK를 초기화합니다. 앱의 회원 정보는 토스 고객 식별자로 넘기지 않습니다.
        const widgets = TossPayments(clientKey).widgets({ customerKey: TossPayments.ANONYMOUS });
        // SDK에 서버 확정 금액을 먼저 설정한 뒤 주문명이 표시되는 결제창을 렌더링합니다.
        await widgets.setAmount(amount);
        const paymentWindow = await widgets.renderPaymentWindow({ orderName: request.orderName });
        let requesting = false;

        // 사용자가 토스 창을 닫으면 상세의 결제하기 버튼을 다시 사용할 수 있습니다.
        paymentWindow.on("cancel", () => { openButton.disabled = false; });
        paymentWindow.on("paymentRequest", async ({ paymentMethod }) => {
            // 토스 창 안에서 결제 버튼을 누를 때 이 이벤트가 발생합니다. 처리 중 중복 클릭은 무시합니다.
            if (requesting) return;
            requesting = true;
            try {
                if (demo) {
                    const demoForm = document.getElementById("payment-demo-complete");
                    demoForm.elements.namedItem("orderId").value = request.orderId;
                    demoForm.requestSubmit();
                    return;
                }
                // 이 구현에서 허용하는 CARD에는 카드 기반 간편결제도 포함됩니다. 계좌이체 등은 안내를 표시합니다.
                if (paymentMethod.method !== "CARD") {
                    throw new Error("카드 또는 카드 기반 간편결제를 선택해 주세요.");
                }
                // 결제수단 인증을 요청합니다. 토스가 인증 결과에 따라 successUrl 또는 failUrl로 이동시킵니다.
                await widgets.requestPayment(request);
            } catch (error) {
                // 잘못된 결제수단이나 SDK 오류가 발생하면 토스 창을 닫고 우리 팝업에 오류를 표시합니다.
                try {
                    await paymentWindow.destroy();
                } finally {
                    showError(error);
                }
            } finally {
                // 오류로 끝났거나 요청이 반환됐을 때 중복 요청 방지 표시를 해제합니다.
                requesting = false;
            }
        });
    }

    // 서버 또는 SDK에서 받은 오류를 주의사항 팝업에서 안내하고 결제 재시도를 가능하게 합니다.
    function showError(error) {
        openButton.disabled = false;
        // 로그인 화면 등 JSON이 아닌 응답이 돌아오면 내부 파싱 오류 대신 새로고침 안내를 표시합니다.
        errorMessage.textContent = error instanceof SyntaxError
            ? "결제 준비에 실패했습니다. 상세 페이지를 새로고침해 주세요."
            : error.message;
        errorMessage.hidden = false;
        if (!notice.open) notice.showModal();
    }
}
