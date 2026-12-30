// 시연 계정은 입력만 하며 로그인 요청은 사용자가 직접 제출합니다.
(() => {
    const button = document.getElementById('fill-demo-account');
    const username = document.getElementById('login-username');
    const password = document.getElementById('login-password');
    const status = document.getElementById('demo-account-status');
    if (!button || !username || !password) return;

    button.addEventListener('click', () => {
        // 비밀번호 보기가 켜져 있어도 테스트 계정은 가린 상태로 입력합니다.
        const visibilityButton = password.closest('.auth-password-control')
            ?.querySelector('.auth-password-toggle');
        if (password.type !== 'password') {
            if (visibilityButton) visibilityButton.click();
            else password.type = 'password';
        }
        username.value = 'test1';
        password.value = 'Test1234!';
        [username, password].forEach(input => {
            input.dispatchEvent(new Event('input', { bubbles: true }));
            input.dispatchEvent(new Event('change', { bubbles: true }));
        });
        if (status) status.textContent = '테스트 계정을 입력했습니다. 로그인 버튼을 눌러 주세요.';
    });
})();
