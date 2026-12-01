// 1. 로그인 정보·CSRF 토큰과 찜한 물품 번호를 공통으로 관리합니다.
(() => {
    const memberId = document.querySelector('meta[name="favorite-member-id"]').content;
    const token = document.querySelector('meta[name="_csrf"]').content;
    const tokenHeader = document.querySelector('meta[name="_csrf_header"]').content;
    const notice = document.getElementById("favorite-notice");
    const favoriteIds = new Set();
    const pendingIds = new Set();
    let ready = !memberId;
    let noticeTimer;

    function showNotice(message) {
        clearTimeout(noticeTimer);
        notice.textContent = message;
        notice.hidden = false;
        noticeTimer = setTimeout(() => { notice.hidden = true; }, 3500);
    }

    // 무한스크롤로 새 카드가 생겨도 이 함수로 하트 상태를 맞춥니다.
    function refreshButtons() {
        document.querySelectorAll("[data-favorite-id]").forEach(button => {
            const id = button.dataset.favoriteId;
            const ownItem = memberId && button.dataset.ownerId === memberId;
            const selected = favoriteIds.has(id);
            button.disabled = !!ownItem || !ready || pendingIds.has(id);
            button.setAttribute("aria-pressed", String(selected));
            button.setAttribute("aria-label", ownItem ? "내 물품은 찜할 수 없습니다" : selected ? "찜 해제" : "찜하기");
            button.textContent = button.classList.contains("favorite-heart")
                    ? selected ? "♥" : "♡" : selected ? "♥ 찜 해제" : "♡ 찜하기";
        });
    }

    // 2. 처음 열었을 때 DB에 저장된 찜 상태를 읽습니다.
    if (memberId) {
        fetch("/member/me/favorites/api", {headers: {Accept: "application/json"}})
            .then(response => {
                if (response.redirected || !response.ok) throw new Error("찜 상태를 불러오지 못했습니다. 새로고침해 주세요.");
                return response.json();
            })
            .then(ids => { ids.forEach(id => favoriteIds.add(String(id))); ready = true; refreshButtons(); })
            .catch(error => { showNotice(error.message); });
    }

    // 3. 서버 저장이 성공한 뒤에만 버튼과 마이페이지 목록을 바꿉니다.
    document.addEventListener("click", event => {
        const button = event.target.closest("[data-favorite-id]");
        if (!button) return;
        event.preventDefault();
        if (!memberId) {
            if (confirm("찜하기는 로그인이 필요합니다. 로그인 화면으로 이동할까요?")) location.href = "/member/login";
            return;
        }
        const id = button.dataset.favoriteId;
        if (!ready || pendingIds.has(id) || button.disabled) return;
        const adding = !favoriteIds.has(id);
        pendingIds.add(id);
        refreshButtons();
        fetch("/member/me/favorites/api/" + id + (adding ? "" : "/delete"), {
            method: "POST", headers: {Accept: "application/json", [tokenHeader]: token}
        })
            .then(response => {
                if (response.redirected || response.status === 401) throw new Error("로그인이 만료되었습니다. 다시 로그인해 주세요.");
                if (!response.ok) throw new Error(response.status === 403 ? "처리할 수 없습니다. 로그인 상태를 확인하고 새로고침해 주세요." : "찜 변경에 실패했습니다. 다시 시도해 주세요.");
                return response.json();
            })
            .then(result => {
                result.favorite ? favoriteIds.add(id) : favoriteIds.delete(id);
                if (!result.favorite) {
                    const card = document.querySelector('#favorites [data-favorite-card="' + id + '"]');
                    if (card) card.remove();
                }
                updateMypageCount();
                showNotice(result.favorite ? "내 찜목록에 추가했습니다." : "찜을 해제했습니다.");
            })
            .catch(error => { showNotice(error.message); })
            .finally(() => { pendingIds.delete(id); refreshButtons(); });
    });

    function updateMypageCount() {
        const panel = document.getElementById("favorites");
        if (!panel) return;
        const count = panel.querySelectorAll("[data-favorite-card]").length;
        document.querySelectorAll("[data-favorite-count]").forEach(label => { label.textContent = count; });
        document.getElementById("favorites-empty").hidden = count > 0;
    }

    window.FavoriteButtons = {refresh: refreshButtons};
    refreshButtons();
})();
