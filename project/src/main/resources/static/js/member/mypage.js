// 마이페이지 메뉴 전환: 데이터 조회와 권한 검사는 서버가 담당합니다.
// 여기서는 이미 받은 HTML에서 표시할 영역만 바꿉니다.
// 1. 왼쪽 메뉴 링크와 오른쪽 본문 영역 찾기
const mypageMenus = document.querySelectorAll(".mypage-sidebar-nav a");
const mypagePanels = document.querySelectorAll(".mypage-panel");

// 2. 선택한 본문만 표시하고 왼쪽 메뉴에 선택 표시를 적용합니다.
function showMypagePanel(panelId) {
    // 존재하지 않거나 마이페이지 본문이 아닌 id이면 내 정보로 돌아갑니다.
    const selectedPanel = document.getElementById(panelId);
    if (!selectedPanel || !selectedPanel.classList.contains("mypage-panel")) {
        panelId = "profile";
    }
    // 선택한 영역만 hidden=false, 나머지는 hidden=true로 설정합니다.
    for (let i = 0; i < mypagePanels.length; i++) {
        mypagePanels[i].hidden = mypagePanels[i].id !== panelId;
    }
    // is-active는 CSS 선택 표시, aria-current는 현재 메뉴를 알리는 속성입니다.
    for (let i = 0; i < mypageMenus.length; i++) {
        if (mypageMenus[i].getAttribute("href") === "#" + panelId) {
            mypageMenus[i].classList.add("is-active");
            mypageMenus[i].setAttribute("aria-current", "true");
        } else {
            mypageMenus[i].classList.remove("is-active");
            mypageMenus[i].removeAttribute("aria-current");
        }
    }
}

// 3. 주소의 # 뒤에서 영역 id를 읽어 표시 함수에 전달합니다.
function showPanelFromAddress() {
    // #reviews처럼 주소 뒤에 붙은 이름을 읽습니다. 없거나 잘못된 값이면 내 정보입니다.
    const panelId = window.location.hash.substring(1);
    showMypagePanel(panelId);
}

// 4. 메뉴 클릭·뒤로 가기 등으로 #값이 바뀌면 다시 표시합니다.
window.addEventListener("hashchange", showPanelFromAddress);
// 처음 열었을 때도 현재 주소에 맞는 영역을 표시합니다.
showPanelFromAddress();

// 5. 마이페이지 대여 목록(내 물품 대여 관리 / 내가 빌린 물품) 상태별 필터링
document.querySelectorAll(".mypage-status-filter").forEach(filterBar => {
    const panel = filterBar.closest(".mypage-panel");
    if (!panel) return;

    const tabs = filterBar.querySelectorAll(".mypage-filter-tab");
    const items = panel.querySelectorAll(".mypage-review-list li[data-status]");
    const emptyMessage = panel.querySelector(".mypage-filter-empty");

    tabs.forEach(tab => {
        tab.addEventListener("click", () => {
            const selectedStatus = tab.dataset.filterStatus;

            // 클릭한 탭만 활성화 표시
            tabs.forEach(t => t.classList.toggle("is-active", t === tab));

            // 선택한 상태에 해당하는 항목만 표시
            let visibleCount = 0;
            items.forEach(item => {
                const matched = !selectedStatus || item.dataset.status === selectedStatus;
                item.hidden = !matched;
                if (matched) visibleCount++;
            });

            // 필터 결과가 없으면 안내 문구 표시
            if (emptyMessage) {
                emptyMessage.hidden = visibleCount > 0;
            }
        });
    });
});
// 5. 프로필 변경은 별도 화면 이동 없이 모달로 엽니다. 저장은 기존 POST 폼이 처리합니다.
const profileImageModal = document.getElementById("profile-image-modal");
const profileImageOpen = document.getElementById("profile-image-open");
const profileImageClose = document.getElementById("profile-image-close");

profileImageOpen.addEventListener("click", function () {
    profileImageModal.showModal();
    document.body.classList.add("mypage-modal-open");
});
profileImageClose.addEventListener("click", function () {
    profileImageModal.close();
});
// 모달 바깥의 어두운 배경을 클릭하면 닫습니다. 내부 여백 클릭은 닫지 않습니다.
profileImageModal.addEventListener("click", function (event) {
    const bounds = profileImageModal.getBoundingClientRect();
    if (event.target === profileImageModal &&
            (event.clientX < bounds.left || event.clientX > bounds.right ||
             event.clientY < bounds.top || event.clientY > bounds.bottom)) {
        profileImageModal.close();
    }
});
// ESC로 닫을 때도 실행됩니다. 파일 선택을 비우고 원래 버튼으로 초점을 돌립니다.
profileImageModal.addEventListener("close", function () {
    document.body.classList.remove("mypage-modal-open");
    profileImageModal.querySelector(".mypage-image-form").reset();
    profileImageOpen.focus();
});

