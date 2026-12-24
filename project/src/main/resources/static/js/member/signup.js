// 회원가입 화면: 비밀번호 비교는 브라우저에서, 아이디 중복 조회는 서버에서 처리합니다.
// 1. HTML 요소 찾기: HTML 아래에서 이 파일을 불러오므로 입력칸과 버튼을 바로 찾습니다.
const signupForm = document.getElementById("signup-form");
const password = document.getElementById("password");
const passwordConfirm = document.getElementById("password-confirm");
const passwordMessage = document.getElementById("password-match-message");

const usernameInput = document.getElementById("username");
const usernameCheckButton = document.getElementById("username-check-button");
const usernameMessage = document.getElementById("username-check-message");

// 비밀번호 조건 검사: 길이·허용 문자·특수문자 포함 여부를 서버와 동일하게 검사합니다.
const passwordLengthRule = document.getElementById("password-length-rule");
const passwordSpecialRule = document.getElementById("password-special-rule");
const passwordAllowedRule = document.getElementById("password-allowed-rule");

// 색뿐 아니라 기호도 바꿔 조건 충족 여부를 구분합니다.
function showPasswordRule(element, passed, text) {
    if (password.value === "") {
        element.className = "";
        element.textContent = "○ " + text;
    } else {
        element.className = passed ? "success" : "error";
        element.textContent = (passed ? "✓ " : "✕ ") + text;
    }
}

function checkPasswordRules() {
    const validLength = password.value.length >= 8 && password.value.length <= 20;
    // ^와 $는 처음부터 끝까지, +는 허용 문자가 하나 이상 이어져야 한다는 뜻입니다.
    const allowedCharacters = /^[A-Za-z0-9!@#$%^&*]+$/.test(password.value);
    // 정규식의 대괄호 안에 있는 특수문자 중 하나라도 있으면 true입니다.
    const hasSpecial = /[!@#$%^&*]/.test(password.value);
    showPasswordRule(passwordLengthRule, validLength, "8~20자");
    showPasswordRule(passwordSpecialRule, hasSpecial, "특수문자 !@#$%^&* 중 하나 이상 포함");

    showPasswordRule(passwordAllowedRule, allowedCharacters, "영문·숫자·!@#$%^&*만 사용 (한글·공백 불가)");

    if (password.value === "") {
        password.setCustomValidity(""); // 빈 값은 HTML의 required가 검사합니다.
    } else if (!validLength) {
        password.setCustomValidity("비밀번호는 8~20자로 입력해 주세요.");
    } else if (!allowedCharacters) {
        password.setCustomValidity("비밀번호는 영문·숫자·특수문자 !@#$%^&*만 사용할 수 있습니다.");
    } else if (!hasSpecial) {
        password.setCustomValidity("특수문자 !@#$%^&* 중 하나 이상을 포함해 주세요.");
    } else {
        password.setCustomValidity("");
    }
    return validLength && allowedCharacters && hasSpecial;
}

password.addEventListener("input", checkPasswordRules);
// 새로고침 시 브라우저가 입력값을 복원한 경우에도 조건을 표시합니다.
checkPasswordRules();

// 2. 비밀번호 일치 검사: 같으면 true, 다르면 false를 반환하고 문구·색상을 바꿉니다.
function checkPasswords() {
    // 확인란을 입력하기 전에는 오류를 표시하지 않습니다.
    if (passwordConfirm.value === "") {
        passwordMessage.textContent = "";
        passwordMessage.className = "help-text";
        passwordConfirm.setCustomValidity("");
        return true;
    }

    // value는 입력값, textContent는 안내 문구, className은 적용할 CSS 클래스입니다.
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

// 3. 비밀번호 입력·제출 이벤트 연결
// 어느 쪽을 고쳐도 현재 입력값으로 다시 비교합니다.
password.addEventListener("input", checkPasswords);
passwordConfirm.addEventListener("input", checkPasswords);

// 제출 직전에도 비교합니다. 불일치하면 전송을 막고 브라우저 오류 안내를 표시합니다.
signupForm.addEventListener("submit", function (event) {
    if (!checkPasswordRules()) {
        event.preventDefault();
        password.reportValidity();
        return;
    }
    if (!checkPasswords()) {
        event.preventDefault();
        passwordConfirm.reportValidity();
    }
});

// 4. 아이디 입력 변경: 이전 아이디의 중복 확인 문구·오류를 초기화합니다.

usernameInput.addEventListener("input", function () {
    // 아이디가 달라지면 이전 확인 결과를 그대로 사용하지 않습니다.
    usernameMessage.textContent = "";
    usernameMessage.className = "help-text";
    usernameInput.setCustomValidity("");
});

// 5. 중복 확인 클릭: 입력 검사 -> GET 요청 -> 응답 표시 -> 버튼 복구
usernameCheckButton.addEventListener("click", function () {
    // 이전 중복 오류를 먼저 해제한 뒤 required·pattern 등 HTML 조건을 검사합니다.
    usernameInput.setCustomValidity("");
    if (!usernameInput.checkValidity()) {
        usernameInput.reportValidity();
        return;
    }

    // 요청 당시 아이디를 보관하고, HTML의 data-check-url로 요청 주소를 만듭니다.
    const checkedUsername = usernameInput.value;
    const url = usernameCheckButton.getAttribute("data-check-url")
            + "?username=" + encodeURIComponent(checkedUsername);
    // 응답을 기다리는 동안 중복 클릭을 막고 진행 문구를 표시합니다.
    usernameCheckButton.disabled = true;
    usernameMessage.textContent = "확인 중입니다.";
    usernameMessage.className = "help-text";

    // method 생략 시 기본은 GET입니다. Accept는 JSON 응답을 받고 싶다는 뜻입니다.
    fetch(url, { headers: { "Accept": "application/json" } })
        // 첫 번째 then: 응답 상태를 확인하고 JSON 본문을 읽습니다.
        .then(function (response) {
            if (!response.ok) {
                throw new Error("아이디 확인에 실패했습니다. 잠시 후 다시 시도해 주세요.");
            }
            return response.json();
        })
        // 두 번째 then: 앞에서 읽은 데이터의 available·message를 화면에 반영합니다.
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
        // 요청·응답 처리 실패를 안내합니다. 위에서 거절한 HTTP 응답도 여기로 옵니다.
        .catch(function (error) {
            if (usernameInput.value !== checkedUsername) return;
            usernameMessage.textContent = error.message;
            usernameMessage.className = "help-text error";
        })
        // 성공·실패와 관계없이 중복 확인 버튼을 다시 사용할 수 있게 합니다.
        .finally(function () {
            usernameCheckButton.disabled = false;
        });
});

// 6. 가입 주소 검색: 외부 검색창의 결과를 입력칸에 채웁니다. DB 저장은 가입 POST에서 처리합니다.
// 부평동 코드인지 검사
const allowedAddressBcode = "2823710100";
const addressBcodeInput = document.getElementById("address-bcode");
const postcodeInput = document.getElementById("postcode");
const roadAddressInput = document.getElementById("road-address");
const detailAddressInput = document.getElementById("detail-address");
const addressSearchButton = document.getElementById("address-search-button");
const addressMessage = document.getElementById("address-message");

addressSearchButton.addEventListener("click", function () {
    // 외부 스크립트를 불러오지 못했을 때 JS 전체가 중단되지 않도록 안내합니다.
    if (!window.kakao || !window.kakao.Postcode) {
        addressMessage.textContent = "주소 검색을 불러오지 못했습니다. 인터넷 연결을 확인한 뒤 새로고침해 주세요.";
        addressMessage.className = "help-text error";
        return;
    }
    new kakao.Postcode({
        // 사용자가 검색 결과를 선택하면 서비스가 data에 주소 정보를 전달합니다.
        oncomplete: function (data) {
            // 도로명주소에는 동 이름이 없을 수 있으므로 법정동 코드로 검사합니다.
            if (data.bcode !== allowedAddressBcode) {
                addressBcodeInput.value = "";
                postcodeInput.value = "";
                roadAddressInput.value = "";
                detailAddressInput.value = "";
                addressMessage.textContent = "인천광역시 부평구 부평동 주소로만 가입할 수 있습니다.";
                addressMessage.className = "help-text error";
                return;
            }
            // 지번을 선택한 경우에도 연결된 도로명주소를 사용합니다.
            const roadAddress = data.roadAddress || data.autoRoadAddress;
            if (!roadAddress || !/^[0-9]{5}$/.test(data.zonecode)) {
                addressMessage.textContent = "도로명주소가 있는 검색 결과를 선택해 주세요.";
                addressMessage.className = "help-text error";
                return;
            }
            addressBcodeInput.value = data.bcode;
            postcodeInput.value = data.zonecode;
            roadAddressInput.value = roadAddress;
            // 주소를 다시 선택하면 이전 건물의 동·호수가 남지 않게 지웁니다.
            detailAddressInput.value = "";
            addressMessage.textContent = "주소가 선택되었습니다. 상세주소가 있으면 입력해 주세요.";
            addressMessage.className = "help-text";
            detailAddressInput.focus();
        }
    }).open();
});

signupForm.addEventListener("submit", function (event) {
    // readonly 입력칸은 브라우저 기본 필수 검사에서 제외될 수 있어 별도로 확인합니다.
    // 서버에서도 법정동 코드와 필수값을 다시 검사합니다.
    if (addressBcodeInput.value !== allowedAddressBcode
            || !postcodeInput.value.trim() || !roadAddressInput.value.trim()) {
        event.preventDefault();
        addressMessage.textContent = "주소 검색으로 부평동 주소를 선택해 주세요.";
        addressMessage.className = "help-text error";
        addressSearchButton.focus();
    }
});
