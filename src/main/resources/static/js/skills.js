/**
 * My Skills page: summary cards, filterable table, add/edit modal, delete confirmation.
 * Uses safe DOM creation (textContent) — zero unsafe innerHTML.
 */
let currentPage = 0;
let editingUserSkillId = null;

document.addEventListener("DOMContentLoaded", async () => {
    wireLayoutControls();
    wirePageControls();

    const user = await window.SG_AUTH_GUARD.requireAuthentication();
    if (!user) {
        return;
    }
    setText("headerUserRole", user.role);

    await Promise.all([loadCategories(), loadCatalogOptions(), loadSummary(), loadMySkills(0)]);

    const params = new URLSearchParams(window.location.search);
    const addSkillId = params.get("addSkillId");
    if (addSkillId) {
        openSkillModal(null, addSkillId);
    }
});

function wireLayoutControls() {
    const logoutBtn = document.getElementById("logoutBtn");
    if (logoutBtn) {
        logoutBtn.addEventListener("click", () => window.SG_AUTH_GUARD.logout());
    }
    const menuBtn = document.getElementById("mobileMenuBtn");
    const sidebar = document.getElementById("sidebar");
    if (menuBtn && sidebar) {
        menuBtn.addEventListener("click", () => sidebar.classList.toggle("open"));
    }
}

function wirePageControls() {
    document.getElementById("openAddSkillBtn").addEventListener("click", () => openSkillModal(null));
    document.getElementById("closeModalBtn").addEventListener("click", closeSkillModal);
    document.getElementById("cancelModalBtn").addEventListener("click", closeSkillModal);
    document.getElementById("applyFiltersBtn").addEventListener("click", () => loadMySkills(0));
    document.getElementById("prevPageBtn").addEventListener("click", () => {
        if (currentPage > 0) loadMySkills(currentPage - 1);
    });
    document.getElementById("nextPageBtn").addEventListener("click", () => loadMySkills(currentPage + 1));
    document.getElementById("skillForm").addEventListener("submit", handleSaveSkill);
}

async function loadCategories() {
    try {
        const res = await window.SG_API.get("/skill-categories");
        const select = document.getElementById("filterCategory");
        (res.data || []).forEach((cat) => {
            const opt = document.createElement("option");
            opt.value = cat.id;
            opt.textContent = cat.name;
            select.appendChild(opt);
        });
    } catch (_err) {
        // Non-blocking filter load failure
    }
}

async function loadCatalogOptions() {
    try {
        const res = await window.SG_API.get("/skills?page=0&size=50&sortDir=asc");
        const select = document.getElementById("modalSkillId");
        const items = res.data && res.data.content ? res.data.content : [];
        items.forEach((s) => {
            const opt = document.createElement("option");
            opt.value = s.id;
            opt.textContent = `${s.name} (${s.categoryName})`;
            select.appendChild(opt);
        });
    } catch (_err) {
        // Handled when user tries to save
    }
}

async function loadSummary() {
    try {
        const res = await window.SG_API.get("/student/skills/summary");
        const d = res.data || {};
        setText("sumTotal", d.totalSkills ?? 0);
        setText("sumLearning", (d.learningSkills ?? 0) + (d.practicingSkills ?? 0));
        setText("sumConfident", d.confidentSkills ?? 0);
        setText("sumRevision", d.needsRevisionSkills ?? 0);
        setText("sumEvidence", d.skillsWithEvidence ?? 0);
    } catch (_err) {
        showBanner("pageMessage", "Could not load skill summary.", "error");
    }
}

async function loadMySkills(page) {
    currentPage = page;
    const container = document.getElementById("skillsContainer");
    const pagination = document.getElementById("paginationBar");
    clearEl(container);

    const params = new URLSearchParams({ page: String(page), size: "10" });
    const q = document.getElementById("filterQuery").value.trim();
    const cat = document.getElementById("filterCategory").value;
    const prof = document.getElementById("filterProficiency").value;
    const status = document.getElementById("filterStatus").value;
    if (q) params.set("query", q);
    if (cat) params.set("categoryId", cat);
    if (prof) params.set("proficiency", prof);
    if (status) params.set("learningStatus", status);

    try {
        const res = await window.SG_API.get(`/student/skills?${params.toString()}`);
        const data = res.data || { content: [], page: 0, totalPages: 0, totalElements: 0, last: true };
        if (data.content.length === 0) {
            const empty = document.createElement("div");
            empty.className = "empty-state";
            empty.textContent = "No skills found. Click 'Add Skill' or explore the Skill Catalog to get started.";
            container.appendChild(empty);
            pagination.hidden = true;
            return;
        }

        const wrap = document.createElement("div");
        wrap.className = "table-wrap";
        const table = document.createElement("table");
        table.className = "sg-table";

        const thead = document.createElement("thead");
        const headRow = document.createElement("tr");
        ["Skill", "Category", "Proficiency", "Confidence", "Status", "Last Practiced", "Actions"].forEach((h) => {
            const th = document.createElement("th");
            th.textContent = h;
            headRow.appendChild(th);
        });
        thead.appendChild(headRow);
        table.appendChild(thead);

        const tbody = document.createElement("tbody");
        data.content.forEach((s) => {
            const tr = document.createElement("tr");

            const tdName = document.createElement("td");
            const nameLink = document.createElement("a");
            nameLink.href = `/pages/skill-detail.html?skillId=${encodeURIComponent(s.skillId)}`;
            nameLink.className = "link-btn";
            nameLink.textContent = s.skillName;
            tdName.appendChild(nameLink);
            tr.appendChild(tdName);

            tr.appendChild(makeTd(s.categoryName));
            tr.appendChild(makeBadgeTd(s.proficiency || "—", "pill-indigo"));
            tr.appendChild(makeTd(s.confidencePercentage != null ? `${s.confidencePercentage}%` : "—"));
            tr.appendChild(makeBadgeTd(s.learningStatus || "—",
                s.learningStatus === "CONFIDENT" ? "pill-green"
                    : s.learningStatus === "NEEDS_REVISION" ? "pill-amber" : "pill-slate"));
            tr.appendChild(makeTd(s.lastPracticedDate || "Not set"));

            const tdActions = document.createElement("td");
            const actWrap = document.createElement("div");
            actWrap.className = "card-actions";

            const editBtn = document.createElement("button");
            editBtn.type = "button";
            editBtn.className = "btn-sm";
            editBtn.textContent = "Edit";
            editBtn.addEventListener("click", () => openSkillModal(s));
            actWrap.appendChild(editBtn);

            const histLink = document.createElement("a");
            histLink.className = "btn-sm";
            histLink.href = `/pages/skill-history.html?userSkillId=${encodeURIComponent(s.userSkillId)}`;
            histLink.textContent = "History";
            actWrap.appendChild(histLink);

            const delBtn = document.createElement("button");
            delBtn.type = "button";
            delBtn.className = "btn-sm btn-sm-danger";
            delBtn.textContent = "Delete";
            delBtn.addEventListener("click", () => handleDeleteSkill(s));
            actWrap.appendChild(delBtn);

            tdActions.appendChild(actWrap);
            tr.appendChild(tdActions);
            tbody.appendChild(tr);
        });
        table.appendChild(tbody);
        wrap.appendChild(table);
        container.appendChild(wrap);

        pagination.hidden = false;
        setText("pageInfo", `Page ${data.page + 1} of ${Math.max(1, data.totalPages)} (${data.totalElements} skills)`);
        document.getElementById("prevPageBtn").disabled = data.page === 0;
        document.getElementById("nextPageBtn").disabled = data.last;
    } catch (error) {
        showBanner("pageMessage", error.message || "Failed to load skills.", "error");
    }
}

function openSkillModal(existing, preselectSkillId) {
    hideBanner("modalMessage");
    const modal = document.getElementById("skillModal");
    const skillSelect = document.getElementById("modalSkillId");
    const title = document.getElementById("modalTitle");

    if (existing) {
        editingUserSkillId = existing.userSkillId;
        title.textContent = `Edit ${existing.skillName}`;
        skillSelect.value = String(existing.skillId);
        skillSelect.disabled = true;
        document.getElementById("modalProficiency").value = existing.proficiency || "BEGINNER";
        document.getElementById("modalExperience").value = existing.experienceMonths ?? 0;
        document.getElementById("modalConfidence").value = existing.confidencePercentage ?? 0;
        document.getElementById("modalStatus").value = existing.learningStatus || "LEARNING";
        document.getElementById("modalLastPracticed").value = existing.lastPracticedDate || "";
        document.getElementById("modalNotes").value = existing.notes || "";
    } else {
        editingUserSkillId = null;
        title.textContent = "Add Skill";
        document.getElementById("skillForm").reset();
        skillSelect.disabled = false;
        if (preselectSkillId) {
            skillSelect.value = String(preselectSkillId);
        }
    }
    modal.hidden = false;
}

function closeSkillModal() {
    document.getElementById("skillModal").hidden = true;
    editingUserSkillId = null;
}

async function handleSaveSkill(event) {
    event.preventDefault();
    hideBanner("modalMessage");

    const btn = document.getElementById("saveSkillBtn");
    btn.disabled = true;
    btn.textContent = "Saving...";

    const lastDate = document.getElementById("modalLastPracticed").value;
    const notesVal = document.getElementById("modalNotes").value.trim();

    const common = {
        proficiency: document.getElementById("modalProficiency").value,
        experienceMonths: parseInt(document.getElementById("modalExperience").value || "0", 10),
        confidencePercentage: Number(document.getElementById("modalConfidence").value),
        learningStatus: document.getElementById("modalStatus").value,
        lastPracticedDate: lastDate || null,
        notes: notesVal || null
    };

    try {
        if (editingUserSkillId) {
            await window.SG_API.put(`/student/skills/${editingUserSkillId}`, common);
            showBanner("pageMessage", "Skill updated successfully.", "success");
        } else {
            const skillId = Number(document.getElementById("modalSkillId").value);
            await window.SG_API.post("/student/skills", { skillId, ...common });
            showBanner("pageMessage", "Skill added successfully.", "success");
        }
        closeSkillModal();
        await Promise.all([loadSummary(), loadMySkills(currentPage)]);
    } catch (error) {
        let msg = error.message || "Could not save skill.";
        if (error.errors) {
            const first = Object.values(error.errors)[0];
            if (first) msg = `${msg}: ${first}`;
        }
        showBanner("modalMessage", msg, "error");
    } finally {
        btn.disabled = false;
        btn.textContent = "Save Skill";
    }
}

async function handleDeleteSkill(skill) {
    if (!window.confirm(`Remove "${skill.skillName}" from your skills? Existing history/evidence records are preserved.`)) {
        return;
    }
    try {
        await window.SG_API.del(`/student/skills/${skill.userSkillId}`);
        showBanner("pageMessage", `"${skill.skillName}" removed.`, "success");
        await Promise.all([loadSummary(), loadMySkills(0)]);
    } catch (error) {
        showBanner("pageMessage", error.message || "Failed to delete skill.", "error");
    }
}

function makeTd(text) {
    const td = document.createElement("td");
    td.textContent = text;
    return td;
}

function makeBadgeTd(text, cls) {
    const td = document.createElement("td");
    const span = document.createElement("span");
    span.className = `pill ${cls}`;
    span.textContent = text;
    td.appendChild(span);
    return td;
}

function setText(id, val) {
    const el = document.getElementById(id);
    if (el) el.textContent = String(val);
}

function clearEl(el) {
    while (el.firstChild) el.removeChild(el.firstChild);
}

function showBanner(id, text, type) {
    const el = document.getElementById(id);
    if (!el) return;
    el.textContent = text;
    el.className = `status-banner ${type === "success" ? "status-success" : "status-error"}`;
    el.hidden = false;
}

function hideBanner(id) {
    const el = document.getElementById(id);
    if (el) el.hidden = true;
}
