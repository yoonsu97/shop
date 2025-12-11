/** 닉네임 수정 UI 전환 **/
function startEditNickname() {
    document.getElementById("nickText").style.display = "none";
    document.getElementById("nickEditBtn").style.display = "none";
    document.getElementById("nickForm").style.display = "flex";
}

function cancelEditNickname() {
    document.getElementById("nickText").style.display = "inline";
    document.getElementById("nickEditBtn").style.display = "inline-block";
    document.getElementById("nickForm").style.display = "none";
}

/** 아코디언 **/
document.addEventListener("DOMContentLoaded", () => {
    const buttons = document.querySelectorAll(".accordion-btn");

    buttons.forEach(btn => {
        btn.addEventListener("click", () => {
            const targetId = btn.dataset.target;
            const box = document.getElementById(targetId);

            btn.classList.toggle("active");
            box.classList.toggle("show");
        });
    });

    /** Flash 메시지 alert 처리 */
    const success = document.getElementById("successMsg")?.value;
    const error = document.getElementById("errorMsg")?.value;

    if (success) alert(success);
    if (error) alert(error);

    /** ⭐ 등급 진행도 바 애니메이션 **/
    const progressFill = document.querySelector(".grade-progress-fill");
    if (progressFill) {
        const targetWidth = progressFill.getAttribute("data-width");
        progressFill.style.width = targetWidth + "%";
    }
});
