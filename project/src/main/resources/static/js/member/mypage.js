// 데이터 조회와 권한 검사는 서버가 담당합니다. 여기서는 표시할 영역만 바꿉니다.
const mypageMenus = document.querySelectorAll(".mypage-sidebar-nav a");
const mypagePanels = document.querySelectorAll(".mypage-panel");

function showMypagePanel(panelId) {
    const selectedPanel = document.getElementById(panelId);
    if (!selectedPanel || !selectedPanel.classList.contains("mypage-panel")) {
        panelId = "profile";
    }
    for (let i = 0; i < mypagePanels.length; i++) {
        mypagePanels[i].hidden = mypagePanels[i].id !== panelId;
    }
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

function showPanelFromAddress() {
    // #reviews처럼 주소 뒤에 붙은 이름을 읽습니다. 없거나 잘못된 값이면 내 정보입니다.
    const panelId = window.location.hash.substring(1);
    showMypagePanel(panelId);
}

window.addEventListener("hashchange", showPanelFromAddress);
showPanelFromAddress();
