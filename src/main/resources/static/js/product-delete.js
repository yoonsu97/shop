
    // 전체 체크/해제
    function toggleAll(source) {
    const checkboxes = document.querySelectorAll(".row-check");
    checkboxes.forEach(cb => cb.checked = source.checked);
}

    // 선택 삭제
    function deleteSelected() {
    const selected = document.querySelectorAll(".row-check:checked");

    if (selected.length === 0) {
    alert("삭제할 상품을 선택하세요!");
    return;
}

    if (!confirm(selected.length + "개의 상품을 삭제하시겠습니까?")) {
    return;
}

    document.getElementById("deleteForm").submit();
}
