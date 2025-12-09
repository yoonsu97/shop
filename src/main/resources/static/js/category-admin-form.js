document.addEventListener("DOMContentLoaded", () => {

    const parentSelect = document.getElementById("parentId");
    const mainInput = document.getElementById("mainCategoryName");
    const subInput = document.getElementById("subCategoryName");
    const nameHidden = document.getElementById("nameHidden");
    const mainHidden = document.getElementById("mainCategoryNameHidden");

    // 🚨 핵심 수정: 명확한 form ID 사용
    const form = document.getElementById("categoryForm");

    function updateState() {
        const parentId = parentSelect.value.trim();

        if (parentId === "") {
            mainInput.disabled = false;
            mainInput.placeholder = "새 대분류명을 입력하세요";
            mainInput.style.backgroundColor = "";
        } else {
            mainInput.disabled = true;
            mainInput.value = "";
            mainInput.placeholder = "대분류 선택 시 자동 적용";
            mainInput.style.backgroundColor = "#eaeaea";
        }
    }

    parentSelect.addEventListener("change", updateState);
    updateState();

    form.addEventListener("submit", (e) => {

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

        mainHidden.value = mainName;
        nameHidden.value = subName;
    });

});
