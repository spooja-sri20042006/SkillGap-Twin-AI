/**
 * Landing page live health status loader.
 * Uses safe DOM textContent rendering (no unsafe innerHTML).
 */
document.addEventListener("DOMContentLoaded", () => {
    const refreshBtn = document.getElementById("refreshHealthBtn");
    if (refreshBtn) {
        refreshBtn.addEventListener("click", loadHealthStatus);
    }
    loadHealthStatus();
});

async function loadHealthStatus() {
    const appEl = document.getElementById("healthAppStatus");
    const dbEl = document.getElementById("healthDbStatus");
    const aiEl = document.getElementById("healthAiMode");
    const verEl = document.getElementById("healthVersion");
    const msgEl = document.getElementById("healthMessage");

    if (!appEl || !dbEl || !aiEl || !verEl || !msgEl) {
        return;
    }

    appEl.textContent = "Checking...";
    dbEl.textContent = "Checking...";
    appEl.className = "sg-metric-value";
    dbEl.className = "sg-metric-value";
    msgEl.textContent = "";

    try {
        const response = await window.SG_API.get("/health");
        const data = response && response.data ? response.data : null;
        if (!data) {
            throw new Error("Unexpected health response format.");
        }

        appEl.textContent = data.status || "UNKNOWN";
        appEl.classList.add(data.status === "UP" ? "status-up" : "status-down");

        dbEl.textContent = data.databaseStatus || "UNKNOWN";
        dbEl.classList.add(data.databaseStatus === "UP" ? "status-up" : "status-down");

        aiEl.textContent = data.aiEngineMode || "DETERMINISTIC";
        verEl.textContent = data.version || "—";

        msgEl.textContent = data.databaseStatus === "UP"
            ? "Application and MySQL database are reachable."
            : "Application is running, but MySQL database is currently unreachable. Configure DB_* environment variables or start MySQL.";
    } catch (error) {
        appEl.textContent = "UNAVAILABLE";
        appEl.classList.add("status-down");
        dbEl.textContent = "UNKNOWN";
        aiEl.textContent = "—";
        verEl.textContent = "—";
        msgEl.textContent = `Could not reach /api/health: ${error.message}`;
    }
}
