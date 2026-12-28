/**
 * Dashboard script: displays real authenticated user info and real skill summary counts.
 */
document.addEventListener("DOMContentLoaded", async () => {
    wireSidebarControls();

    const user = await window.SG_AUTH_GUARD.requireAuthentication();
    if (!user) {
        return;
    }

    setText("headerUserName", user.fullName);
    setText("welcomeUserName", user.fullName);
    setText("headerUserRole", user.role);
    setText("accountEmailText", user.email);
    setText("accountStatusText", user.accountStatus);

    await loadSkillSummary();
});

async function loadSkillSummary() {
    try {
        const res = await window.SG_API.get("/student/skills/summary");
        const d = res && res.data ? res.data : {};
        setText("dashTotalSkills", d.totalSkills ?? 0);
        setText("dashLearningSkills", (d.learningSkills ?? 0) + (d.practicingSkills ?? 0));
        setText("dashConfidentSkills", d.confidentSkills ?? 0);
        setText("dashRevisionSkills", d.needsRevisionSkills ?? 0);
    } catch (_err) {
        // Keep zero fallback display on transient error
    }
}

function wireSidebarControls() {
    const logoutBtn = document.getElementById("logoutBtn");
    if (logoutBtn) {
        logoutBtn.addEventListener("click", () => window.SG_AUTH_GUARD.logout());
    }

    const menuBtn = document.getElementById("mobileMenuBtn");
    const sidebar = document.getElementById("sidebar");
    if (menuBtn && sidebar) {
        menuBtn.addEventListener("click", () => {
            sidebar.classList.toggle("open");
        });
    }
}

function setText(id, value) {
    const el = document.getElementById(id);
    if (el && value !== undefined && value !== null) {
        el.textContent = String(value);
    }
}
