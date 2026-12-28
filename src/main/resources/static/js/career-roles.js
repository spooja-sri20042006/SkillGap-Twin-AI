document.addEventListener("DOMContentLoaded", async () => {
    window.SG_UI.wireChrome("/pages/career-roles.html");
    const user = await window.SG_AUTH_GUARD.requireAuthentication();
    if (!user) return;
    document.getElementById("headerUserRole").textContent = user.role;
    await Promise.all([loadTargetRole(), loadRoles()]);
});

async function loadTargetRole() {
    try {
        const res = await window.SG_API.get("/student/target-role");
        const el = document.getElementById("currentTargetText");
        if (res.data) {
            el.textContent = `${res.data.careerRoleName} (Target Date: ${res.data.targetDate || "Not set"})`;
        } else {
            el.textContent = "No target role selected yet. Choose one below.";
        }
    } catch (_err) {
        document.getElementById("currentTargetText").textContent = "Could not load target role.";
    }
}

async function loadRoles() {
    const grid = document.getElementById("rolesGrid");
    window.SG_UI.clear(grid);
    try {
        const res = await window.SG_API.get("/career-roles");
        (res.data || []).forEach((role) => {
            const card = document.createElement("article");
            card.className = "skill-card";
            const h3 = document.createElement("h3");
            h3.textContent = role.name;
            card.appendChild(h3);

            const meta = document.createElement("div");
            meta.className = "card-meta";
            meta.textContent = `${role.totalRequiredSkills} required skills · ${role.mandatorySkills} mandatory`;
            card.appendChild(meta);

            const p = document.createElement("p");
            p.textContent = role.description || "";
            card.appendChild(p);

            const acts = document.createElement("div");
            acts.className = "card-actions";
            const viewBtn = document.createElement("button");
            viewBtn.type = "button";
            viewBtn.className = "btn-sm";
            viewBtn.textContent = "View Skills";
            viewBtn.addEventListener("click", () => viewRoleSkills(role));
            acts.appendChild(viewBtn);

            const pickBtn = document.createElement("button");
            pickBtn.type = "button";
            pickBtn.className = "btn-sm btn-sm-primary";
            pickBtn.textContent = "Select as Target";
            pickBtn.addEventListener("click", () => selectTarget(role.id, role.name));
            acts.appendChild(pickBtn);

            card.appendChild(acts);
            grid.appendChild(card);
        });
    } catch (err) {
        window.SG_UI.setBanner("rolesMessage", err.message, "error");
    }
}

async function viewRoleSkills(role) {
    const card = document.getElementById("roleDetailCard");
    const box = document.getElementById("roleSkillsTable");
    document.getElementById("roleDetailTitle").textContent = `${role.name} — Required Skills`;
    window.SG_UI.clear(box);
    try {
        const res = await window.SG_API.get(`/career-roles/${role.id}/skills`);
        const rows = (res.data || []).map((s) => [
            s.skillName, s.categoryName, s.difficulty,
            s.requiredProficiency, s.importanceWeight, s.mandatory ? "Mandatory" : "Optional"
        ]);
        box.appendChild(rows.length ? window.SG_UI.makeTable(
            ["Skill", "Category", "Difficulty", "Target Score", "Weight", "Requirement"], rows)
            : window.SG_UI.makeEmpty("No required skills mapped to this role yet."));
        card.hidden = false;
    } catch (err) {
        window.SG_UI.setBanner("rolesMessage", err.message, "error");
    }
}

async function selectTarget(roleId, roleName) {
    const targetDate = document.getElementById("targetDateInput").value || null;
    try {
        await window.SG_API.post("/student/target-role", { careerRoleId: roleId, targetDate });
        window.SG_UI.setBanner("rolesMessage", `Target role set to "${roleName}".`, "success");
        await loadTargetRole();
    } catch (err) {
        window.SG_UI.setBanner("rolesMessage", err.message, "error");
    }
}
