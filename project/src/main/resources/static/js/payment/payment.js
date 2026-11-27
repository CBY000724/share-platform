const confirmation = document.getElementById("payment-confirm");
if (confirmation) {
    confirmation.requestSubmit();
}

const notice = document.getElementById("payment-notice");
if (notice) {
    const form = notice.querySelector("form");
    const openButton = document.getElementById("payment-open");
    const submitButton = form.querySelector("button[type='submit']");
    const errorMessage = document.getElementById("payment-notice-error");
    openButton.addEventListener("click", () => notice.showModal());
    document.getElementById("payment-close").addEventListener("click", () => notice.close());
    if (location.hash === "#payment") {
        notice.showModal();
    }

    form.addEventListener("submit", async event => {
        event.preventDefault();
        submitButton.disabled = true;
        errorMessage.hidden = true;
        try {
            if (typeof TossPayments !== "function") {
                throw new Error("결제창을 불러오지 못했습니다. 다시 시도해 주세요.");
            }
            const response = await fetch(form.action, {
                method: "POST",
                body: new URLSearchParams(new FormData(form)),
                headers: { Accept: "application/json" }
            });
            const checkout = await response.json();
            if (!response.ok) {
                throw new Error(checkout.message || "결제 준비에 실패했습니다. 상세 페이지를 새로고침해 주세요.");
            }
            if (!notice.open) return;
            const amount = { currency: "KRW", value: checkout.amount };
            const request = {
                orderId: checkout.orderId,
                orderName: form.dataset.itemTitle.slice(0, 100) || "물품 대여",
                successUrl: new URL(form.dataset.successUrl, location.origin).href,
                failUrl: new URL(form.dataset.failUrl, location.origin).href
            };
            notice.close();
            openButton.disabled = true;
            await openPaymentWindow(checkout.clientKey, amount, request);
        } catch (error) {
            showError(error);
        } finally {
            submitButton.disabled = false;
        }
    });

    async function openPaymentWindow(clientKey, amount, request) {
        const widgets = TossPayments(clientKey).widgets({ customerKey: TossPayments.ANONYMOUS });
        await widgets.setAmount(amount);
        const paymentWindow = await widgets.renderPaymentWindow({ orderName: request.orderName });
        let requesting = false;

        paymentWindow.on("cancel", () => { openButton.disabled = false; });
        paymentWindow.on("paymentRequest", async ({ paymentMethod }) => {
            if (requesting) return;
            requesting = true;
            try {
                if (paymentMethod.method !== "CARD") {
                    throw new Error("카드 또는 카드 기반 간편결제를 선택해 주세요.");
                }
                await widgets.requestPayment(request);
            } catch (error) {
                try {
                    await paymentWindow.destroy();
                } finally {
                    showError(error);
                }
            } finally {
                requesting = false;
            }
        });
    }

    function showError(error) {
        openButton.disabled = false;
        errorMessage.textContent = error instanceof SyntaxError
            ? "결제 준비에 실패했습니다. 상세 페이지를 새로고침해 주세요."
            : error.message;
        errorMessage.hidden = false;
        if (!notice.open) notice.showModal();
    }
}
