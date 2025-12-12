// document.addEventListener("DOMContentLoaded", () => {
//
//     const selectAll = document.getElementById("selectAll");
//     const itemCheckboxes = document.querySelectorAll(".item-check");
//     const summaryItems = document.querySelectorAll(".summary-item");
//     const summaryTotal = document.getElementById("summaryTotal");
//     const deleteBtn = document.querySelector(".delete-selected-btn");
//
//     /* -------------------------------
//        주문 요약 업데이트
//     -------------------------------- */
//     function updateSummary() {
//         const selectedIds = Array.from(itemCheckboxes)
//             .filter(cb => cb.checked)
//             .map(cb => cb.value);
//
//         let total = 0;
//
//         summaryItems.forEach(item => {
//             const id = item.dataset.id;
//             const price = Number(item.dataset.price);
//
//             if (selectedIds.includes(id)) {
//                 item.style.display = "flex";
//                 total += price;
//             } else {
//                 item.style.display = "none";
//             }
//         });
//
//         summaryTotal.textContent = selectedIds.length === 0
//             ? "₩ 0"
//             : "₩ " + total.toLocaleString();
//     }
//
//     /* -------------------------------
//        선택 삭제 버튼 상태
//     -------------------------------- */
//     function updateDeleteButtonState() {
//         const anyChecked = Array.from(itemCheckboxes).some(cb => cb.checked);
//         deleteBtn.disabled = !anyChecked;
//         deleteBtn.style.opacity = anyChecked ? "1" : "0.5";
//         deleteBtn.style.cursor = anyChecked ? "pointer" : "default";
//     }
//
//     /* -------------------------------
//        페이지 들어오면 전체 선택
//     -------------------------------- */
//     if (selectAll) {
//         selectAll.checked = true;
//         itemCheckboxes.forEach(cb => cb.checked = true);
//         updateSummary();
//         updateDeleteButtonState();
//     }
//
//     /* -------------------------------
//        전체 선택 이벤트
//     -------------------------------- */
//     selectAll?.addEventListener("change", () => {
//         itemCheckboxes.forEach(cb => cb.checked = selectAll.checked);
//         updateSummary();
//         updateDeleteButtonState();
//     });
//
//     /* -------------------------------
//        개별 체크 이벤트
//     -------------------------------- */
//     itemCheckboxes.forEach(cb => {
//         cb.addEventListener("change", () => {
//             const allChecked = Array.from(itemCheckboxes).every(c => c.checked);
//             selectAll.checked = allChecked;
//             updateSummary();
//             updateDeleteButtonState();
//         });
//     });
//
//     /* -------------------------------
//        수량 변경 API
//     -------------------------------- */
//     function updateQty(cartItemId, newQty) {
//         return fetch(`/cart/api/${cartItemId}/quantity`, {
//             method: "POST",
//             headers: { "Content-Type": "application/x-www-form-urlencoded" },
//             body: `quantity=${newQty}`
//         })
//             .then(res => res.json())
//             .then(data => {
//                 if (!data.success) {
//                     alert(data.message || "수량 변경 실패");
//                     return null;
//                 }
//                 return data;
//             });
//     }
//
//     /* -------------------------------
//        수량 + 버튼
//     -------------------------------- */
//     document.querySelectorAll(".qty-plus").forEach(btn => {
//         btn.addEventListener("click", () => {
//             const card = btn.closest(".cart-card");
//             const id = btn.dataset.id;
//             const stock = Number(card.dataset.stock);
//
//             const input = card.querySelector(".qty-input");
//             let qty = Number(input.value);
//
//             // if (qty >= stock) {
//             //     alert("재고보다 많습니다.");
//             //     return;
//             // }
//
//             qty++;
//
//             updateQty(id, qty).then(data => {
//                 if (!data) return;
//
//                 // input 반영
//                 input.value = qty;
//
//                 // 가격 반영
//                 card.querySelector(".cart-price").textContent =
//                     "₩ " + data.itemTotal.toLocaleString();
//
//                 // 🔥 주문 요약 반영 (필수)
//                 const summaryItem = document.querySelector(`#summary-${id}`);
//                 if (summaryItem) {
//                     summaryItem.dataset.price = data.itemTotal; // summary 데이터 업데이트
//                     summaryItem.querySelector("span:last-child").textContent =
//                         "₩ " + data.itemTotal.toLocaleString();
//                 }
//
//                 updateSummary(); // 총 합계 업데이트
//             });
//         });
//     });
//
//     /* -------------------------------
//        수량 - 버튼
//     -------------------------------- */
//     document.querySelectorAll(".qty-minus").forEach(btn => {
//         btn.addEventListener("click", () => {
//             const card = btn.closest(".cart-card");
//             const id = btn.dataset.id;
//
//             const input = card.querySelector(".qty-input");
//             let qty = Number(input.value);
//
//             if (qty > 1) qty--;
//
//             updateQty(id, qty).then(data => {
//                 if (!data) return;
//
//                 // input 반영
//                 input.value = qty;
//
//                 // 가격 반영
//                 card.querySelector(".cart-price").textContent =
//                     "₩ " + data.itemTotal.toLocaleString();
//
//                 // 🔥 주문 요약 반영 (필수)
//                 const summaryItem = document.querySelector(`#summary-${id}`);
//                 if (summaryItem) {
//                     summaryItem.dataset.price = data.itemTotal;
//                     summaryItem.querySelector("span:last-child").textContent =
//                         "₩ " + data.itemTotal.toLocaleString();
//                 }
//
//                 updateSummary();
//             });
//         });
//     });
//
//     /* -------------------------------
//        주문하기 시 itemIds 전달
//     -------------------------------- */
//     const orderForm = document.getElementById("orderSelectedForm");
//     const orderInput = document.getElementById("orderItemIds");
//
//     orderForm?.addEventListener("submit", () => {
//         const selectedIds = Array.from(itemCheckboxes)
//             .filter(cb => cb.checked)
//             .map(cb => cb.value);
//
//         orderInput.value = selectedIds.join(",");
//     });
//     /* -------------------------------
//        수량 직접 입력
// -------------------------------- */
//     document.querySelectorAll(".qty-input").forEach(input => {
//
//         input.addEventListener("input", () => {
//             input.value = input.value.replace(/[^0-9]/g, "");
//         });
//
//         input.addEventListener("change", () => {
//             const card = input.closest(".cart-card");
//             const id = input.dataset.id;
//             const stock = Number(card.dataset.stock);
//
//             let qty = Number(input.value);
//
//             if (!qty || qty < 1) qty = 1;
//
//             if (qty > stock) {
//                 qty = stock;
//                 alert("재고보다 많습니다.");
//             }
//
//             updateQty(id, qty).then(data => {
//                 if (!data) return;
//
//                 input.value = qty;
//                 card.querySelector(".cart-price").textContent =
//                     "₩ " + data.itemTotal.toLocaleString();
//
//                 const summaryItem = document.querySelector(`#summary-${id}`);
//                 if (summaryItem) {
//                     summaryItem.dataset.price = data.itemTotal;
//                     summaryItem.querySelector("span:last-child").textContent =
//                         "₩ " + data.itemTotal.toLocaleString();
//                 }
//
//                 updateSummary();
//             });
//         });
//     });
// });
//
document.addEventListener("DOMContentLoaded", () => {

    const selectAll = document.getElementById("selectAll");
    const itemCheckboxes = document.querySelectorAll(".item-check");
    const summaryItems = document.querySelectorAll(".summary-item");
    const summaryTotal = document.getElementById("summaryTotal");
    const deleteBtn = document.querySelector(".delete-selected-btn");

    /* -------------------------------
       주문 요약 업데이트
    -------------------------------- */
    function updateSummary() {
        const selectedIds = Array.from(itemCheckboxes)
            .filter(cb => cb.checked)
            .map(cb => cb.value);

        let total = 0;

        summaryItems.forEach(item => {
            const id = item.dataset.id;
            const price = Number(item.dataset.price);

            if (selectedIds.includes(id)) {
                item.style.display = "flex";
                total += price;
            } else {
                item.style.display = "none";
            }
        });

        summaryTotal.textContent = selectedIds.length === 0
            ? "₩ 0"
            : "₩ " + total.toLocaleString();
    }

    /* -------------------------------
       선택 삭제 버튼 상태
    -------------------------------- */
    function updateDeleteButtonState() {
        const anyChecked = Array.from(itemCheckboxes).some(cb => cb.checked);
        deleteBtn.disabled = !anyChecked;
        deleteBtn.style.opacity = anyChecked ? "1" : "0.5";
        deleteBtn.style.cursor = anyChecked ? "pointer" : "default";
    }

    /* -------------------------------
       페이지 들어오면 전체 선택
    -------------------------------- */
    if (selectAll) {
        selectAll.checked = true;
        itemCheckboxes.forEach(cb => cb.checked = true);
        updateSummary();
        updateDeleteButtonState();
    }

    /* -------------------------------
       전체 선택 이벤트
    -------------------------------- */
    selectAll?.addEventListener("change", () => {
        itemCheckboxes.forEach(cb => cb.checked = selectAll.checked);
        updateSummary();
        updateDeleteButtonState();
    });

    /* -------------------------------
       개별 체크 이벤트
    -------------------------------- */
    itemCheckboxes.forEach(cb => {
        cb.addEventListener("change", () => {
            const allChecked = Array.from(itemCheckboxes).every(c => c.checked);
            selectAll.checked = allChecked;
            updateSummary();
            updateDeleteButtonState();
        });
    });

    /* -------------------------------
       수량 변경 API
    -------------------------------- */
    function updateQty(cartItemId, newQty) {
        return fetch(`/cart/api/${cartItemId}/quantity`, {
            method: "POST",
            headers: { "Content-Type": "application/x-www-form-urlencoded" },
            body: `quantity=${newQty}`
        })
            .then(res => res.json())
            .then(data => {
                if (!data.success) {
                    alert(data.message || "수량 변경 실패");
                    return null;
                }
                return data;
            });
    }

    /* -------------------------------
       수량 + 버튼
    -------------------------------- */
    document.querySelectorAll(".qty-plus").forEach(btn => {
        btn.addEventListener("click", () => {
            const card = btn.closest(".cart-card");
            const id = btn.dataset.id;

            const input = card.querySelector(".qty-input");
            let qty = Number(input.value);

            qty++;

            updateQty(id, qty).then(data => {
                if (!data) return;

                input.value = qty;

                card.querySelector(".cart-price").textContent =
                    "₩ " + data.itemTotal.toLocaleString();

                const summaryItem = document.querySelector(`#summary-${id}`);
                if (summaryItem) {
                    summaryItem.dataset.price = data.itemTotal;
                    summaryItem.querySelector("span:last-child").textContent =
                        "₩ " + data.itemTotal.toLocaleString();
                }

                updateSummary();
            });
        });
    });

    /* -------------------------------
       수량 - 버튼
    -------------------------------- */
    document.querySelectorAll(".qty-minus").forEach(btn => {
        btn.addEventListener("click", () => {
            const card = btn.closest(".cart-card");
            const id = btn.dataset.id;

            const input = card.querySelector(".qty-input");
            let qty = Number(input.value);

            if (qty > 1) qty--;

            updateQty(id, qty).then(data => {
                if (!data) return;

                input.value = qty;

                card.querySelector(".cart-price").textContent =
                    "₩ " + data.itemTotal.toLocaleString();

                const summaryItem = document.querySelector(`#summary-${id}`);
                if (summaryItem) {
                    summaryItem.dataset.price = data.itemTotal;
                    summaryItem.querySelector("span:last-child").textContent =
                        "₩ " + data.itemTotal.toLocaleString();
                }

                updateSummary();
            });
        });
    });

    /* -------------------------------
       주문하기 시 itemIds 전달
    -------------------------------- */
    const orderForm = document.getElementById("orderSelectedForm");
    const orderInput = document.getElementById("orderItemIds");

    orderForm?.addEventListener("submit", () => {
        const selectedIds = Array.from(itemCheckboxes)
            .filter(cb => cb.checked)
            .map(cb => cb.value);

        orderInput.value = selectedIds.join(",");
    });

    /* -------------------------------
       수량 직접 입력
    -------------------------------- */
    document.querySelectorAll(".qty-input").forEach(input => {

        input.addEventListener("keydown", (e) => {
            if (e.key === "Enter") {
                e.preventDefault();  // 🔥 폼 submit 시도 자체를 막음
            }
        });

        input.addEventListener("input", () => {
            input.value = input.value.replace(/[^0-9]/g, "");
        });

        input.addEventListener("change", () => {
            const card = input.closest(".cart-card");
            const id = input.dataset.id;
            const stock = Number(card.dataset.stock);

            let qty = Number(input.value);

            if (!qty || qty < 1) qty = 1;

            if (qty > stock) {
                qty = stock;
                alert("재고보다 많습니다.");
            }

            updateQty(id, qty).then(data => {
                if (!data) return;

                input.value = qty;

                card.querySelector(".cart-price").textContent =
                    "₩ " + data.itemTotal.toLocaleString();

                const summaryItem = document.querySelector(`#summary-${id}`);
                if (summaryItem) {
                    summaryItem.dataset.price = data.itemTotal;
                    summaryItem.querySelector("span:last-child").textContent =
                        "₩ " + data.itemTotal.toLocaleString();
                }

                updateSummary();
            });
        });
    });

    /* -------------------------------
       🔥 뒤로가기 시 전체 선택 자동 적용
    -------------------------------- */
    window.addEventListener("pageshow", () => {
        if (selectAll) selectAll.checked = true;
        itemCheckboxes.forEach(cb => cb.checked = true);

        updateSummary();
        updateDeleteButtonState();
    });

});