document.addEventListener("DOMContentLoaded", async () => {
    window.SG_UI.wireChrome("/pages/digital-twin.html");
    const user = await window.SG_AUTH_GUARD.requireAuthentication();
    if (!user) return;
    document.getElementById("headerUserRole").textContent = user.role;
    document.getElementById("whatIfForm").addEventListener("submit", runSimulation);
    await loadGapAnalysis();
});

async function loadGapAnalysis() {
    const box = document.getElementById("gapTableBox");
    window.SG_UI.clear(box);
    try {
        const res = await window.SG_API.get("/student/skill-gap");
        const d = res.data;
        document.getElementById("readinessVal").textContent = `${d.readinessPercentage}%`;
        document.getElementById("missingCount").textContent = d.missingSkillsCount;
        document.getElementById("partialCount").textContent = d.partialSkillsCount;
        document.getElementById("strongCount").textContent = d.strongSkillsCount;

        const select = document.getElementById("simSkillId");
        window.SG_UI.clear(select);
        (d.gaps || []).forEach((g) => {
            const opt = document.createElement("option");
            opt.value = g.skillId;
            opt.textContent = `${g.skillName} (current: ${g.currentScore}, target: ${g.requiredScore})`;
            select.appendChild(opt);
        });

        const rows = (d.gaps || []).map((g) => [
            g.skillName, g.currentScore, g.requiredScore, g.gapScore,
            window.SG_UI.makeBadge(g.priority, g.priority === "CRITICAL" ? "pill-amber" : "pill-indigo"),
            g.status, g.explanation
        ]);
        box.appendChild(rows.length
            ? window.SG_UI.makeTable(["Skill", "Current", "Target", "Gap", "Priority", "Status", "Explanation"], rows)
            : window.SG_UI.makeEmpty("No required skills found for your selected role."));
    } catch (err) {
        window.SG_UI.setBanner("twinMessage", err.message, "error");
        box.appendChild(window.SG_UI.makeEmpty("Select a target career role first on Career Roles page."));
    }
}

async function runSimulation(event) {
    event.preventDefault();
    const skillId = Number(document.getElementById("simSkillId").value);
    const simulatedScore = Number(document.getElementById("simScore").value);
    try {
        const res = await window.SG_API.post("/student/simulations/what-if", {
            scenarioName: "Single Skill Boost",
            adjustments: [{ skillId, simulatedScore }]
        });
        const d = res.data;
        document.getElementById("simResultText").textContent =
            `Baseline: ${d.baselineReadiness}% → Projected: ${d.projectedReadiness}% (Delta: +${d.readinessDelta}%). ${d.disclaimer}`;
    } catch (err) {
        window.SG_UI.setBanner("twinMessage", err.message, "error");
    }
}
