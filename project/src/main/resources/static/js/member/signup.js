// HTML 아래에서 스크립트를 불러오므로 입력칸을 바로 찾을 수 있습니다.
const signupForm = document.getElementById("signup-form");
const password = document.getElementById("password");
const passwordConfirm = document.getElementById("password-confirm");
const passwordMessage = document.getElementById("password-match-message");

function checkPasswords() {
    // 확인란을 입력하기 전에는 오류를 표시하지 않습니다.
    if (passwordConfirm.value === "") {
        passwordMessage.textContent = "";
        passwordMessage.className = "help-text";
        passwordConfirm.setCustomValidity("");
        return true;
    }

    if (password.value === passwordConfirm.value) {
        passwordMessage.textContent = "비밀번호가 일치합니다.";
        passwordMessage.className = "help-text success";
        passwordConfirm.setCustomValidity("");
        return true;
    }

    passwordMessage.textContent = "비밀번호가 일치하지 않습니다.";
    passwordMessage.className = "help-text error";
    // 브라우저에도 오류를 알려 두 값이 다른 상태로 제출되지 않게 합니다.
    passwordConfirm.setCustomValidity("비밀번호가 일치하지 않습니다.");
    return false;
}

// 어느 쪽을 고쳐도 현재 입력값으로 다시 비교합니다.
password.addEventListener("input", checkPasswords);
passwordConfirm.addEventListener("input", checkPasswords);

signupForm.addEventListener("submit", function (event) {
    if (!checkPasswords()) {
        event.preventDefault();
        passwordConfirm.reportValidity();
    }
});
