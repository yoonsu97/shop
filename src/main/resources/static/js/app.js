// // ===============================
// // 로그인
// // ===============================
// async function login() {
//     const email = document.getElementById("email").value;
//     const password = document.getElementById("password").value;
//
//     const response = await fetch("/api/members/login", {
//         method: "POST",
//         headers: { "Content-Type": "application/json" },
//         body: JSON.stringify({ email, password })
//     });
//
//     if (response.ok) {
//         const data = await response.json();
//         localStorage.setItem("accessToken", data.accessToken);
//
//         window.location.href = "/";
//     } else {
//         alert("로그인 실패");
//     }
// }
//
// // ===============================
// // 로그아웃
// // ===============================
// function logoutUser() {
//     localStorage.removeItem("accessToken");
//     window.location.href = "/";
// }
//
// // ===============================
// // fetch 자동 JWT 헤더 추가
// // ===============================
// const originalFetch = window.fetch;
// window.fetch = function (url, options = {}) {
//     const token = localStorage.getItem("accessToken");
//     if (token) {
//         options.headers = {
//             ...(options.headers || {}),
//             "Authorization": `Bearer ${token}`,
//         };
//     }
//     return originalFetch(url, options);
// };
//
// // ===============================
// // 페이지 로드 시 토큰 유효성 검사
// // ===============================
// document.addEventListener("DOMContentLoaded", () => {
//     const token = localStorage.getItem("accessToken");
//     if (!token) return;
//
//     fetch("/api/members/me")
//         .then(res => {
//             if (!res.ok) {
//                 localStorage.removeItem("accessToken");
//             }
//         })
//         .catch(() => {
//             localStorage.removeItem("accessToken");
//         });
// });
