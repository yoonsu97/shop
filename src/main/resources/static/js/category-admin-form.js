document.addEventListener("DOMContentLoaded", () => {

    const parentSelect = document.getElementById("parentId");
    const subInput = document.getElementById("subCategoryName");     // 등록용 input
    const subSelect = document.getElementById("subCategorySelect");  // 수정용 select
    const nameHidden = document.getElementById("nameHidden");
    const mainInput = document.getElementById("mainCategoryName");
    const mainHidden = document.getElementById("mainCategoryNameHidden");
    const form = document.getElementById("categoryForm");

    const isEdit = subSelect !== null;

    function updateState() {
        if (isEdit) return;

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

    // 폼 제출 처리
    form.addEventListener("submit", (e) => {

        // -----------------------
        // 수정(update) 모드
        // -----------------------
        if (isEdit) {
            const selectedName = subSelect.value; // ⭐ 이름이 value 로 들어있음
            nameHidden.value = selectedName;
            return;
        }

        // -----------------------
        // 등록(create) 모드
        //-----------------------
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
