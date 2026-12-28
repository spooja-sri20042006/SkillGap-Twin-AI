/**
 * Skill Detail page: prerequisites, related roles, student's record & URL evidence CRUD.
 */
let activeUserSkillId = null;

document.addEventListener("DOMContentLoaded", async () => {
    const logoutBtn = document.getElementById("logoutBtn");
    if (logoutBtn) logoutBtn.addEventListener("click", () => window.SG_AUTH_GUARD.logout());
    const menuBtn = document.getElementById("mobileMenuBtn");
    const sidebar = document.getElementById("sidebar");
    if (menuBtn && sidebar) menuBtn.addEventListener("click", () => sidebar.classList.toggle("open"));

    document.getElementById("evidenceForm").addEventListener("submit", handleAddEvidence);

    const user = await window.SG_AUTH_GUARD.requireAuthentication();
    if (!user) return;
    document.getElementById("headerUserRole").textContent = user.role;

    const skillId = new URLSearchParams(window.location.search).get("skillId");
    if (!skillId) {
        showBanner("detailMessage", "Missing skillId in URL.", "error");
        return;
    }
    await loadDetail(skillId);
});

async function loadDetail(skillId) {
    try {
        const res = await window.SG_API.get(`/skills/${encodeURIComponent(skillId)}`);
        const d = res.data;
        if (!d) return;

        document.getElementById("skillTitle").textContent = d.name;
        document.getElementById("skillMeta").textContent =
            `${d.categoryName} · ${d.difficultyLevel} · Est. ${d.estimatedLearningHours} hrs`;
        document.getElementById("skillDesc").textContent = d.description || "No description available.";

        renderTags("prereqTags", d.prerequisites, "No prerequisites configured.");
        renderTags("roleTags", d.relatedCareerRoles, "Not mapped to seeded career roles yet.");

        const statusBox = document.getElementById("studentSkillStatus");
        if (d.addedByCurrentStudent && d.studentSkill) {
            const us = d.studentSkill;
            activeUserSkillId = us.userSkillId;
            statusBox.textContent =
                `Added — Proficiency: ${us.proficiency || "—"} | Confidence: ${us.confidencePercentage ?? 0}% | Status: ${us.learningStatus || "—"} | Verified Score: ${us.verifiedScore ?? "Not yet verified"}`;
            const histLink = document.getElementById("historyLink");
            histLink.href = `/pages/skill-history.html?userSkillId=${encodeURIComponent(activeUserSkillId)}`;
            histLink.hidden = false;
            document.getElementById("addSkillCta").hidden = true;
            document.getElementById("evidenceSection").hidden = false;
            await loadEvidence();
        } else {
            statusBox.textContent = "You have not added this skill to your profile yet.";
            const cta = document.getElementById("addSkillCta");
            cta.href = `/pages/skills.html?addSkillId=${encodeURIComponent(d.id)}`;
            cta.hidden = false;
        }
    } catch (error) {
        showBanner("detailMessage", error.message || "Failed to load skill details.", "error");
    }
}

async function loadEvidence() {
    if (!activeUserSkillId) return;
    const list = document.getElementById("evidenceList");
    while (list.firstChild) list.removeChild(list.firstChild);

    try {
        const res = await window.SG_API.get(`/student/skills/${activeUserSkillId}/evidence`);
        const items = res.data || [];
        if (items.length === 0) {
            const empty = document.createElement("div");
            empty.className = "empty-state";
            empty.textContent = "No evidence URLs submitted yet.";
            list.appendChild(empty);
            return;
        }

        const table = document.createElement("table");
        table.className = "sg-table";
        const tbody = document.createElement("tbody");

        items.forEach((ev) => {
            const tr = document.createElement("tr");
            const tdTitle = document.createElement("td");
            const a = document.createElement("a");
            a.href = ev.referenceUrl;
            a.target = "_blank";
            a.rel = "noopener noreferrer";
            a.className = "link-btn";
            a.textContent = ev.title;
            tdTitle.appendChild(a);
            tr.appendChild(tdTitle);

            const tdType = document.createElement("td");
            tdType.textContent = ev.evidenceType;
            tr.appendChild(tdType);

            const tdStatus = document.createElement("td");
            const pill = document.createElement("span");
            pill.className = "pill pill-amber";
            pill.textContent = ev.verificationStatus;
            tdStatus.appendChild(pill);
            tr.appendChild(tdStatus);

            const tdDel = document.createElement("td");
            const delBtn = document.createElement("button");
            delBtn.type = "button";
            delBtn.className = "btn-sm btn-sm-danger";
            delBtn.textContent = "Delete";
            delBtn.addEventListener("click", () => handleDeleteEvidence(ev.id));
            tdDel.appendChild(delBtn);
            tr.appendChild(tdDel);

            tbody.appendChild(tr);
        });

        table.appendChild(tbody);
        list.appendChild(table);
    } catch (error) {
        showBanner("evidenceMessage", error.message || "Failed to load evidence.", "error");
    }
}

async function handleAddEvidence(event) {
    event.preventDefault();
    if (!activeUserSkillId) return;

    const btn = document.getElementById("addEvidenceBtn");
    btn.disabled = true;
    try {
        await window.SG_API.post(`/student/skills/${activeUserSkillId}/evidence`, {
            evidenceType: document.getElementById("evidenceType").value,
            title: document.getElementById("evidenceTitle").value.trim(),
            referenceUrl: document.getElementById("evidenceUrl").value.trim()
        });
        event.target.reset();
        showBanner("evidenceMessage", "Evidence submitted with PENDING verification.", "success");
        await loadEvidence();
    } catch (error) {
        showBanner("evidenceMessage", error.message || "Failed to submit evidence.", "error");
    } finally {
        btn.disabled = false;
    }
}

async function handleDeleteEvidence(evidenceId) {
    if (!window.confirm("Remove this evidence link?")) return;
    try {
        await window.SG_API.del(`/student/skills/${activeUserSkillId}/evidence/${evidenceId}`);
        showBanner("evidenceMessage", "Evidence removed.", "success");
        await loadEvidence();
    } catch (error) {
        showBanner("evidenceMessage", error.message || "Failed to remove evidence.", "error");
    }
}

function renderTags(containerId, items, emptyText) {
    const el = document.getElementById(containerId);
    while (el.firstChild) el.removeChild(el.firstChild);
    if (!items || items.length === 0) {
        const span = document.createElement("span");
        span.className = "pill pill-slate";
        span.textContent = emptyText;
        el.appendChild(span);
        return;
    }
    items.forEach((name) => {
        const span = document.createElement("span");
        span.className = "pill pill-indigo";
        span.textContent = name;
        el.appendChild(span);
    });
}

function showBanner(id, text, type) {
    const el = document.getElementById(id);
    if (!el) return;
    el.textContent = text;
    el.className = `status-banner ${type === "success" ? "status-success" : "status-error"}`;
    el.hidden = false;
}
