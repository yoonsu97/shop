document.addEventListener("DOMContentLoaded", () => {
    const toast = document.getElementById("error-toast");
    if (toast) {

        // 약간의 딜레이 후 등장
        setTimeout(() => {
            toast.classList.add("show");
        }, 100);

        // 4초 뒤 자동 닫힘
        setTimeout(() => {
            toast.classList.remove("show");
        }, 4000);
    }
});

function closeToast() {
    const toast = document.getElementById("error-toast");
    if (toast) {
        toast.classList.remove("show");
    }
}

function showGooglePreparing() {
    alert("Google 로그인은 준비중입니다.");
}

