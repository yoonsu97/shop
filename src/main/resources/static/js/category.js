function loadSubCategories() {
    const mainSelect = document.getElementById("mainCategory");
    const subSelect = document.getElementById("subCategory");
    const parentId = mainSelect.value;

    const selectedCategory = document.getElementById("selectedCategory")?.value;

    subSelect.innerHTML = '<option value="">선택해주세요</option>';
    subSelect.disabled = true;

    if (!parentId) {
        subSelect.innerHTML = '<option value="">대분류를 선택하시오</option>';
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

                    // ⭐ 수정 시 기존 소분류 자동 선택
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
            console.error("카테고리 가져오는 중 에러@@@", error);
            alert("카테고리 정보 로드 실패");
        });
}