/**
 * Handles login & registration form behavior using safe textContent rendering.
 */
document.addEventListener("DOMContentLoaded", () => {
    wirePasswordToggles();

    const registerForm = document.getElementById("registerForm");
    if (registerForm) {
        registerForm.addEventListener("submit", handleRegister);
    }

    const loginForm = document.getElementById("loginForm");
    if (loginForm) {
        redirectIfValidSession();
        loginForm.addEventListener("submit", handleLogin);
    }
});

function wirePasswordToggles() {
    document.querySelectorAll("[data-toggle-password]").forEach((btn) => {
        btn.addEventListener("click", () => {
            const targetId = btn.getAttribute("data-toggle-password");
            const input = document.getElementById(targetId);
            if (!input) {
                return;
            }
            const show = input.type === "password";
            input.type = show ? "text" : "password";
            btn.textContent = show ? "Hide" : "Show";
            btn.setAttribute("aria-pressed", String(show));
        });
    });
}

function showMessage(elementId, text, type) {
    const el = document.getElementById(elementId);
    if (!el) {
        return;
    }
    el.textContent = text;
    el.className = `alert-box ${type === "success" ? "alert-success" : "alert-error"}`;
    el.hidden = false;
}

function hideMessage(elementId) {
    const el = document.getElementById(elementId);
    if (el) {
        el.hidden = true;
        el.textContent = "";
    }
}

async function redirectIfValidSession() {
    if (!window.SG_API.isAuthenticated()) {
        return;
    }
    try {
        await window.SG_API.get("/auth/me");
        window.location.replace("/pages/dashboard.html");
    } catch (_err) {
        window.SG_API.clearAuth();
    }
}

async function handleRegister(event) {
    event.preventDefault();
    hideMessage("formMessage");

    const fullName = document.getElementById("fullName").value.trim();
    const email = document.getElementById("email").value.trim();
    const password = document.getElementById("password").value;
    const confirmPassword = document.getElementById("confirmPassword").value;
    const submitBtn = document.getElementById("registerBtn");

    if (fullName.length < 2) {
        showMessage("formMessage", "Please enter your full name (at least 2 characters).", "error");
        return;
    }
    if (password !== confirmPassword) {
        showMessage("formMessage", "Password and confirm password do not match.", "error");
        return;
    }

    submitBtn.disabled = true;
    submitBtn.textContent = "Creating account...";

    try {
        await window.SG_API.post("/auth/register", {
            fullName,
            email,
            password,
            confirmPassword
        });
        showMessage("formMessage", "Account created successfully! Redirecting to login...", "success");
        event.target.reset();
        setTimeout(() => {
            window.location.href = "/pages/login.html";
        }, 1200);
    } catch (error) {
        let message = error.message || "Registration failed.";
        if (error.errors) {
            const firstDetail = Object.values(error.errors)[0];
            if (firstDetail) {
                message = `${message}: ${firstDetail}`;
            }
        }
        showMessage("formMessage", message, "error");
    } finally {
        submitBtn.disabled = false;
        submitBtn.textContent = "Create Account";
    }
}

async function handleLogin(event) {
    event.preventDefault();
    hideMessage("formMessage");

    const email = document.getElementById("email").value.trim();
    const password = document.getElementById("password").value;
    const submitBtn = document.getElementById("loginBtn");

    submitBtn.disabled = true;
    submitBtn.textContent = "Signing in...";

    try {
        const response = await window.SG_API.post("/auth/login", { email, password });
        const data = response && response.data ? response.data : null;
        if (!data || !data.accessToken) {
            throw new Error("Unexpected authentication response.");
        }
        window.SG_API.setToken(data.accessToken);
        window.SG_API.setStoredUser(data.user);
        window.location.replace("/pages/dashboard.html");
    } catch (error) {
        showMessage("formMessage", error.message || "Invalid email or password.", "error");
    } finally {
        submitBtn.disabled = false;
        submitBtn.textContent = "Sign In";
    }
}
