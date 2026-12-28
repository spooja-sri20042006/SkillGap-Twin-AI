/**
 * Shared safe DOM & layout helper for Phases 5–26 workspace pages.
 * Zero unsafe innerHTML — uses createElement & textContent exclusively.
 */
window.SG_UI = (function () {
    function wireChrome(activeHref) {
        const logoutBtn = document.getElementById("logoutBtn");
        if (logoutBtn) logoutBtn.addEventListener("click", () => window.SG_AUTH_GUARD.logout());
        const menuBtn = document.getElementById("mobileMenuBtn");
        const sidebar = document.getElementById("sidebar");
        if (menuBtn && sidebar) menuBtn.addEventListener("click", () => sidebar.classList.toggle("open"));

        if (activeHref) {
            document.querySelectorAll(".sidebar-link").forEach((link) => {
                if (link.getAttribute("href") === activeHref) link.classList.add("active");
            });
        }
    }

    function setBanner(id, text, type) {
        const el = document.getElementById(id);
        if (!el) return;
        el.textContent = text;
        el.className = `status-banner ${type === "success" ? "status-success" : "status-error"}`;
        el.hidden = false;
    }

    function clear(el) {
        if (!el) return;
        while (el.firstChild) el.removeChild(el.firstChild);
    }

    function makeTable(headers, rows) {
        const wrap = document.createElement("div");
        wrap.className = "table-wrap";
        const table = document.createElement("table");
        table.className = "sg-table";
        const thead = document.createElement("thead");
        const hr = document.createElement("tr");
        headers.forEach((h) => {
            const th = document.createElement("th");
            th.textContent = h;
            hr.appendChild(th);
        });
        thead.appendChild(hr);
        table.appendChild(thead);

        const tbody = document.createElement("tbody");
        rows.forEach((cells) => {
            const tr = document.createElement("tr");
            cells.forEach((cell) => {
                const td = document.createElement("td");
                if (cell instanceof Node) {
                    td.appendChild(cell);
                } else {
                    td.textContent = cell == null ? "—" : String(cell);
                }
                tr.appendChild(td);
            });
            tbody.appendChild(tr);
        });
        table.appendChild(tbody);
        wrap.appendChild(table);
        return wrap;
    }

    function makeEmpty(msg) {
        const div = document.createElement("div");
        div.className = "empty-state";
        div.textContent = msg;
        return div;
    }

    function makeBadge(text, cls) {
        const span = document.createElement("span");
        span.className = `pill ${cls || "pill-indigo"}`;
        span.textContent = text;
        return span;
    }

    return { wireChrome, setBanner, clear, makeTable, makeEmpty, makeBadge };
})();
