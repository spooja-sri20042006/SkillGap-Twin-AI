/**
 * Skill History page: displays recorded proficiency & confidence changes newest first.
 */
let historyPage = 0;
let historyUserSkillId = null;

document.addEventListener("DOMContentLoaded", async () => {
    const logoutBtn = document.getElementById("logoutBtn");
    if (logoutBtn) logoutBtn.addEventListener("click", () => window.SG_AUTH_GUARD.logout());
    const menuBtn = document.getElementById("mobileMenuBtn");
    const sidebar = document.getElementById("sidebar");
    if (menuBtn && sidebar) menuBtn.addEventListener("click", () => sidebar.classList.toggle("open"));

    document.getElementById("prevPageBtn").addEventListener("click", () => {
        if (historyPage > 0) loadHistory(historyPage - 1);
    });
    document.getElementById("nextPageBtn").addEventListener("click", () => loadHistory(historyPage + 1));

    const user = await window.SG_AUTH_GUARD.requireAuthentication();
    if (!user) return;
    document.getElementById("headerUserRole").textContent = user.role;

    historyUserSkillId = new URLSearchParams(window.location.search).get("userSkillId");
    if (!historyUserSkillId) {
        const msg = document.getElementById("historyMessage");
        msg.textContent = "Missing userSkillId parameter.";
        msg.className = "status-banner status-error";
        msg.hidden = false;
        return;
    }

    await loadHistory(0);
});

async function loadHistory(page) {
    historyPage = page;
    const container = document.getElementById("historyContainer");
    const pagination = document.getElementById("paginationBar");
    while (container.firstChild) container.removeChild(container.firstChild);

    try {
        const res = await window.SG_API.get(
            `/student/skills/${encodeURIComponent(historyUserSkillId)}/history?page=${page}&size=10`);
        const data = res.data || { content: [], page: 0, totalPages: 0, totalElements: 0, last: true };

        if (data.content.length === 0) {
            const empty = document.createElement("div");
            empty.className = "empty-state";
            empty.textContent = "No progress history recorded yet.";
            container.appendChild(empty);
            pagination.hidden = true;
            return;
        }

        document.getElementById("historyTitle").textContent = `History — ${data.content[0].skillName}`;

        const wrap = document.createElement("div");
        wrap.className = "table-wrap";
        const table = document.createElement("table");
        table.className = "sg-table";
        const thead = document.createElement("thead");
        const hr = document.createElement("tr");
        ["Date", "Proficiency Change", "Confidence Change", "Reason"].forEach((h) => {
            const th = document.createElement("th");
            th.textContent = h;
            hr.appendChild(th);
        });
        thead.appendChild(hr);
        table.appendChild(thead);

        const tbody = document.createElement("tbody");
        data.content.forEach((item) => {
            const tr = document.createElement("tr");
            const tdDate = document.createElement("td");
            tdDate.textContent = item.recordedAt ? item.recordedAt.replace("T", " ").substring(0, 19) : "—";
            tr.appendChild(tdDate);

            const tdProf = document.createElement("td");
            tdProf.textContent = `${item.previousProficiency || "—"} → ${item.newProficiency || "—"}`;
            tr.appendChild(tdProf);

            const tdConf = document.createElement("td");
            const prevC = item.previousConfidence != null ? `${item.previousConfidence}%` : "—";
            const newC = item.newConfidence != null ? `${item.newConfidence}%` : "—";
            tdConf.textContent = `${prevC} → ${newC}`;
            tr.appendChild(tdConf);

            const tdReason = document.createElement("td");
            tdReason.textContent = item.changeReason || "—";
            tr.appendChild(tdReason);

            tbody.appendChild(tr);
        });
        table.appendChild(tbody);
        wrap.appendChild(table);
        container.appendChild(wrap);

        pagination.hidden = false;
        document.getElementById("pageInfo").textContent =
            `Page ${data.page + 1} of ${Math.max(1, data.totalPages)} (${data.totalElements} entries)`;
        document.getElementById("prevPageBtn").disabled = data.page === 0;
        document.getElementById("nextPageBtn").disabled = data.last;
    } catch (error) {
        const msg = document.getElementById("historyMessage");
        msg.textContent = error.message || "Failed to load history.";
        msg.className = "status-banner status-error";
        msg.hidden = false;
    }
}
