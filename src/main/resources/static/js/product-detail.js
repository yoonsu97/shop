document.addEventListener("DOMContentLoaded", () => {

    /* --------------------------------------------
       요소 탐색
    -------------------------------------------- */
    const optionCards = document.querySelectorAll(".option-card");
    const inventoryInput = document.getElementById("inventoryIdInput");
    const stockBox = document.getElementById("stockBox");

    const qtyInput = document.getElementById("qtyInput");
    const quantityInput = document.getElementById("quantityInput");

    const btnMinus = document.querySelector(".qty-btn.minus");
    const btnPlus = document.querySelector(".qty-btn.plus");

    const buyNowBtn = document.getElementById("buyNowBtn");
    const cartForm = document.getElementById("cartForm");


    /* --------------------------------------------
       1) 옵션 카드 클릭
    -------------------------------------------- */
    optionCards.forEach(card => {
        card.addEventListener("click", () => {
            optionCards.forEach(c => c.classList.remove("active"));
            card.classList.add("active");

            const id = card.dataset.id;
            const stock = card.dataset.stock;

            inventoryInput.value = id;
            stockBox.textContent = `재고: ${stock}개`;
        });
    });


    /* --------------------------------------------
       2) 수량 조절
    -------------------------------------------- */
    btnMinus.addEventListener("click", () => {
        let qty = parseInt(qtyInput.value);
        if (qty > 1) qty -= 1;
        qtyInput.value = qty;
        quantityInput.value = qty;
    });

    btnPlus.addEventListener("click", () => {
        let qty = parseInt(qtyInput.value);
        qty += 1;
        qtyInput.value = qty;
        quantityInput.value = qty;
    });

    qtyInput.addEventListener("input", () => {
        qtyInput.value = qtyInput.value.replace(/[^0-9]/g, "");
        if (qtyInput.value === "" || qtyInput.value < 1) qtyInput.value = 1;
        quantityInput.value = qtyInput.value;
    });


    /* --------------------------------------------
       3) 장바구니
    -------------------------------------------- */
    cartForm.addEventListener("submit", (e) => {
        e.preventDefault();

        if (!inventoryInput.value) {
            alert("옵션을 선택해주세요.");
            return;
        }

        const formData = new FormData(cartForm);

        fetch("/cart/add", {
            method: "POST",
            body: formData
        })
            .then(() => alert("장바구니 담기 완료!"))
            .catch(() => alert("장바구니 실패"));
    });


    /* --------------------------------------------
       4) 바로 구매
    -------------------------------------------- */
    buyNowBtn.addEventListener("click", () => {

        if (!inventoryInput.value) {
            alert("옵션을 선택해주세요.");
            return;
        }

        const formData = new FormData();
        formData.append("inventoryId", inventoryInput.value);
        formData.append("quantity", quantityInput.value);

        fetch("/cart/add", {
            method: "POST",
            body: formData
        })
            .then(() => window.location.href = "/orders/new")
            .catch(() => alert("바로 구매 실패"));
    });


    /* --------------------------------------------
       5) 돋보기 효과
    -------------------------------------------- */
    const img = document.getElementById("mainImg");
    const zoomLens = document.getElementById("zoomLens");
    const container = document.getElementById("zoomContainer");

    container.addEventListener("mousemove", (e) => {
        zoomLens.style.display = "block";

        const rect = container.getBoundingClientRect();
        const x = e.clientX - rect.left;
        const y = e.clientY - rect.top;

        zoomLens.style.left = (x - 75) + "px";
        zoomLens.style.top = (y - 75) + "px";

        img.style.transformOrigin = `${x}px ${y}px`;
        img.style.transform = "scale(2.3)";
    });

    container.addEventListener("mouseleave", () => {
        zoomLens.style.display = "none";
        img.style.transform = "scale(1)";
    });

});