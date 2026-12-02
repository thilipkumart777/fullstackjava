document.addEventListener("DOMContentLoaded", () => {
    const user = getUserInfo();
    if (!user || !getToken() || user.role !== "REVIEWER") {
        logout();
        return;
    }

    document.getElementById("userBadge").textContent = `${user.fullName} (${user.role})`;
    loadAllSubmissions();
});

async function loadAllSubmissions() {
    const listEl = document.getElementById("allSubmissionsList");
    try {
        const items = await apiRequest("/submissions");
        if (!items.length) {
            listEl.innerHTML = "<p>No submissions found in the database.</p>";
            return;
        }

        listEl.innerHTML = items.map(item => `
            <div class="submission-item">
                <div class="submission-top">
                    <div>
                        <strong>#${item.id} - ${escapeHtml(item.title)}</strong>
                        <p class="meta">Submitted by: <strong>${escapeHtml(item.contributorName)}</strong> (${escapeHtml(item.contributorEmail)})</p>
                        <p>${escapeHtml(item.description)}</p>
                        ${item.submissionUrl ? `<p class="meta">URL: <a href="${escapeHtml(item.submissionUrl)}" target="_blank">${escapeHtml(item.submissionUrl)}</a></p>` : ""}
                        <p class="meta">Resubmission Count: ${item.resubmissionCount} / 2</p>
                    </div>
                    <span class="status-badge status-${item.status}">${item.status}</span>
                </div>

                <div class="review-controls">
                    <label for="comment-${item.id}">Reviewer Comment (Optional)</label>
                    <input type="text" id="comment-${item.id}" value="${escapeHtml(item.reviewerComment || "")}" placeholder="Add feedback for contributor...">
                    <div class="review-buttons">
                        <button class="btn btn-approve" onclick="submitDecision(${item.id}, 'APPROVED')">Approve</button>
                        <button class="btn btn-reject" onclick="submitDecision(${item.id}, 'REJECTED')">Reject</button>
                    </div>
                </div>
            </div>
        `).join("");
    } catch (err) {
        showAlert(err.message, "error");
    }
}

async function submitDecision(submissionId, status) {
    const comment = document.getElementById(`comment-${submissionId}`).value;
    try {
        await apiRequest(`/submissions/${submissionId}/review`, {
            method: "PATCH",
            body: JSON.stringify({
                status: status,
                reviewerComment: comment
            })
        });
        showAlert(`Submission #${submissionId} marked as ${status}.`, "success");
        loadAllSubmissions();
    } catch (err) {
        showAlert(err.message, "error");
    }
}

function escapeHtml(str) {
    return String(str || "")
        .replace(/&/g, "&amp;")
        .replace(/</g, "&lt;")
        .replace(/>/g, "&gt;")
        .replace(/"/g, "&quot;");
}
