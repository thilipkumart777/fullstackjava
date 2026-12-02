document.addEventListener("DOMContentLoaded", () => {
    const user = getUserInfo();
    if (!user || !getToken() || user.role !== "CONTRIBUTOR") {
        logout();
        return;
    }

    document.getElementById("userBadge").textContent = `${user.fullName} (${user.role})`;
    loadMySubmissions();

    document.getElementById("createSubmissionForm").addEventListener("submit", async (e) => {
        e.preventDefault();
        try {
            const payload = {
                title: document.getElementById("subTitle").value,
                description: document.getElementById("subDescription").value,
                submissionUrl: document.getElementById("subUrl").value || null
            };
            await apiRequest("/submissions", {
                method: "POST",
                body: JSON.stringify(payload)
            });
            e.target.reset();
            showAlert("Submission created successfully!", "success");
            loadMySubmissions();
        } catch (err) {
            showAlert(err.message, "error");
        }
    });

    document.getElementById("resubmitForm").addEventListener("submit", async (e) => {
        e.preventDefault();
        const id = document.getElementById("resubmitId").value;
        try {
            const payload = {
                title: document.getElementById("resubmitTitle").value,
                description: document.getElementById("resubmitDescription").value,
                submissionUrl: document.getElementById("resubmitUrl").value || null
            };
            await apiRequest(`/submissions/${id}/resubmit`, {
                method: "PUT",
                body: JSON.stringify(payload)
            });
            closeResubmitModal();
            showAlert("Entry resubmitted successfully!", "success");
            loadMySubmissions();
        } catch (err) {
            showAlert(err.message, "error");
        }
    });
});

async function loadMySubmissions() {
    const listEl = document.getElementById("submissionsList");
    try {
        const items = await apiRequest("/submissions/my");
        if (!items.length) {
            listEl.innerHTML = "<p>No submissions yet. Submit your first entry above.</p>";
            return;
        }

        listEl.innerHTML = items.map(item => {
            const limitReached = item.resubmissionCount >= 2;
            return `
                <div class="submission-item">
                    <div class="submission-top">
                        <div>
                            <strong>#${item.id} - ${escapeHtml(item.title)}</strong>
                            <p>${escapeHtml(item.description)}</p>
                            ${item.submissionUrl ? `<p class="meta">URL: <a href="${escapeHtml(item.submissionUrl)}" target="_blank">${escapeHtml(item.submissionUrl)}</a></p>` : ""}
                            <p class="meta">Resubmissions Used: <strong>${item.resubmissionCount} / 2</strong> (Remaining: ${item.remainingResubmissions})</p>
                            ${item.reviewerComment ? `<p class="meta">Reviewer Feedback: <em>${escapeHtml(item.reviewerComment)}</em></p>` : ""}
                        </div>
                        <span class="status-badge status-${item.status}">${item.status}</span>
                    </div>
                    <button
                        class="btn btn-primary"
                        ${limitReached ? "disabled" : ""}
                        onclick='openResubmitModal(${JSON.stringify(item)})'>
                        ${limitReached ? "Max Resubmissions Reached (2/2)" : "Resubmit Entry"}
                    </button>
                </div>
            `;
        }).join("");
    } catch (err) {
        showAlert(err.message, "error");
    }
}

function openResubmitModal(item) {
    document.getElementById("resubmitId").value = item.id;
    document.getElementById("resubmitTitle").value = item.title;
    document.getElementById("resubmitDescription").value = item.description;
    document.getElementById("resubmitUrl").value = item.submissionUrl || "";
    document.getElementById("resubmitModal").classList.remove("hidden");
}

function closeResubmitModal() {
    document.getElementById("resubmitModal").classList.add("hidden");
}

function escapeHtml(str) {
    return String(str || "")
        .replace(/&/g, "&amp;")
        .replace(/</g, "&lt;")
        .replace(/>/g, "&gt;")
        .replace(/"/g, "&quot;");
}
