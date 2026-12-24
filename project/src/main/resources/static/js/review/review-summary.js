(() => {
    const review = document.querySelector("[data-review-summary-url]");
    if (!review) return;

    const periods = review.querySelector("[data-review-periods]");
    const buttons = periods.querySelectorAll("[data-review-period]");
    const rating = review.querySelector("[data-review-rating]");
    const average = review.querySelector("[data-review-average]");
    const count = review.querySelector("[data-review-count]");
    const message = review.querySelector("[data-review-message]");
    const listLink = review.querySelector("[data-review-list-link]");
    const formatRating = new Intl.NumberFormat("ko-KR", {
        minimumFractionDigits: 1,
        maximumFractionDigits: 1
    });
    let latestRequest = 0;

    periods.hidden = false;
    buttons.forEach(button => button.addEventListener("click", () => loadSummary(button)));

    function showSummary(text, averageRating = null, reviewCount = 0) {
        rating.hidden = averageRating === null;
        average.textContent = rating.hidden ? "" : formatRating.format(averageRating);
        count.hidden = reviewCount === 0;
        count.textContent = count.hidden ? "" : `후기 ${reviewCount}개`;
        message.hidden = !text;
        message.textContent = text;
    }

    async function loadSummary(selected) {
        const requestId = ++latestRequest;
        const period = selected.dataset.reviewPeriod;
        const listUrl = new URL(listLink.href);
        listUrl.searchParams.set("period", period);
        listLink.href = listUrl.href;
        buttons.forEach(button => {
            button.setAttribute("aria-pressed", String(button === selected));
            button.classList.toggle("btn-outline", button !== selected);
        });
        showSummary("평점을 불러오는 중입니다.");

        try {
            const url = new URL(review.dataset.reviewSummaryUrl, window.location.origin);
            url.searchParams.set("period", period);
            const response = await fetch(url, { headers: { Accept: "application/json" } });
            if (!response.ok) throw new Error();
            const { reviewCount, averageRating } = await response.json();
            if (requestId !== latestRequest) return;

            if (reviewCount === 0) {
                showSummary(period === "ALL" ? "아직 작성된 후기가 없어요" : "해당 기간 후기 없음");
            } else {
                showSummary(averageRating === null ? "평점 표시 불가" : "", averageRating, reviewCount);
            }
        } catch {
            if (requestId === latestRequest) {
                showSummary("평점을 불러오지 못했어요. 다시 선택해 주세요.");
            }
        }
    }
})();
