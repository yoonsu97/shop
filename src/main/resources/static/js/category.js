function loadSubCategories(){
    const mainSelect = document.getElementById("mainCategory");
    const subSelect = document.getElementById("subCategory");
    const parentId = mainSelect.value;

    subSelect.innerHTML = '<option value="">선택해주세요</option>'
    subSelect.disable = true;

    if(!parentId){
        subSelect.innerHTML = '<option value="">대분류를 선택하시오</option>';
        return;
    }

    fetch(`/api/categories/${parentId}/children`)
        .then(response => {
            if(!response.ok){
                throw new Error("네트워크 응답이 없음");
            }
            return response.json();
        })
        .then(data => {
            if(data.length > 0){
                subSelect.disable = false;
                data.forEach(item => {
                    const option = document.createElement("option");
                    option.value = item.id;
                    option.text = item.name;
                    subSelect.appendChild(option);
                });
            }else {
                subSelect.innerHTML = '<option value=""> 하위 카테고리 없음</option>';
            }
        })
        .catch(error => {
            console.error("카테고리 가져오는 중 에러@@@", error);
            alert("카테고리 정보 로드 실패");
        });
}