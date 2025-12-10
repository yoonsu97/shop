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

            const stock = parseInt(card.dataset.stock);

            // ⛔ 재고 0이면 선택 불가
            if (stock <= 0) {
                alert("⛔재고가 없습니다⛔ \n 원하시는 상품이 필요하시면 상담사에게 문의부탁드립니다");
                return;
            }

            optionCards.forEach(c => c.classList.remove("active"));
            card.classList.add("active");

            inventoryInput.value = card.dataset.id;
            stockBox.textContent = `재고: ${stock}개`;

            qtyInput.value = 1;
            quantityInput.value = 1;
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

        const activeCard = document.querySelector(".option-card.active");
        if (!activeCard) {
            alert("옵션을 먼저 선택해주세요.");
            return;
        }

        const stock = parseInt(activeCard.dataset.stock || 0);
        let qty = parseInt(qtyInput.value);
        if (qty >= stock) {
            alert("재고보다 더 많이 담을 수 없습니다.");
            return;
        }
        qty += 1;
        qtyInput.value = qty;
        quantityInput.value = qty;
    });

    qtyInput.addEventListener("input", () => {

        // 👇 옵션 선택 여부 먼저 검사
        const activeCard = document.querySelector(".option-card.active");
        if (!activeCard) {
            alert("옵션을 먼저 선택해주세요.");
            qtyInput.value = 1;       // 기본값으로 돌려놓기
            quantityInput.value = 1;
            return;
        }

        // 숫자만 입력 가능하도록 재처리
        qtyInput.value = qtyInput.value.replace(/[^0-9]/g, "");

        let qty = parseInt(qtyInput.value);
        const stock = parseInt(activeCard.dataset.stock || 0);
        // 재고 초과 입력 방지
        if (qty > stock) {
            qty = stock;
            alert("재고 수량을 초과했습니다.");
        }
        if (qty < 1 || isNaN(qty)) qty = 1;

        qtyInput.value = qty;
        quantityInput.value = qty;
    });


    /* --------------------------------------------
       3) 장바구니
    -------------------------------------------- */
    cartForm.addEventListener("submit", (e) => {
        e.preventDefault();

        const isLoggedIn = document.getElementById("isLoggedIn").value === "true";

        // 🔥 로그인 여부 검사
        if (!isLoggedIn) {
            alert("로그인이 필요합니다.");
            window.location.href = "/login";   // 로그인 페이지로 이동
            return;
        }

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

        // 1) 옵션 선택 여부 체크
        const activeCard = document.querySelector(".option-card.active");
        if (!activeCard) {
            alert("옵션을 먼저 선택해주세요.");
            return;
        }

        // 2) 재고 체크
        const stock = parseInt(activeCard.dataset.stock);
        if (stock <= 0) {
            alert("재고가 없어 구매할 수 없습니다.");
            return;
        }

        // 3) 값 가져오기
        const id = inventoryInput.value;
        const qty = quantityInput.value;

        // 4) 바로 주문 이동
        window.location.href = `/orders/new?itemIds=${id}&qty=${qty}&direct=true`;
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