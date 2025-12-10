// /static/js/order-detail.js

function handleCancel(button) {
    const status = button.dataset.status;
    const id = button.dataset.id;

    // 이미 요청 중이면 무시
    if (button.dataset.loading === "true") {
        return;
    }

    // 1) 배송준비중 이후 = 취소 불가 (기존 로직 유지)
    if (status !== "PENDING" && status !== "PAID") {
        alert("현재 주문은 취소할 수 없는 상태입니다.\n담당자에게 문의 부탁드립니다.");
        return;
    }

    // 2) 공통 confirm
    const message =
        status === "PENDING"
            ? "아직 결제가 완료되지 않은 주문입니다.\n정말 주문을 취소하시겠습니까?"
            : "결제까지 완료된 주문입니다.\n정말 결제 취소를 진행하시겠습니까?";

    if (!confirm(message)) {
        return;
    }

    // 3) 버튼 상태 잠금
    button.dataset.loading = "true";
    const originalText = button.textContent;
    button.textContent = "처리 중...";
    button.classList.add("is-loading");

    // 4) 상태별 취소 로직 (기존 경로 그대로)
    const form = document.createElement("form");
    form.method = "post";

    if (status === "PENDING") {
        // 단순 주문 취소
        form.action = `/orders/${id}/cancel`;
    } else if (status === "PAID") {
        // 결제 취소 (PG에 취소 요청 포함)
        form.action = `/payments/toss/cancel/${id}`;
        // 🔥 네가 만든 실제 PG 취소 URL이 이거라서 그대로 사용
    }

    const hidden = document.createElement("input");
    hidden.type = "hidden";
    hidden.name = "_method";
    hidden.value = "put"; // 기존처럼 PUT 의도 전달

    form.appendChild(hidden);
    document.body.appendChild(form);
    form.submit();
}