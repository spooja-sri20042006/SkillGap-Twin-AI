/**
 * Profile management & password change script.
 */
document.addEventListener("DOMContentLoaded", async () => {
    wireControls();

    const user = await window.SG_AUTH_GUARD.requireAuthentication();
    if (!user) {
        return;
    }

    setText("headerUserRole", user.role);
    await loadProfile();
});

function wireControls() {
    const logoutBtn = document.getElementById("logoutBtn");
    if (logoutBtn) {
        logoutBtn.addEventListener("click", () => window.SG_AUTH_GUARD.logout());
    }

    const menuBtn = document.getElementById("mobileMenuBtn");
    const sidebar = document.getElementById("sidebar");
    if (menuBtn && sidebar) {
        menuBtn.addEventListener("click", () => sidebar.classList.toggle("open"));
    }

    const profileForm = document.getElementById("profileForm");
    if (profileForm) {
        profileForm.addEventListener("submit", handleProfileUpdate);
    }

    const pwForm = document.getElementById("passwordForm");
    if (pwForm) {
        pwForm.addEventListener("submit", handleChangePassword);
    }
}

async function loadProfile() {
    try {
        const response = await window.SG_API.get("/users/me/profile");
        const p = response && response.data ? response.data : null;
        if (!p) {
            return;
        }
        setValue("fullName", p.fullName);
        setValue("email", p.email);
        setValue("collegeName", p.collegeName);
        setValue("degree", p.degree);
        setValue("department", p.department);
        setValue("graduationYear", p.graduationYear);
        setValue("currentSemester", p.currentSemester);
        setValue("careerGoal", p.careerGoal);
        setValue("weeklyLearningHours", p.weeklyLearningHours);
    } catch (error) {
        showBanner("profileMessage", error.message || "Could not load profile.", "error");
    }
}

async function handleProfileUpdate(event) {
    event.preventDefault();
    const saveBtn = document.getElementById("saveProfileBtn");
    saveBtn.disabled = true;
    saveBtn.textContent = "Saving...";

    const payload = {
        fullName: getTrimmed("fullName"),
        collegeName: getTrimmedOrNull("collegeName"),
        degree: getTrimmedOrNull("degree"),
        department: getTrimmedOrNull("department"),
        graduationYear: getIntOrNull("graduationYear"),
        currentSemester: getIntOrNull("currentSemester"),
        careerGoal: getTrimmedOrNull("careerGoal"),
        weeklyLearningHours: getNumberOrNull("weeklyLearningHours")
    };

    try {
        const response = await window.SG_API.put("/users/me/profile", payload);
        if (response && response.data) {
            const stored = window.SG_API.getStoredUser() || {};
            stored.fullName = response.data.fullName;
            window.SG_API.setStoredUser(stored);
        }
        showBanner("profileMessage", "Profile updated successfully.", "success");
    } catch (error) {
        showBanner("profileMessage", formatError(error), "error");
    } finally {
        saveBtn.disabled = false;
        saveBtn.textContent = "Save Profile Changes";
    }
}

async function handleChangePassword(event) {
    event.preventDefault();
    const currentPassword = document.getElementById("currentPassword").value;
    const newPassword = document.getElementById("newPassword").value;
    const confirmNewPassword = document.getElementById("confirmNewPassword").value;
    const btn = document.getElementById("changePasswordBtn");

    if (newPassword !== confirmNewPassword) {
        showBanner("passwordMessage", "New password and confirmation do not match.", "error");
        return;
    }

    btn.disabled = true;
    btn.textContent = "Updating...";

    try {
        await window.SG_API.post("/users/me/change-password", {
            currentPassword,
            newPassword,
            confirmNewPassword
        });
        event.target.reset();
        showBanner("passwordMessage", "Password changed! Redirecting to login...", "success");
        setTimeout(() => {
            window.SG_AUTH_GUARD.logout();
        }, 1200);
    } catch (error) {
        showBanner("passwordMessage", formatError(error), "error");
    } finally {
        btn.disabled = false;
        btn.textContent = "Change Password";
    }
}

function formatError(error) {
    if (error && error.errors) {
        const first = Object.values(error.errors)[0];
        if (first) {
            return `${error.message}: ${first}`;
        }
    }
    return (error && error.message) || "Operation failed.";
}

function showBanner(id, text, type) {
    const el = document.getElementById(id);
    if (!el) {
        return;
    }
    el.textContent = text;
    el.className = `status-banner ${type === "success" ? "status-success" : "status-error"}`;
    el.hidden = false;
}

function setText(id, val) {
    const el = document.getElementById(id);
    if (el && val != null) {
        el.textContent = String(val);
    }
}

function setValue(id, val) {
    const el = document.getElementById(id);
    if (el) {
        el.value = val != null ? String(val) : "";
    }
}

function getTrimmed(id) {
    const el = document.getElementById(id);
    return el ? el.value.trim() : "";
}

function getTrimmedOrNull(id) {
    const val = getTrimmed(id);
    return val === "" ? null : val;
}

function getIntOrNull(id) {
    const val = getTrimmed(id);
    return val === "" ? null : parseInt(val, 10);
}

function getNumberOrNull(id) {
    const val = getTrimmed(id);
    return val === "" ? null : Number(val);
}
