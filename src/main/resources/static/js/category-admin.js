// /static/js/category-admin.js

/* ================== 선택된 ID 가져오기 ================== */
function getSelectedCategoryIds() {
    const checked = document.querySelectorAll('input[name="categoryIds"]:checked');
    return Array.from(checked).map(chk => Number(chk.value));
}

/* ================== 공통 API 호출 ================== */
async function callBulkApi(url, successCallback) {
    const ids = getSelectedCategoryIds();

    if (ids.length === 0) {
        alert("선택된 카테고리가 없습니다.");
        return;
    }

    if (!confirm("정말 처리하시겠습니까?")) return;

    try {
        const res = await fetch(url, {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify(ids)
        });

        const message = await res.text();

        if (!res.ok) {
            alert(message || "처리 중 오류가 발생했습니다.");
            return;
        }

        if (typeof successCallback === "function") {
            successCallback(ids);
        }

        alert(message || "처리가 완료되었습니다.");
        location.reload();

    } catch (err) {
        console.error("bulk api 호출 오류:", err);
        alert("서버와 통신 중 오류가 발생했습니다.");
    }
}

/* ================== 일괄 삭제 ================== */
function bulkDelete() {
    callBulkApi("/admin/categories/bulk-delete", ids => {
        ids.forEach(id => {
            const checkbox = document.querySelector(`input[name="categoryIds"][value="${id}"]`);
            if (checkbox) {
                const row = checkbox.closest("tr");
                if (row) row.remove();
            }
        });
    });
}

/* ================== 일괄 미사용 ================== */
function bulkDisable() {
    callBulkApi("/admin/categories/bulk-disable", ids => {
        ids.forEach(id => {
            const checkbox = document.querySelector(`input[name="categoryIds"][value="${id}"]`);
            if (checkbox) {
                const row = checkbox.closest("tr");
                if (row) {
                    const statusCell = row.children[6];
                    if (statusCell) statusCell.textContent = "미사용";
                }
            }
        });
    });
}

/* ================== 일괄 사용 ================== */
function bulkEnable() {
    callBulkApi("/admin/categories/bulk-enable", ids => {
        ids.forEach(id => {
            const checkbox = document.querySelector(`input[name="categoryIds"][value="${id}"]`);
            if (checkbox) {
                const row = checkbox.closest("tr");
                if (row) {
                    const statusCell = row.children[6];
                    if (statusCell) statusCell.textContent = "사용";
                }
            }
        });
    });
}

/* ================== 개별 삭제 ================== */
document.addEventListener("DOMContentLoaded", function () {

    document.querySelectorAll(".single-delete-btn").forEach(btn => {

        btn.addEventListener("click", function () {
            const categoryId = this.dataset.id;

            if (!confirm("정말 삭제하시겠습니까?")) return;

            fetch(`/admin/categories/${categoryId}`, {
                method: "POST",
                headers: { "Content-Type": "application/x-www-form-urlencoded" },
                body: "_method=delete"
            })
                .then(async res => {
                    const message = await res.text();
                    return { ok: res.ok, message };
                })
                .then(result => {
                    if (result.ok) {
                        alert(result.message || "삭제 완료");
                        location.reload();

                        const row = btn.closest("tr");
                        if (row) row.remove();
                    } else {
                        alert(result.message || "삭제 중 오류가 발생했습니다.");
                    }
                })
                .catch(() => alert("서버 통신 중 오류가 발생했습니다."));
        });

    });

});

/* ================== 전체 선택 체크박스 ================== */
document.addEventListener("DOMContentLoaded", function () {
    const selectAll = document.getElementById("selectAll");

    if (selectAll) {
        selectAll.addEventListener("change", function () {
            const state = this.checked;
            document.querySelectorAll('input[name="categoryIds"]').forEach(chk => chk.checked = state);
        });
    }

    // 개별 체크박스 클릭 시 selectAll 상태 갱신
    document.querySelectorAll('input[name="categoryIds"]').forEach(chk => {
        chk.addEventListener("change", function () {
            const all = document.querySelectorAll('input[name="categoryIds"]').length;
            const checked = document.querySelectorAll('input[name="categoryIds"]:checked').length;
            selectAll.checked = all === checked;
        });
    });
});
