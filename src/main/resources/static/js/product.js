function addOptionField() {
    const tbody = document.querySelector("tbody");
    const index = tbody.querySelectorAll("tr").length; // 현재 옵션 index 계산

    const newRow = document.createElement("tr");
    newRow.innerHTML = `
            <td><button type="button" class="remove-btn">X</button></td>
            <td><input type="text" name="options[${index}].optionName" /></td>
            <td><input type="text" name="options[${index}].optQuantity" /> 개</td>            
        `;

    tbody.appendChild(newRow);
    attachRemoveEvent();
}

    // X 버튼 클릭 이벤트 연결
    function attachRemoveEvent() {
    document.querySelectorAll(".remove-btn").forEach(btn => {
        btn.onclick = function () {
            this.closest("tr").remove(); // 해당 TR 삭제
            reorderIndexes();  // index 재정렬
        };
    });
}

    // 삭제 후 인덱스 재정렬
    function reorderIndexes() {
    const rows = document.querySelectorAll("tbody tr");
    rows.forEach((row, idx) => {
    const inputs = row.querySelectorAll("input");
    inputs[0].setAttribute("name", `options[${idx}].optionName`);
    inputs[1].setAttribute("name", `options[${idx}].optQuantity`);
});
}

// 클릭시 삭제 버튼 이벤트 등록 - 상단 함수와 중복(?)기능
// document.getElementById("addRowBtn").addEventListener("click", function () {
//     addOptionRow();
// });
// function addOptionRow() {
//     const tbody = document.getElementById("optionTableBody");
//     const newRow = document.createElement("tr");
//
//     newRow.innerHTML = `
//         <td><button type="button" class="remove-btn">X</button></td>
//         <td><input type="text" name="options[][optionName]" /></td>
//         <td><input type="text" name="options[][optQuantity]" /></td>
//     `;
//
//     tbody.appendChild(newRow);
// }

