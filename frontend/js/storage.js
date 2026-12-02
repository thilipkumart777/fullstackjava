function saveAuthSession(authResponse) {
    localStorage.setItem("jwt_token", authResponse.token);
    localStorage.setItem("user_info", JSON.stringify({
        userId: authResponse.userId,
        fullName: authResponse.fullName,
        email: authResponse.email,
        role: authResponse.role
    }));
}

function getToken() {
    return localStorage.getItem("jwt_token");
}

function getUserInfo() {
    const raw = localStorage.getItem("user_info");
    return raw ? JSON.parse(raw) : null;
}

function logout() {
    localStorage.removeItem("jwt_token");
    localStorage.removeItem("user_info");
    window.location.href = "index.html";
}
