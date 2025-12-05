document.addEventListener("DOMContentLoaded", () => {

    const email = document.getElementById("email");
    const password = document.getElementById("password");
    const passwordCheck = document.getElementById("passwordCheck");
    const name = document.getElementById("name");
    const nickname = document.getElementById("nickname");
    const phone = document.getElementById("phone");
    const agree = document.getElementById("agree");

    const emailMsg = document.getElementById("emailMsg");
    const passwordMsg = document.getElementById("passwordMsg");
    const passwordCheckMsg = document.getElementById("passwordCheckMsg");
    const nicknameMsg = document.getElementById("nicknameMsg");
    const phoneMsg = document.getElementById("phoneMsg");
    const agreeMsg = document.getElementById("agreeMsg");

    let check = {
        email: false,
        password: false,
        passwordCheck: false,
        nickname: false,
        phone: false,
        agree: false
    };

    /* ---------------- 전화번호 실시간 하이픈 처리 ---------------- */
    phone.addEventListener("input", (e) => {
        let value = e.target.value.replace(/[^0-9]/g, ""); // 숫자만 유지
        let result = "";

        if (value.length < 4) {
            result = value;
        } else if (value.length < 7) {
            result = value.slice(0, 3) + "-" + value.slice(3);
        } else {
            result = value.slice(0, 3) + "-" + value.slice(3, 7) + "-" + value.slice(7, 11);
        }

        e.target.value = result;
    });

    /* ---------------- 이메일 검증 ---------------- */
    email.addEventListener("blur", () => {
        const val = email.value.trim();
        if (!val || !val.includes("@") || !val.includes(".")) {
            setInvalid(email, emailMsg, "이메일 형식이 올바르지 않습니다.");
            check.email = false;
            return;
        }

        fetch(`/auth/api/check-email?email=${val}`)
            .then(res => res.json())
            .then(isAvailable => {
                if (!isAvailable) {
                    setInvalid(email, emailMsg, "이미 사용 중인 이메일입니다.");
                    check.email = false;
                } else {
                    setValid(email, emailMsg, "");
                    check.email = true;
                }
            });
    });

    /* ---------------- 비밀번호 검증 ---------------- */
    password.addEventListener("input", () => {
        const val = password.value;

        const strong = val.length >= 8 &&
            /[0-9]/.test(val) &&
            /[a-zA-Z]/.test(val) &&
            /[^a-zA-Z0-9]/.test(val);

        if (!strong) {
            setInvalid(password, passwordMsg, "8자 이상, 영문/숫자/특수문자 포함해야 합니다.");
            check.password = false;
        } else {
            setValid(password, passwordMsg, "");
            check.password = true;
        }
    });

    /* ---------------- 비밀번호 확인 ---------------- */
    passwordCheck.addEventListener("input", () => {
        if (passwordCheck.value !== password.value) {
            setInvalid(passwordCheck, passwordCheckMsg, "비밀번호가 일치하지 않습니다.");
            check.passwordCheck = false;
        } else {
            setValid(passwordCheck, passwordCheckMsg, "");
            check.passwordCheck = true;
        }
    });

    /* ---------------- 닉네임 중복 검증 ---------------- */
    nickname.addEventListener("blur", () => {
        const val = nickname.value.trim();
        if (val.length < 2) {
            setInvalid(nickname, nicknameMsg, "닉네임은 2자 이상이어야 합니다.");
            check.nickname = false;
            return;
        }

        fetch(`/auth/api/check-nickname?nickname=${val}`)
            .then(res => res.json())
            .then(isAvailable => {
                if (!isAvailable) {
                    setInvalid(nickname, nicknameMsg, "이미 사용 중인 닉네임입니다.");
                    check.nickname = false;
                } else {
                    setValid(nickname, nicknameMsg, "");
                    check.nickname = true;
                }
            });
    });

    /* ---------------- 전화번호 검증 및 중복 ---------------- */
    phone.addEventListener("blur", () => {
        const val = phone.value.trim();
        const reg = /^010-\d{4}-\d{4}$/;

        if (!reg.test(val)) {
            setInvalid(phone, phoneMsg, "전화번호 형식이 올바르지 않습니다. (010-0000-0000)");
            check.phone = false;
            return;
        }

        fetch(`/auth/api/check-phone?phone=${val}`)
            .then(res => res.json())
            .then(isAvailable => {
                if (!isAvailable) {
                    setInvalid(phone, phoneMsg, "이미 등록된 전화번호입니다.");
                    check.phone = false;
                } else {
                    setValid(phone, phoneMsg, "");
                    check.phone = true;
                }
            });
    });

    /* ---------------- 개인정보 동의 ---------------- */
    agree.addEventListener("change", () => {
        if (agree.checked) {
            check.agree = true;
            agreeMsg.textContent = "";
        } else {
            check.agree = false;
            agreeMsg.style.color = "red";
            agreeMsg.textContent = "필수 항목입니다.";
        }
    });

    /* ---------------- 최종 제출 시 검증 ---------------- */
    document.getElementById("signupForm").addEventListener("submit", (e) => {

        if (!Object.values(check).every(v => v === true)) {
            e.preventDefault();
            alert("입력 내용을 다시 확인해주세요.");
        }
    });

});

/* ---------------- 공통 유틸 ---------------- */
function setInvalid(input, msgBox, msg) {
    input.classList.remove("valid-input");
    input.classList.add("invalid-input");
    msgBox.textContent = msg;
    msgBox.style.color = "red";
}

function setValid(input, msgBox, msg) {
    input.classList.remove("invalid-input");
    input.classList.add("valid-input");
    msgBox.textContent = msg;
    msgBox.style.color = "green";
}
