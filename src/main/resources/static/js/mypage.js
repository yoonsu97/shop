/** =========================
 * 닉네임 수정 UI 전환 (전역)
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

/** =========================
 * 배송지 전역 함수 (삭제만 th:onclick으로 호출)
 ========================= */
function deleteAddress(id) {
    if (!confirm("삭제하시겠습니까?")) return;

    fetch(`/mypage/api/addresses/${id}`, {
        method: "DELETE",
        credentials: "same-origin"
    }).then(res => {
        if (res.ok) location.reload();
        else alert("배송지 삭제 실패");
    });
}

/** =========================
 * 다음 주소 검색 공통 함수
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

/** =========================
 * DOM 로드 후 한 번만 실행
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
       배송지 추가 토글 (✅ 여기 빠지면 “무늬만 버튼” 됨)
    ========================= */
    const toggleBtn = document.querySelector(".add-toggle-btn");
    const addCard = document.getElementById("addressAddCard");

    if (toggleBtn && addCard) {
        toggleBtn.addEventListener("click", () => {
            addCard.classList.toggle("hidden");
            toggleBtn.textContent = addCard.classList.contains("hidden") ? "배송지 추가" : "추가 취소";
        });
    }

    /* =========================
       배송지 추가 - 주소찾기
    ========================= */
    const addPostcodeBtn = document.querySelector(".btn-postcode-add");
    if (addPostcodeBtn) {
        addPostcodeBtn.addEventListener("click", () => {
            openDaumPostcode(({ zonecode, address }) => {
                const post = document.getElementById("add_postcode");
                const addr1 = document.getElementById("add_address1");
                const addr2 = document.getElementById("add_address2");

                if (post) post.value = zonecode;
                if (addr1) addr1.value = address;
                if (addr2) addr2.focus();
            });
        });
    }

    /* =========================
       배송지 추가 (fetch)
       - API는 네가 쓰던 그대로: POST /mypage/api/addresses
    ========================= */
    const addBtn = document.querySelector(".add-btn");
    if (addBtn) {
        addBtn.addEventListener("click", async () => {
            const recipient = document.getElementById("add_recipient")?.value?.trim();
            const zipcode = document.getElementById("add_postcode")?.value?.trim();
            const address1 = document.getElementById("add_address1")?.value?.trim();
            const address2 = document.getElementById("add_address2")?.value?.trim();
            const setAsDefault = document.getElementById("add_default")?.checked || false;

            if (!recipient || !zipcode || !address1) {
                alert("필수 항목(수령인/우편번호/주소)을 입력해주세요.");
                return;
            }

            const res = await fetch("/mypage/api/addresses", {
                method: "POST",
                headers: { "Content-Type": "application/json" },
                credentials: "same-origin",
                body: JSON.stringify({ recipient, zipcode, address1, address2, setAsDefault })
            });

            if (res.ok) {
                alert("배송지가 추가되었습니다.");
                location.reload();
                return;
            }

            let msg = "배송지 추가 중 오류가 발생했습니다.";
            try {
                const err = await res.json();
                msg = err.message || msg;
            } catch (e) {}
            alert(msg);
        });
    }

    /* =========================
       배송지 “수정” 토글
       - 배송지 영역 내에서: 다른 카드 수정폼은 닫고, 클릭한 카드만 열기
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

        /* 수정폼 - 주소찾기 */
        const editPostcodeBtn = card.querySelector(".btn-postcode-edit");
        if (editPostcodeBtn) {
            editPostcodeBtn.addEventListener("click", () => {
                openDaumPostcode(({ zonecode, address }) => {
                    const zipcodeInput = editBox.querySelector("input[name='zipcode']");
                    const addr1Input = editBox.querySelector("input[name='address1']");
                    const addr2Input = editBox.querySelector("input[name='address2']");

                    if (zipcodeInput) zipcodeInput.value = zonecode;
                    if (addr1Input) addr1Input.value = address;
                    if (addr2Input) addr2Input.focus();
                });
            });
        }

        /* 수정 저장 (API가 있다면 연결)
           - 기본은 PUT /mypage/api/addresses/{id} 로 가정
           - 너네 백엔드가 다른 엔드포인트면 여기만 바꾸면 됨
        */
        const saveBtn = card.querySelector(".btn-save-address");
        if (saveBtn) {
            saveBtn.addEventListener("click", async () => {
                const id = card.getAttribute("data-id");
                if (!id) return;

                const zipcode = editBox.querySelector("input[name='zipcode']")?.value?.trim();
                const address1 = editBox.querySelector("input[name='address1']")?.value?.trim();
                const address2 = editBox.querySelector("input[name='address2']")?.value?.trim();
                const recipient = editBox.querySelector("input[name='recipient']")?.value?.trim();
                const setAsDefault = editBox.querySelector(".edit-default")?.checked || false;

                if (!recipient || !zipcode || !address1) {
                    alert("필수 항목(수령인/우편번호/주소)을 입력해주세요.");
                    return;
                }

                const res = await fetch(`/mypage/api/addresses/${id}`, {
                    method: "PUT",
                    headers: { "Content-Type": "application/json" },
                    credentials: "same-origin",
                    body: JSON.stringify({ recipient, zipcode, address1, address2, setAsDefault })
                });

                if (res.ok) {
                    alert("수정되었습니다.");
                    location.reload();
                    return;
                }

                let msg = "배송지 수정 중 오류가 발생했습니다.";
                try {
                    const err = await res.json();
                    msg = err.message || msg;
                } catch (e) {}
                alert(msg);
            });
        }
    });
});
