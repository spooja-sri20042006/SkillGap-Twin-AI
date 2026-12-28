document.addEventListener("DOMContentLoaded", async () => {
    window.SG_UI.wireChrome("/pages/admin-dashboard.html");
    const user = await window.SG_AUTH_GUARD.requireAuthentication();
    if (!user) return;
    document.getElementById("headerUserRole").textContent = user.role;
    await Promise.all([loadPendingEvidence(), loadAdminStats()]);
});

async function loadPendingEvidence() {
    const box = document.getElementById("pendingEvidenceBox");
    window.SG_UI.clear(box);
    try {
        const res = await window.SG_API.get("/mentor/evidence/pending");
        const list = res.data || [];
        if (!list.length) {
            box.appendChild(window.SG_UI.makeEmpty("No pending evidence records."));
            return;
        }
        const rows = list.map((ev) => {
            const approve = document.createElement("button");
            approve.type = "button";
            approve.className = "btn-sm btn-sm-primary";
            approve.textContent = "Verify";
            approve.addEventListener("click", () => reviewEvidence(ev.id, "VERIFIED"));
            return [ev.studentName, ev.skillName, ev.title, ev.evidenceType, approve];
        });
        box.appendChild(window.SG_UI.makeTable(["Student", "Skill", "Title", "Type", "Action"], rows));
    } catch (err) {
        box.appendChild(window.SG_UI.makeEmpty(err.message || "MENTOR or ADMIN role required."));
    }
}

async function reviewEvidence(id, status) {
    try {
        await window.SG_API.put(`/mentor/evidence/${id}/verify`, { status, remarks: "Reviewed via console" });
        window.SG_UI.setBanner("adminMessage", `Evidence marked ${status}.`, "success");
        await loadPendingEvidence();
    } catch (err) {
        window.SG_UI.setBanner("adminMessage", err.message, "error");
    }
}

async function loadAdminStats() {
    const box = document.getElementById("adminStatsBox");
    window.SG_UI.clear(box);
    try {
        const res = await window.SG_API.get("/admin/stats");
        const s = res.data;
        box.appendChild(window.SG_UI.makeTable(
            ["Metric", "Value"],
            [
                ["Total Users", s.totalUsers],
                ["Skill Categories", s.totalCategories],
                ["Skills", s.totalSkills],
                ["Career Roles", s.totalCareerRoles],
                ["Pending Evidence", s.pendingEvidence]
            ]
        ));
    } catch (err) {
        box.appendChild(window.SG_UI.makeEmpty(err.message || "ADMIN role required."));
    }
}
