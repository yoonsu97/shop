/* =========================
 * 닉네임 수정 UI
 ========================= */
function startEditNickname() {
    document.getElementById("nickText").style.display = "none";
    document.getElementById("nickEditBtn").style.display = "none";
    document.getElementById("nickForm").style.display = "flex";
}

function cancelEditNickname() {
    document.getElementById("nickText").style.display = "inline";
    document.getElementById("nickEditBtn").style.display = "inline-block";
    document.getElementById("nickForm").style.display = "none";
}

/* =========================
 * 배송지 삭제
 ========================= */
function deleteAddress(id) {
    if (!confirm("삭제하시겠습니까?")) return;

    fetch(`/mypage/api/addresses/${id}`, {
        method: "DELETE",
        credentials: "same-origin"
    }).then(res => {
        if (res.ok) {
            location.reload();
        } else {
            alert("배송지 삭제 실패");
        }
    });
}

/* =========================
 * 다음 주소 검색 공통
 ========================= */
function openDaumPostcode(onComplete) {
    if (typeof daum === "undefined" || !daum.Postcode) {
        alert("주소 검색 스크립트가 로드되지 않았습니다.");
        return;
    }

    new daum.Postcode({
        oncomplete: function (data) {
            const addr = (data.userSelectedType === "R")
                ? data.roadAddress
                : data.jibunAddress;

            onComplete({
                zonecode: data.zonecode,
                address: addr
            });
        }
    }).open();
}

/* =========================
 * DOM Ready
 ========================= */
document.addEventListener("DOMContentLoaded", () => {

    /* ===== 아코디언 ===== */
    document.querySelectorAll(".accordion-btn").forEach(btn => {
        btn.addEventListener("click", () => {
            const box = document.getElementById(btn.dataset.target);
            btn.classList.toggle("active");
            if (box) box.classList.toggle("show");
        });
    });

    /* ===== Flash 메시지 ===== */
    const success = document.getElementById("successMsg")?.value;
    const error = document.getElementById("errorMsg")?.value;
    if (success) alert(success);
    if (error) alert(error);

    /* =========================
     * 배송지 추가 토글
     ========================= */
    const toggleBtn = document.querySelector(".add-toggle-btn");
    const addCard = document.getElementById("addressAddCard");

    if (toggleBtn && addCard) {
        toggleBtn.addEventListener("click", () => {
            addCard.classList.toggle("hidden");
            toggleBtn.textContent =
                addCard.classList.contains("hidden") ? "배송지 추가" : "추가 취소";
        });
    }

    /* =========================
     * 배송지 추가 - 주소 찾기
     ========================= */
    const addPostcodeBtn = document.querySelector(".btn-postcode-add");
    if (addPostcodeBtn) {
        addPostcodeBtn.addEventListener("click", () => {
            openDaumPostcode(({ zonecode, address }) => {
                document.getElementById("add_postcode").value = zonecode;
                document.getElementById("add_address1").value = address;
                document.getElementById("add_address2").focus();
            });
        });
    }

    /* =========================
     * 배송지 추가
     ========================= */
    const addBtn = document.querySelector(".add-btn");
    if (addBtn) {
        addBtn.addEventListener("click", async () => {

            const recipient = document.getElementById("add_recipient")?.value.trim();
            const zipcode = document.getElementById("add_postcode")?.value.trim();
            const address1 = document.getElementById("add_address1")?.value.trim();
            const address2 = document.getElementById("add_address2")?.value.trim();
            const phone = document.getElementById("add_phone")?.value.trim();
            const setAsDefault = document.getElementById("add_default")?.checked || false;

            if (!recipient || !zipcode || !address1) {
                alert("필수 항목(수령인 / 우편번호 / 주소)을 입력해주세요.");
                return;
            }

            const res = await fetch("/mypage/api/addresses", {
                method: "POST",
                headers: { "Content-Type": "application/json" },
                credentials: "same-origin",
                body: JSON.stringify({
                    recipient,
                    zipcode,
                    address1,
                    address2,
                    phone,
                    setAsDefault
                })
            });

            if (res.ok) {
                alert("배송지가 추가되었습니다.");
                location.reload();
                return;
            }

            alert("배송지 추가 중 오류가 발생했습니다.");
        });
    }

    /* =========================
     * 배송지 수정 토글
     ========================= */
    const addressCards = document.querySelectorAll(".address-card");

    function closeAllEditBoxes() {
        addressCards.forEach(card => {
            card.querySelector(".address-edit-box")?.classList.add("hidden");
        });
    }

    addressCards.forEach(card => {
        const editBtn = card.querySelector(".btn-edit-address");
        const editBox = card.querySelector(".address-edit-box");

        if (!editBtn || !editBox) return;

        editBtn.addEventListener("click", () => {
            const isOpen = !editBox.classList.contains("hidden");
            closeAllEditBoxes();
            if (!isOpen) editBox.classList.remove("hidden");
        });

        /* 수정 - 주소 찾기 */
        const editPostcodeBtn = editBox.querySelector(".btn-postcode-edit");
        if (editPostcodeBtn) {
            editPostcodeBtn.addEventListener("click", () => {
                openDaumPostcode(({ zonecode, address }) => {
                    editBox.querySelector(".edit-zipcode").value = zonecode;
                    editBox.querySelector(".edit-address1").value = address;
                    editBox.querySelector(".edit-address2").focus();
                });
            });
        }

        /* 수정 저장 */
        const saveBtn = editBox.querySelector(".btn-save-address");
        if (saveBtn) {
            saveBtn.addEventListener("click", async () => {

                const id = card.dataset.id;
                if (!id) return;

                const recipient = editBox.querySelector(".edit-recipient")?.value.trim();
                const zipcode = editBox.querySelector(".edit-zipcode")?.value.trim();
                const address1 = editBox.querySelector(".edit-address1")?.value.trim();
                const address2 = editBox.querySelector(".edit-address2")?.value.trim();
                const phone = editBox.querySelector(".edit-phone")?.value.trim();
                const setAsDefault = editBox.querySelector(".edit-default")?.checked || false;

                if (!recipient || !zipcode || !address1) {
                    alert("필수 항목(수령인 / 우편번호 / 주소)을 입력해주세요.");
                    return;
                }

                const res = await fetch(`/mypage/api/addresses/${id}`, {
                    method: "PUT",
                    headers: { "Content-Type": "application/json" },
                    credentials: "same-origin",
                    body: JSON.stringify({
                        recipient,
                        zipcode,
                        address1,
                        address2,
                        phone,
                        setAsDefault
                    })
                });

                if (res.ok) {
                    alert("배송지가 수정되었습니다.");
                    location.reload();
                    return;
                }

                alert("배송지 수정 중 오류가 발생했습니다.");
            });
        }
    });
});
