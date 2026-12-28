document.addEventListener("DOMContentLoaded", async () => {
    window.SG_UI.wireChrome("/pages/roadmap.html");
    const user = await window.SG_AUTH_GUARD.requireAuthentication();
    if (!user) return;
    document.getElementById("headerUserRole").textContent = user.role;
    document.getElementById("genRoadmapBtn").addEventListener("click", generateRoadmap);
    await Promise.all([loadRoadmap(), loadHidden(), loadConfidence(), loadDecay()]);
});

async function generateRoadmap() {
    try {
        const res = await window.SG_API.post("/student/roadmap/generate", {});
        renderRoadmap(res.data);
        window.SG_UI.setBanner("intelMessage", "Personalized roadmap generated.", "success");
    } catch (err) {
        window.SG_UI.setBanner("intelMessage", err.message, "error");
    }
}

async function loadRoadmap() {
    try {
        const res = await window.SG_API.get("/student/roadmap");
        renderRoadmap(res.data);
    } catch (_err) {
        document.getElementById("roadmapBox").appendChild(window.SG_UI.makeEmpty("Select a target role and generate your roadmap."));
    }
}

function renderRoadmap(d) {
    const box = document.getElementById("roadmapBox");
    window.SG_UI.clear(box);
    if (!d || !d.tasks || d.tasks.length === 0) {
        document.getElementById("roadmapMeta").textContent = "No active roadmap tasks.";
        box.appendChild(window.SG_UI.makeEmpty("Click 'Generate / Refresh Roadmap' after selecting a target career role."));
        return;
    }
    document.getElementById("roadmapMeta").textContent =
        `${d.title} · Est. ${d.estimatedWeeks} weeks at ${d.weeklyLearningHoursUsed} hrs/wk (${d.completedTasks}/${d.totalTasks} done)`;

    const rows = d.tasks.map((t) => {
        const btn = document.createElement("button");
        btn.type = "button";
        btn.className = "btn-sm";
        btn.textContent = t.itemStatus === "COMPLETED" ? "Mark Pending" : "Mark Complete";
        btn.addEventListener("click", async () => {
            const next = t.itemStatus === "COMPLETED" ? "PENDING" : "COMPLETED";
            await window.SG_API.put(`/student/roadmap/tasks/${t.itemId}`, { itemStatus: next });
            await loadRoadmap();
        });
        return [t.sequenceNumber, t.skillName, `Week ${t.suggestedWeek}`, `${t.estimatedHours}h`, t.itemStatus, t.reason, btn];
    });
    box.appendChild(window.SG_UI.makeTable(["#", "Skill", "Schedule", "Hours", "Status", "Reason", "Action"], rows));
}

async function loadHidden() {
    const box = document.getElementById("hiddenBox");
    window.SG_UI.clear(box);
    const res = await window.SG_API.get("/student/hidden-skills");
    const items = (res.data && res.data.potentialSkills) || [];
    box.appendChild(items.length
        ? window.SG_UI.makeTable(["Potential Foundation", "Status", "Matched Signals", "Reason"],
            items.map((i) => [i.potentialSkill, i.status, (i.matchedSignals || []).join(", "), i.reason]))
        : window.SG_UI.makeEmpty("Add more related skills to see inferred transferable foundations."));
}

async function loadConfidence() {
    const box = document.getElementById("confidenceBox");
    window.SG_UI.clear(box);
    const res = await window.SG_API.get("/student/confidence-analysis");
    const items = (res.data && res.data.skills) || [];
    box.appendChild(items.length
        ? window.SG_UI.makeTable(["Skill", "Confidence", "Verified", "Status", "Explanation"],
            items.map((i) => [i.skillName, `${i.confidenceScore}%`, i.verifiedScore ?? "—", i.calibrationStatus, i.explanation]))
        : window.SG_UI.makeEmpty("No skills recorded yet."));
}

async function loadDecay() {
    const box = document.getElementById("decayBox");
    window.SG_UI.clear(box);
    const res = await window.SG_API.get("/student/skill-decay");
    const items = (res.data && res.data.skills) || [];
    box.appendChild(items.length
        ? window.SG_UI.makeTable(["Skill", "Last Practiced", "Days Inactive", "Status", "Recommendation"],
            items.map((i) => [i.skillName, i.lastPracticedDate || "Not set", i.daysSincePractice ?? "—", i.status, i.recommendation]))
        : window.SG_UI.makeEmpty("No skills recorded yet."));
}
