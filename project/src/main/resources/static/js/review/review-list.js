(() => {
    const list = document.querySelector("[data-review-list-api]");
    if (!list) return;

    const status = list.querySelector("[data-review-list-status]");
    const count = list.querySelector("[data-review-list-count]");
    const periods = list.querySelectorAll("[data-review-list-period]");
    let results = list.querySelector("[data-review-list-results]");
    let latestRequest = 0;

    list.addEventListener("click", event => {
        const link = event.target.closest("[data-review-list-period], .list-pagination a");
        if (!link || event.defaultPrevented || event.button !== 0 ||
            event.ctrlKey || event.metaKey || event.shiftKey || event.altKey) return;
        event.preventDefault();
        loadReviews(new URL(link.href), "pushState");
    });
    window.addEventListener("popstate", () => loadReviews(new URL(window.location.href), "replaceState"));

    async function loadReviews(pageUrl, historyAction) {
        const requestId = ++latestRequest;
        const apiUrl = new URL(list.dataset.reviewListApi, window.location.origin);
        apiUrl.search = pageUrl.search;
        status.hidden = false;
        status.textContent = "후기를 불러오는 중입니다.";
        results.setAttribute("aria-busy", "true");

        try {
            const response = await fetch(apiUrl, { headers: { Accept: "text/html" } });
            if (!response.ok) throw new Error("후기 조회 실패");
            const html = await response.text();
            if (requestId !== latestRequest) return;

            const page = new DOMParser().parseFromString(html, "text/html");
            const nextResults = page.querySelector("[data-review-list-results]");
            if (!nextResults) throw new Error("후기 목록 응답이 없습니다.");

            const { period, page: pageNumber, count: reviewCount } = nextResults.dataset;
            periods.forEach(link => {
                const selected = link.dataset.reviewListPeriod === period;
                link.classList.toggle("btn-outline", !selected);
                if (selected) link.setAttribute("aria-current", "true");
                else link.removeAttribute("aria-current");
            });
            count.textContent = `후기 ${reviewCount}건`;
            results.replaceWith(nextResults);
            results = nextResults;
            status.hidden = true;
            if (pageNumber === "1") pageUrl.searchParams.delete("page");
            else pageUrl.searchParams.set("page", pageNumber);
            history[historyAction](null, "", pageUrl);
        } catch {
            if (requestId !== latestRequest) return;
            results.removeAttribute("aria-busy");
            if (historyAction === "replaceState") {
                window.location.reload();
                return;
            }
            status.textContent = "후기를 불러오지 못했어요. 다시 선택해 주세요.";
        }
    }
})();
