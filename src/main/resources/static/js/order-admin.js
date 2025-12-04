function updateStatus(selectBox) {
    const orderId = selectBox.dataset.id;
    const newStatus = selectBox.value;

    fetch(`/admin/orders/${orderId}/status`, {
        method: "PUT",
        headers: { "Content-Type": "application/x-www-form-urlencoded" },
        body: `status=${newStatus}`
    })
        .then(res => {
            if (!res.ok) throw new Error();
            selectBox.style.backgroundColor = "#d4ffd4"; // 성공 표시
            setTimeout(() => selectBox.style.backgroundColor = "", 700);
        })
        .catch(() => {
            alert("상태 변경 실패");
            selectBox.style.backgroundColor = "#ffd4d4";
            setTimeout(() => selectBox.style.backgroundColor = "", 700);
        });
}