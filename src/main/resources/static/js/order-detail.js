function handleCancel(button) {
    const status = button.dataset.status;
    const id = button.dataset.id;

    // 1) 배송준비중 이후 = 취소 불가
    if (status !== 'PENDING' && status !== 'PAID') {
        alert("현재 주문은 취소할 수 없는 상태입니다.\n담당자에게 문의 부탁드립니다.");
        return;
    }

    // 2) 공통 confirm
    if (!confirm("정말 주문을 취소하시겠습니까?")) {
        return;
    }

    // 3) 상태별 취소 로직
    const form = document.createElement("form");
    form.method = "post";

    if (status === 'PENDING') {
        // 단순 주문 취소
        form.action = `/orders/${id}/cancel`;
    }

    if (status === 'PAID') {
        // 결제 취소 (PG에 취소 요청 포함)
        form.action = `/payments/toss/cancel/${id}`;
        // 🔥 네가 실제 결제취소 API 만든 경로로 설정!
    }

    const hidden = document.createElement("input");
    hidden.type = "hidden";
    hidden.name = "_method";
    hidden.value = "put";

    form.appendChild(hidden);
    document.body.appendChild(form);
    form.submit();
}