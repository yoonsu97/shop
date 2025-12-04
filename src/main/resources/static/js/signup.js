signupForm.addEventListener("submit", async (e) => {
    e.preventDefault();

    // 초기화
    document.querySelectorAll(".field-error").forEach(el => el.textContent = "");
    document.querySelectorAll("input").forEach(el => el.classList.remove("valid", "input-error"));

    let hasError = false;

    // 이메일 형식
    if (!emailRegex.test(email.value.trim())) {
        emailMsg.textContent = "올바른 이메일 형식이 아닙니다.";
        email.classList.add("input-error");
        hasError = true;
    } else {
        // 이메일 중복 체크
        const res = await fetch(`/auth/check-email?email=${email.value.trim()}`);
        const available = await res.json();

        if (!available) {
            emailMsg.textContent = "이미 사용 중인 이메일입니다.";
            email.classList.add("input-error");
            hasError = true;
        } else {
            email.classList.add("valid");
        }
    }

    // 비밀번호
    if (password.value.length < 6) {
        pwMsg.textContent = "비밀번호는 최소 6자 이상이어야 합니다.";
        password.classList.add("input-error");
        hasError = true;
    } else {
        password.classList.add("valid");
    }

    // 비밀번호 확인
    if (password.value !== passwordConfirm.value) {
        pwConfirmMsg.textContent = "비밀번호가 일치하지 않습니다.";
        passwordConfirm.classList.add("input-error");
        hasError = true;
    } else {
        passwordConfirm.classList.add("valid");
    }

    // 이름
    if (nameInput.value.trim() === "") {
        nameMsg.textContent = "이름을 입력해주세요.";
        nameInput.classList.add("input-error");
        hasError = true;
    } else {
        nameInput.classList.add("valid");
    }

    // 닉네임
    if (nickname.value.trim() === "") {
        nicknameMsg.textContent = "닉네임을 입력해주세요.";
        nickname.classList.add("input-error");
        hasError = true;
    } else {
        nickname.classList.add("valid");
    }

    // 전화번호
    if (phone.value.length !== 13) {
        phoneMsg.textContent = "전화번호 형식이 올바르지 않습니다.";
        phone.classList.add("input-error");
        hasError = true;
    } else {
        phone.classList.add("valid");
    }

    // 약관
    if (!termsChk.checked) {
        termsMsg.textContent = "약관 동의가 필요합니다.";
        hasError = true;
    }

    // 제출
    if (!hasError) {
        signupForm.submit();   // ✔ 백엔드에 전달됨
    }
});
