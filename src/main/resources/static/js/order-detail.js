function handleCancel(button) {
    const status = button.dataset.status;
    const id = button.dataset.id;

    console.log("DEBUG status =", status);
    console.log("type =", typeof status);

    if (status !== 'PENDING') {
        alert("현재 주문은 취소할 수 없는 상태입니다.\n담당자에게 문의 부탁드립니다.");
        return;
    }

    if (confirm("정말 주문을 취소하시겠습니까?")) {
        const form = document.createElement("form");
        form.method = "post";
        form.action = `/orders/${id}/cancel`;

        const hidden = document.createElement("input");
        hidden.type = "hidden";
        hidden.name = "_method";
        hidden.value = "put";

        form.appendChild(hidden);
        document.body.appendChild(form);
        form.submit();
    }
}