document.addEventListener("DOMContentLoaded", async () => {
    window.SG_UI.wireChrome("/pages/career-tools.html");
    const user = await window.SG_AUTH_GUARD.requireAuthentication();
    if (!user) return;
    document.getElementById("headerUserRole").textContent = user.role;
    document.getElementById("submitInterviewBtn").addEventListener("click", submitInterview);
    document.getElementById("analyzeResumeBtn").addEventListener("click", analyzeResume);
    document.getElementById("matchJdBtn").addEventListener("click", matchJd);
    await Promise.all([loadAssessments(), loadInterviewQuestions()]);
});

async function loadAssessments() {
    const box = document.getElementById("assessmentList");
    window.SG_UI.clear(box);
    try {
        const res = await window.SG_API.get("/student/assessments");
        const list = res.data || [];
        if (!list.length) {
            box.appendChild(window.SG_UI.makeEmpty("No seeded assessment questions available yet."));
            return;
        }
        const rows = list.map((a) => {
            const btn = document.createElement("button");
            btn.type = "button";
            btn.className = "btn-sm btn-sm-primary";
            btn.textContent = "Start Quiz";
            btn.addEventListener("click", () => startQuiz(a.skillId));
            return [a.skillName, a.categoryName, `${a.questionCount} questions`, btn];
        });
        box.appendChild(window.SG_UI.makeTable(["Skill", "Category", "Questions", "Action"], rows));
    } catch (err) {
        window.SG_UI.setBanner("toolsMessage", err.message, "error");
    }
}

async function startQuiz(skillId) {
    const quizBox = document.getElementById("quizBox");
    window.SG_UI.clear(quizBox);
    try {
        const res = await window.SG_API.post(`/student/assessments/${skillId}/start`, {});
        const d = res.data;
        const form = document.createElement("form");
        d.questions.forEach((q, idx) => {
            const wrap = document.createElement("div");
            wrap.style.marginBottom = "1rem";
            const p = document.createElement("strong");
            p.textContent = `${idx + 1}. ${q.questionText}`;
            wrap.appendChild(p);

            [["A", q.optionA], ["B", q.optionB], ["C", q.optionC], ["D", q.optionD]].forEach(([key, text]) => {
                const label = document.createElement("label");
                label.style.display = "block";
                const radio = document.createElement("input");
                radio.type = "radio";
                radio.name = String(q.questionId);
                radio.value = key;
                label.appendChild(radio);
                label.appendChild(document.createTextNode(` ${key}) ${text}`));
                wrap.appendChild(label);
            });
            form.appendChild(wrap);
        });
        const submit = document.createElement("button");
        submit.type = "submit";
        submit.className = "primary-btn";
        submit.textContent = "Submit Answers";
        form.appendChild(submit);

        form.addEventListener("submit", async (e) => {
            e.preventDefault();
            try {
                const answers = {};
                new FormData(form).forEach((val, key) => { answers[key] = String(val); });
                const submitted = await window.SG_API.post(`/student/assessments/${d.attemptId}/submit`, answers);
                const r = submitted.data;
                window.SG_UI.setBanner("toolsMessage",
                    `Quiz evaluated: ${r.correctCount}/${r.totalQuestions} (${r.scorePercentage}%).`, "success");
                quizBox.hidden = true;
            } catch (err) {
                window.SG_UI.setBanner("toolsMessage", err.message || "Failed to submit quiz.", "error");
            }
        });

        quizBox.appendChild(form);
        quizBox.hidden = false;
    } catch (err) {
        window.SG_UI.setBanner("toolsMessage", err.message, "error");
    }
}

async function loadInterviewQuestions() {
    const select = document.getElementById("interviewQuestionSelect");
    window.SG_UI.clear(select);
    const res = await window.SG_API.get("/student/interviews/questions");
    (res.data || []).forEach((q) => {
        const opt = document.createElement("option");
        opt.value = q.id;
        opt.textContent = `[${q.skillName}] ${q.questionText}`;
        select.appendChild(opt);
    });
}

async function submitInterview() {
    const questionId = document.getElementById("interviewQuestionSelect").value;
    const answerText = document.getElementById("interviewAnswer").value.trim();
    try {
        const res = await window.SG_API.post("/student/interviews/attempts", { questionId, answerText });
        const d = res.data;
        document.getElementById("interviewFeedback").textContent =
            `Rubric Score: ${d.rubricScore}% — ${d.feedback} (${d.disclaimer})`;
    } catch (err) {
        window.SG_UI.setBanner("toolsMessage", err.message, "error");
    }
}

async function analyzeResume() {
    const resumeText = document.getElementById("resumeText").value.trim();
    try {
        const res = await window.SG_API.post("/student/resume/analyze", { resumeText });
        const d = res.data;
        document.getElementById("resumeResult").textContent =
            `Matched: ${(d.matchedSkills || []).join(", ") || "None"} | Missing Role Skills: ${(d.missingRoleSkills || []).join(", ") || "None"} — ${d.disclaimer}`;
    } catch (err) {
        window.SG_UI.setBanner("toolsMessage", err.message, "error");
    }
}

async function matchJd() {
    const jobDescription = document.getElementById("jdText").value.trim();
    try {
        const res = await window.SG_API.post("/student/job-match/analyze", { jobDescription });
        const d = res.data;
        document.getElementById("jdResult").textContent =
            `Match: ${d.matchPercentage}% | Matched: ${(d.matchedSkills || []).join(", ") || "None"} | Missing: ${(d.missingSkills || []).join(", ") || "None"}`;
    } catch (err) {
        window.SG_UI.setBanner("toolsMessage", err.message, "error");
    }
}
