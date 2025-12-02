document.addEventListener("DOMContentLoaded", () => {

    /* ------------------ 가격 계산 ------------------ */
    const priceBox = document.getElementById("priceBox");
    const basePrice = priceBox ? parseInt(priceBox.dataset.baseprice || "0", 10) : 0;
    const optionSelect = document.getElementById("optionSelect");
    const qtyInput = document.getElementById("qtyInput");
    const stockBox = document.getElementById("stockBox");

    function formatPrice(num) {
        return num.toLocaleString("ko-KR") + "원";
    }

    function updatePrice() {
        if (!priceBox) return;

        const qty = parseInt(qtyInput.value || "1", 10);
        const selected = optionSelect.options[optionSelect.selectedIndex];
        const addPrice = selected ? parseInt(selected.dataset.add || "0", 10) : 0;

        priceBox.textContent = formatPrice((basePrice + addPrice) * qty);

        if (selected && stockBox) {
            const stock = selected.dataset.stock;
            stockBox.textContent = stock ? `재고: ${stock}개` : "";
        }
    }

    /* 옵션 변경 */
    if (optionSelect) {
        optionSelect.addEventListener("change", updatePrice);
    }

    /* 수량 숫자만 입력 */
    qtyInput.addEventListener("input", () => {
        qtyInput.value = qtyInput.value.replace(/[^0-9]/g, "");

        if (qtyInput.value === "" || parseInt(qtyInput.value, 10) < 1) {
            qtyInput.value = 1;
        }
        updatePrice();
    });

    updatePrice();


    /* ------------------ 아코디언 ------------------ */
    window.toggleDetail = function () {
        const content = document.getElementById("detailContent");
        const icon = document.getElementById("toggleIcon");

        if (!content || !icon) return;

        const isClosed = content.classList.contains("closed");

        if (isClosed) {
            content.classList.remove("closed");
            icon.textContent = "⌃";  // 열림
        } else {
            content.classList.add("closed");
            icon.textContent = "⌄";  // 닫힘
        }
    };
});
