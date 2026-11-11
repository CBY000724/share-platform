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

// 아이디 중복 확인은 페이지 이동 없이 GET API로 조회합니다.
const usernameInput = document.getElementById("username");
const usernameCheckButton = document.getElementById("username-check-button");
const usernameMessage = document.getElementById("username-check-message");

usernameInput.addEventListener("input", function () {
    // 아이디가 달라지면 이전 확인 결과를 그대로 사용하지 않습니다.
    usernameMessage.textContent = "";
    usernameMessage.className = "help-text";
    usernameInput.setCustomValidity("");
});

usernameCheckButton.addEventListener("click", function () {
    usernameInput.setCustomValidity("");
    if (!usernameInput.checkValidity()) {
        usernameInput.reportValidity();
        return;
    }

    const checkedUsername = usernameInput.value;
    const url = usernameCheckButton.getAttribute("data-check-url")
            + "?username=" + encodeURIComponent(checkedUsername);
    usernameCheckButton.disabled = true;
    usernameMessage.textContent = "확인 중입니다.";
    usernameMessage.className = "help-text";

    fetch(url, { headers: { "Accept": "application/json" } })
        .then(function (response) {
            if (!response.ok) {
                throw new Error("아이디 확인에 실패했습니다. 잠시 후 다시 시도해 주세요.");
            }
            return response.json();
        })
        .then(function (result) {
            // 응답을 기다리는 동안 입력값이 바뀌었다면 이전 결과는 표시하지 않습니다.
            if (usernameInput.value !== checkedUsername) return;
            usernameMessage.textContent = result.message;
            if (result.available) {
                usernameMessage.className = "help-text success";
                usernameInput.setCustomValidity("");
            } else {
                usernameMessage.className = "help-text error";
                usernameInput.setCustomValidity(result.message);
            }
        })
        .catch(function (error) {
            if (usernameInput.value !== checkedUsername) return;
            usernameMessage.textContent = error.message;
            usernameMessage.className = "help-text error";
        })
        .finally(function () {
            usernameCheckButton.disabled = false;
        });
});
