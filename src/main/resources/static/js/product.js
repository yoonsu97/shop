// /* ========================= 리뷰 모달 ========================= */
//
// function openReviewModal() {
//     document.getElementById('reviewModal').style.display = 'flex';
// }
//
// function closeReviewModal() {
//     document.getElementById('reviewModal').style.display = 'none';
// }
//
//
// /* ========================= 옵션 + 가격 JS ========================= */
//
// document.addEventListener("DOMContentLoaded", function () {
//
//     const mainImage = document.getElementById("mainImage");
//     const thumbs = document.querySelectorAll(".thumb-item");
//
//     /* ---- 썸네일 이미지 변경 ---- */
//     thumbs.forEach(btn => {
//         btn.addEventListener("click", () => {
//             const img = btn.querySelector("img");
//             if (img) mainImage.src = img.src;
//
//             thumbs.forEach(t => t.classList.remove("active"));
//             btn.classList.add("active");
//         });
//     });
//
//     /* ---- 옵션 선택 ---- */
//
//     const unitPriceEl = document.querySelector(".price-value");
//     const unitPrice = parseInt(unitPriceEl.dataset.unitPrice || '0', 10);
//
//     const optionSelect = document.getElementById("optionSelect");
//     const baseQty = document.getElementById("baseQuantity");
//     const addBtn = document.getElementById("btnAddOption");
//     const optionArea = document.getElementById("selectedOptionArea");
//     const totalEl = document.getElementById("totalPrice");
//
//     /* ---- 옵션 추가 ---- */
//     addBtn.addEventListener("click", () => {
//         const selectedOpt = optionSelect.options[optionSelect.selectedIndex];
//         const optId = selectedOpt.value;
//
//         if (!optId) {
//             alert("옵션을 선택하세요.");
//             return;
//         }
//
//         let qty = parseInt(baseQty.value || '1', 10);
//         if (qty < 1) qty = 1;
//
//         // 이미 추가된 옵션인지 확인
//         let exist = optionArea.querySelector(`[data-opt-id="${optId}"]`);
//
//         if (exist) {
//             const rowQty = exist.querySelector(".row-qty");
//             rowQty.value = parseInt(rowQty.value) + qty;
//             recalcTotal();
//             return;
//         }
//
//         /* ---- 새 행 생성 ---- */
//         const row = document.createElement("div");
//         row.className = "selected-row";
//         row.dataset.optId = optId;
//         row.dataset.unitPrice = unitPrice;
//
//         row.innerHTML = `
//             <span class="selected-name">${selectedOpt.text}</span>
//             <div class="row-controls">
//                 <input type="number" class="row-qty" min="1" value="${qty}">
//                 <span class="row-price">0원</span>
//                 <button type="button" class="row-delete">삭제</button>
//             </div>
//         `;
//
//         optionArea.appendChild(row);
//
//         row.querySelector(".row-qty").addEventListener("change", recalcTotal);
//         row.querySelector(".row-delete").addEventListener("click", () => {
//             row.remove();
//             recalcTotal();
//         });
//
//         recalcTotal();
//     });
//
//     /* ---- 총 가격 계산 ---- */
//     function recalcTotal() {
//         let sum = 0;
//
//         const rows = optionArea.querySelectorAll(".selected-row");
//
//         rows.forEach(row => {
//             const unit = parseInt(row.dataset.unitPrice);
//             const qty = parseInt(row.querySelector(".row-qty").value);
//             const rowPrice = unit * qty;
//
//             row.querySelector(".row-price").textContent = format(rowPrice) + "원";
//             sum += rowPrice;
//         });
//
//         totalEl.textContent = format(sum) + "원";
//     }
//
//     function format(num) {
//         return num.toString().replace(/\B(?=(\d{3})+(?!\d))/g, ",");
//     }
// });
