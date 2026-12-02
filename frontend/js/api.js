async function apiRequest(endpoint, options = {}) {
    const token = getToken();
    const headers = {
        "Content-Type": "application/json",
        ...(options.headers || {})
    };

    if (token) {
        headers["Authorization"] = `Bearer ${token}`;
    }

    const response = await fetch(`${API_BASE_URL}${endpoint}`, {
        ...options,
        headers
    });

    const text = await response.text();
    const data = text ? JSON.parse(text) : null;

    if (!response.ok) {
        const message = (data && (data.message || data.error)) || `Request failed (${response.status})`;
        throw new Error(message);
    }

    return data;
}

function showAlert(message, type = "error") {
    const box = document.getElementById("alertBox");
    if (!box) return;
    box.textContent = message;
    box.className = `alert alert-${type}`;
    box.classList.remove("hidden");
    setTimeout(() => box.classList.add("hidden"), 5000);
}
