// 공통 프로필 모달: 화면 조회·이동과 별개로 기존 업로드 폼만 엽니다.
// 프로필 변경은 별도 화면 이동 없이 모달로 엽니다. 저장은 기존 POST 폼이 처리합니다.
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
