// 표시 방식만 전환하며 입력값·name·검증 속성은 변경하지 않습니다.
(() => {
    function initializePasswordVisibility() {
        const controls = [];
        document.querySelectorAll('input[data-password-toggle]').forEach(input => {
            if (!input.id || input.closest('.auth-password-control')) return;

            const label = document.querySelector(`label[for="${input.id}"]`);
            const fieldName = label ? label.textContent.trim() : '비밀번호';
            const wrapper = document.createElement('div');
            wrapper.className = 'auth-password-control';
            input.before(wrapper);
            wrapper.append(input);

            const button = document.createElement('button');
            button.type = 'button';
            button.className = 'auth-password-toggle';
            button.setAttribute('aria-controls', input.id);
            button.setAttribute('aria-label', `${fieldName} 표시`);
            // 고정된 접근성 이름과 눌림 상태로 현재 표시 여부를 전달합니다.
            button.innerHTML = `<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.7" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true" focusable="false">
                <path d="M2 12s3.5-7 10-7 10 7 10 7-3.5 7-10 7S2 12 2 12Z"/>
                <circle cx="12" cy="12" r="3"/>
                <path class="password-eye-slash" d="m3 3 18 18"/>
            </svg><span class="auth-password-toggle-text"></span>`;
            const text = button.querySelector('.auth-password-toggle-text');

            function setVisible(visible) {
                const start = input.selectionStart;
                const end = input.selectionEnd;
                input.type = visible ? 'text' : 'password';
                button.setAttribute('aria-pressed', String(visible));
                button.title = `${fieldName} ${visible ? '숨기기' : '보기'}`;
                text.textContent = visible ? '숨기기' : '보기';
                if (start !== null && end !== null) input.setSelectionRange(start, end);
            }

            button.addEventListener('click', () => setVisible(input.type === 'password'));
            wrapper.append(button);
            setVisible(false);
            controls.push({ input, setVisible });
        });

        // 뒤로 가기로 화면을 복원하거나 폼을 보낼 때는 다시 가립니다.
        window.addEventListener('pageshow', () => controls.forEach(control => control.setVisible(false)));
        const forms = new Set(controls.map(control => control.input.form).filter(Boolean));
        forms.forEach(form => {
            form.addEventListener('submit', () => controls.forEach(control => {
                if (control.input.form === form) control.setVisible(false);
            }));
            form.addEventListener('reset', () => controls.forEach(control => {
                if (control.input.form === form) control.setVisible(false);
            }));
        });
    }

    if (document.readyState === 'loading') {
        document.addEventListener('DOMContentLoaded', initializePasswordVisibility, { once: true });
    } else {
        initializePasswordVisibility();
    }
})();
