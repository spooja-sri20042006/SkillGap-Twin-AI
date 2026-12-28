/**
 * Skill Catalog page: search, category/difficulty filter, pagination, add-to-my-skills.
 */
let catalogPage = 0;

document.addEventListener("DOMContentLoaded", async () => {
    const logoutBtn = document.getElementById("logoutBtn");
    if (logoutBtn) logoutBtn.addEventListener("click", () => window.SG_AUTH_GUARD.logout());
    const menuBtn = document.getElementById("mobileMenuBtn");
    const sidebar = document.getElementById("sidebar");
    if (menuBtn && sidebar) menuBtn.addEventListener("click", () => sidebar.classList.toggle("open"));

    document.getElementById("applyCatalogFilterBtn").addEventListener("click", () => loadCatalog(0));
    document.getElementById("prevPageBtn").addEventListener("click", () => {
        if (catalogPage > 0) loadCatalog(catalogPage - 1);
    });
    document.getElementById("nextPageBtn").addEventListener("click", () => loadCatalog(catalogPage + 1));

    const user = await window.SG_AUTH_GUARD.requireAuthentication();
    if (!user) return;
    document.getElementById("headerUserRole").textContent = user.role;

    await Promise.all([loadCategories(), loadCatalog(0)]);
});

async function loadCategories() {
    try {
        const res = await window.SG_API.get("/skill-categories");
        const select = document.getElementById("catalogCategory");
        (res.data || []).forEach((c) => {
            const opt = document.createElement("option");
            opt.value = c.id;
            opt.textContent = c.name;
            select.appendChild(opt);
        });
    } catch (_err) {
        // Non-blocking
    }
}

async function loadCatalog(page) {
    catalogPage = page;
    const grid = document.getElementById("catalogGrid");
    const pagination = document.getElementById("paginationBar");
    while (grid.firstChild) grid.removeChild(grid.firstChild);

    const params = new URLSearchParams({ page: String(page), size: "12", sortDir: "asc" });
    const q = document.getElementById("catalogQuery").value.trim();
    const cat = document.getElementById("catalogCategory").value;
    const diff = document.getElementById("catalogDifficulty").value;
    if (q) params.set("query", q);
    if (cat) params.set("categoryId", cat);
    if (diff) params.set("difficulty", diff);

    try {
        const res = await window.SG_API.get(`/skills?${params.toString()}`);
        const data = res.data || { content: [], page: 0, totalPages: 0, totalElements: 0, last: true };

        if (data.content.length === 0) {
            const empty = document.createElement("div");
            empty.className = "empty-state";
            empty.style.gridColumn = "1 / -1";
            empty.textContent = "No matching skills found.";
            grid.appendChild(empty);
            pagination.hidden = true;
            return;
        }

        data.content.forEach((s) => {
            const card = document.createElement("article");
            card.className = "skill-card";

            const head = document.createElement("div");
            head.className = "skill-card-head";
            const h3 = document.createElement("h3");
            h3.textContent = s.name;
            head.appendChild(h3);

            const diffPill = document.createElement("span");
            diffPill.className = "pill pill-indigo";
            diffPill.textContent = s.difficultyLevel;
            head.appendChild(diffPill);
            card.appendChild(head);

            const catMeta = document.createElement("div");
            catMeta.className = "card-meta";
            catMeta.textContent = `${s.categoryName} · Est. ${s.estimatedLearningHours}h`;
            card.appendChild(catMeta);

            const desc = document.createElement("p");
            desc.textContent = s.description || "No description provided.";
            card.appendChild(desc);

            const actions = document.createElement("div");
            actions.className = "card-actions";

            const detailLink = document.createElement("a");
            detailLink.className = "btn-sm";
            detailLink.href = `/pages/skill-detail.html?skillId=${encodeURIComponent(s.id)}`;
            detailLink.textContent = "Details";
            actions.appendChild(detailLink);

            if (s.addedByCurrentStudent) {
                const badge = document.createElement("span");
                badge.className = "pill pill-green";
                badge.textContent = "Added";
                actions.appendChild(badge);
            } else {
                const addLink = document.createElement("a");
                addLink.className = "btn-sm btn-sm-primary";
                addLink.href = `/pages/skills.html?addSkillId=${encodeURIComponent(s.id)}`;
                addLink.textContent = "Add to My Skills";
                actions.appendChild(addLink);
            }

            card.appendChild(actions);
            grid.appendChild(card);
        });

        pagination.hidden = false;
        document.getElementById("pageInfo").textContent =
            `Page ${data.page + 1} of ${Math.max(1, data.totalPages)} (${data.totalElements} skills)`;
        document.getElementById("prevPageBtn").disabled = data.page === 0;
        document.getElementById("nextPageBtn").disabled = data.last;
    } catch (error) {
        const banner = document.getElementById("catalogMessage");
        banner.textContent = error.message || "Could not load skill catalog.";
        banner.className = "status-banner status-error";
        banner.hidden = false;
    }
}
