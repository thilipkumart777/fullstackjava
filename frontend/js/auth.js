document.addEventListener("DOMContentLoaded", () => {
    const user = getUserInfo();
    if (user && getToken()) {
        redirectByRole(user.role);
    }

    document.getElementById("loginForm").addEventListener("submit", async (e) => {
        e.preventDefault();
        try {
            const payload = {
                email: document.getElementById("loginEmail").value,
                password: document.getElementById("loginPassword").value
            };
            const res = await apiRequest("/auth/login", {
                method: "POST",
                body: JSON.stringify(payload)
            });
            saveAuthSession(res);
            redirectByRole(res.role);
        } catch (err) {
            showAlert(err.message, "error");
        }
    });

    document.getElementById("registerForm").addEventListener("submit", async (e) => {
        e.preventDefault();
        try {
            const payload = {
                fullName: document.getElementById("regName").value,
                email: document.getElementById("regEmail").value,
                password: document.getElementById("regPassword").value,
                role: document.getElementById("regRole").value
            };
            const res = await apiRequest("/auth/register", {
                method: "POST",
                body: JSON.stringify(payload)
            });
            saveAuthSession(res);
            redirectByRole(res.role);
        } catch (err) {
            showAlert(err.message, "error");
        }
    });
});

function showTab(tab) {
    document.getElementById("loginForm").classList.toggle("hidden", tab !== "login");
    document.getElementById("registerForm").classList.toggle("hidden", tab !== "register");
    document.getElementById("loginTab").classList.toggle("active", tab === "login");
    document.getElementById("registerTab").classList.toggle("active", tab === "register");
}

function redirectByRole(role) {
    if (role === "REVIEWER") {
        window.location.href = "reviewer.html";
    } else {
        window.location.href = "contributor.html";
    }
}
