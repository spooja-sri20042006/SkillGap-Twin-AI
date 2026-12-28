document.addEventListener("DOMContentLoaded", async () => {
    window.SG_UI.wireChrome("/pages/reports.html");
    const user = await window.SG_AUTH_GUARD.requireAuthentication();
    if (!user) return;
    document.getElementById("headerUserRole").textContent = user.role;
    document.getElementById("downloadPdfBtn").addEventListener("click", downloadPdf);
    await loadOpportunities();
});

async function loadOpportunities() {
    const box = document.getElementById("oppBox");
    window.SG_UI.clear(box);
    try {
        const res = await window.SG_API.get("/student/opportunities");
        const items = (res.data && res.data.recommendations) || [];
        const rows = items.map((r) => [
            r.careerRoleName,
            `${r.readinessPercentage}%`,
            r.strongSkillsCount,
            (r.missingMandatorySkills || []).join(", ") || "None"
        ]);
        box.appendChild(rows.length
            ? window.SG_UI.makeTable(["Role", "Weighted Readiness", "Strong Skills", "Missing Mandatory"], rows)
            : window.SG_UI.makeEmpty("No role mappings available."));
    } catch (err) {
        window.SG_UI.setBanner("reportsMessage", err.message, "error");
    }
}

async function downloadPdf() {
    try {
        const token = window.SG_API.getToken();
        const response = await fetch("/api/student/reports/career.pdf", {
            headers: { Authorization: `Bearer ${token}` }
        });
        if (!response.ok) throw new Error("Could not generate PDF report.");
        const blob = await response.blob();
        const url = URL.createObjectURL(blob);
        const a = document.createElement("a");
        a.href = url;
        a.download = "skillgap-career-report.pdf";
        document.body.appendChild(a);
        a.click();
        a.remove();
        URL.revokeObjectURL(url);
        window.SG_UI.setBanner("reportsMessage", "PDF report downloaded.", "success");
    } catch (err) {
        window.SG_UI.setBanner("reportsMessage", err.message, "error");
    }
}
