function loadSubCategories() {
    const mainSelect = document.getElementById("mainCategory");
    const subSelect = document.getElementById("subCategory");

    if (!mainSelect || !subSelect) return;

    const parentId = mainSelect.value;

    // 수정모드: 소분류 선택값 숨겨진 input 에서 읽기
    const selectedCategory = document.getElementById("selectedCategory")?.value;

    // 초기화
    subSelect.innerHTML = '<option value="">선택해주세요</option>';
    subSelect.disabled = true;

    // 대분류 안 선택했으면 중단
    if (!parentId) {
        subSelect.innerHTML = '<option value="">대분류를 먼저 선택하세요</option>';
        return;
    }

    fetch(`/api/categories/${parentId}/children`)
        .then(response => response.json())
        .then(data => {
            if (data.length > 0) {
                subSelect.disabled = false;

                data.forEach(item => {
                    const option = document.createElement("option");
                    option.value = item.id;
                    option.text = item.name;

                    // 🔥 수정모드 자동 선택 적용
                    if (selectedCategory && selectedCategory == item.id) {
                        option.selected = true;
                    }

                    subSelect.appendChild(option);
                });
            } else {
                subSelect.innerHTML = '<option value="">하위 카테고리 없음</option>';
            }
        })
        .catch(error => {
            console.error("카테고리 로드 오류:", error);
            alert("카테고리 정보를 불러올 수 없습니다.");
        });
}

// 🔥 페이지 로드 시 자동 실행 (수정 모드용)
window.addEventListener("DOMContentLoaded", function () {
    loadSubCategories();
});