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
        if (mypageMenus[i].hash === "#" + panelId) {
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
    // 예전 즐겨찾기 주소도 새 등록 물품 페이지로 연결합니다.
    if (panelId === "my-items") {
        window.location.replace("/member/me/items");
        return;
    }
    if (panelId === "rentals" || panelId === "lending") {
        window.location.replace(panelId === "rentals" ? "/rental/borrower-list" : "/rental/lender-list");
        return;
    }
    showMypagePanel(panelId);
}

// 4. 메뉴 클릭·뒤로 가기 등으로 #값이 바뀌면 다시 표시합니다.
window.addEventListener("hashchange", showPanelFromAddress);
// 처음 열었을 때도 현재 주소에 맞는 영역을 표시합니다.
showPanelFromAddress();
