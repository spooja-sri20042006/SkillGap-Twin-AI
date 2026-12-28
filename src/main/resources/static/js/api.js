/**
 * Centralized Fetch API client & token storage helpers for SkillGap Twin AI.
 *
 * SECURITY NOTE: Storing JWTs in localStorage is used here for educational
 * simplicity in a stateless single-origin project. It is vulnerable to XSS;
 * production systems should prefer HttpOnly SameSite cookies + CSRF tokens.
 */
window.SG_API = (function () {
    const API_BASE = "/api";
    const TOKEN_KEY = "sg_access_token";
    const USER_KEY = "sg_user";

    function getToken() {
        return localStorage.getItem(TOKEN_KEY);
    }

    function setToken(token) {
        if (token) {
            localStorage.setItem(TOKEN_KEY, token);
        }
    }

    function getStoredUser() {
        try {
            const raw = localStorage.getItem(USER_KEY);
            return raw ? JSON.parse(raw) : null;
        } catch (_err) {
            return null;
        }
    }

    function setStoredUser(user) {
        if (user) {
            localStorage.setItem(USER_KEY, JSON.stringify({
                id: user.id,
                fullName: user.fullName,
                email: user.email,
                role: user.role
            }));
        }
    }

    function clearAuth() {
        localStorage.removeItem(TOKEN_KEY);
        localStorage.removeItem(USER_KEY);
    }

    function isAuthenticated() {
        return Boolean(getToken());
    }

    async function request(path, options = {}) {
        const headers = Object.assign(
            { "Content-Type": "application/json" },
            options.headers || {}
        );

        const token = getToken();
        if (token && !headers.Authorization) {
            headers.Authorization = `Bearer ${token}`;
        }

        const response = await fetch(`${API_BASE}${path}`, {
            ...options,
            headers
        });

        let payload = null;
        try {
            payload = await response.json();
        } catch (_err) {
            payload = null;
        }

        if (!response.ok) {
            const message = payload && payload.message
                ? payload.message
                : `Request failed with status ${response.status}`;
            const error = new Error(message);
            error.status = response.status;
            error.errors = payload && payload.errors ? payload.errors : null;
            throw error;
        }

        return payload;
    }

    return {
        getToken,
        setToken,
        getStoredUser,
        setStoredUser,
        clearAuth,
        isAuthenticated,
        request,
        get: (path) => request(path, { method: "GET" }),
        post: (path, body) => request(path, { method: "POST", body: JSON.stringify(body) }),
        put: (path, body) => request(path, { method: "PUT", body: JSON.stringify(body) }),
        del: (path) => request(path, { method: "DELETE" })
    };
})();
