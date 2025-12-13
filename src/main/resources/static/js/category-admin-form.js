document.addEventListener("DOMContentLoaded", () => {

    const parentSelect = document.getElementById("parentId");
    const subInput = document.getElementById("subCategoryName");     // 등록용
    const nameHidden = document.getElementById("nameHidden");
    const mainInput = document.getElementById("mainCategoryName");
    const mainHidden = document.getElementById("mainCategoryNameHidden");
    const form = document.getElementById("categoryForm");

    /* ===============================
       🔥 서버 에러 alert 처리
    =============================== */
    const errorBox = document.getElementById("serverErrorMessage");
    if (errorBox && errorBox.textContent.trim() !== "") {
        alert(errorBox.textContent.trim());
    }

    /* ===============================
       등록 폼 제어
    =============================== */
    if (!parentSelect) return;

    function updateState() {
        const parentId = parentSelect.value.trim();

        if (parentId === "") {
            mainInput.disabled = false;
            mainInput.placeholder = "새 대분류명을 입력하세요";
        } else {
            mainInput.disabled = true;
            mainInput.value = "";
            mainInput.placeholder = "대분류 선택 시 자동 적용";
        }
    }

    parentSelect.addEventListener("change", updateState);
    updateState();

    /* ===============================
       등록 submit 처리
    =============================== */
    form.addEventListener("submit", (e) => {

        // 수정 모드는 JS 개입 ❌ (서버 검증만 사용)
        if (!subInput) return;

        const parentId = parentSelect.value.trim();
        const mainName = mainInput.value.trim();
        const subName = subInput.value.trim();

        if (subName === "") {
            alert("소분류명을 입력하세요.");
            e.preventDefault();
            return;
        }

        if (parentId !== "") {
            nameHidden.value = subName;
            mainHidden.value = "";
            return;
        }

        if (mainName === "") {
            alert("새 대분류명을 입력하세요.");
            e.preventDefault();
            return;
        }

        nameHidden.value = subName;
        mainHidden.value = mainName;
    });
});
