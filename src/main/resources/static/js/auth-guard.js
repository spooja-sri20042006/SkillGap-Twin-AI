/**
 * Frontend authentication guard (UX convenience only).
 * Actual security is always enforced by Spring Security on backend /api/** endpoints.
 */
window.SG_AUTH_GUARD = (function () {
    async function requireAuthentication() {
        if (!window.SG_API.isAuthenticated()) {
            window.location.replace("/pages/login.html");
            return null;
        }

        try {
            const response = await window.SG_API.get("/auth/me");
            const user = response && response.data ? response.data : null;
            if (!user) {
                throw new Error("Invalid session response");
            }
            window.SG_API.setStoredUser(user);
            return user;
        } catch (_error) {
            window.SG_API.clearAuth();
            window.location.replace("/pages/login.html");
            return null;
        }
    }

    function logout() {
        window.SG_API.clearAuth();
        window.location.replace("/pages/login.html");
    }

    return { requireAuthentication, logout };
})();
