// ==========================================
// QUEUELESS - UNIFIED FRONTEND APPLICATION
// ==========================================

const API_HOST = "http://localhost:8081";
const USERS_API_URL = `${API_HOST}/api/users`;
const ORGANIZATIONS_API_URL = `${API_HOST}/api/organizations`;
const HOSPITALS_API_URL = `${API_HOST}/api/hospitals`;
const APPOINTMENTS_API_URL = `${API_HOST}/api/appointments`;

// Footer year
const yearElement = document.getElementById("currentYear");
if (yearElement) {
    yearElement.textContent = new Date().getFullYear();
}

// ==========================================
// SHARED UTILITIES
// ==========================================

function togglePassword(inputId, button) {
    const passwordInput = document.getElementById(inputId);
    if (!passwordInput) return;

    if (passwordInput.type === "password") {
        passwordInput.type = "text";
        button.textContent = "Hide";
    } else {
        passwordInput.type = "password";
        button.textContent = "Show";
    }
}

function setFeedback(el, text, type) {
    if (!el) return;
    el.textContent = text;
    el.className = `auth-feedback is-${type}`;
}

function isValidEmail(email) {
    return /^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\.[a-zA-Z]{2,}$/.test(email);
}

function orgTypeMeta(type) {
    switch ((type || "HOSPITAL").toUpperCase()) {
        case "CLINIC":
            return { icon: "🩺", label: "Clinic" };
        case "BANK":
            return { icon: "🏦", label: "Bank" };
        case "GOVERNMENT":
            return { icon: "🏛️", label: "Government" };
        case "SERVICE_CENTRE":
            return { icon: "🏢", label: "Service Hub" };
        default:
            return { icon: "🏥", label: "Hospital" };
    }
}

function loadBadgeClass(loadLevel) {
    const level = (loadLevel || "LOW").toUpperCase();
    if (level === "PEAK" || level === "HIGH") return "load-high";
    if (level === "MODERATE") return "load-moderate";
    return "load-low";
}

function formatTrendLabel(trend) {
    switch ((trend || "STEADY").toUpperCase()) {
        case "SPEEDING_UP":
            return "↓ Speeding up";
        case "HIGH_DEMAND":
            return "↑ High demand";
        default:
            return "● Steady pace";
    }
}

function getLocalTodayString() {
    const today = new Date();
    return (
        today.getFullYear() + "-" +
        String(today.getMonth() + 1).padStart(2, "0") + "-" +
        String(today.getDate()).padStart(2, "0")
    );
}

// ==========================================
// 1. REGISTRATION PAGE
// ==========================================

const registerForm = document.getElementById("registerForm");

if (registerForm) {
    const passwordInput = document.getElementById("password");
    const confirmInput = document.getElementById("confirmPassword");
    const messageEl = document.getElementById("registerMessage");
    const submitBtn = document.getElementById("registerSubmitBtn");

    registerForm.addEventListener("submit", async function(event) {
        event.preventDefault();

        const fullName = document.getElementById("fullName").value.trim();
        const email = document.getElementById("email").value.trim().toLowerCase();
        const phone = document.getElementById("phone").value.trim();
        const password = passwordInput.value;
        const confirmPassword = confirmInput ? confirmInput.value : password;
        const termsCheckbox = document.getElementById("terms");

        if (fullName.length < 2) {
            setFeedback(messageEl, "Please enter your full name (at least 2 characters).", "error");
            return;
        }
        if (!isValidEmail(email)) {
            setFeedback(messageEl, "Please enter a valid email address (e.g. name@example.com).", "error");
            return;
        }
        if (!/^[0-9+\-\s]{10,15}$/.test(phone)) {
            setFeedback(messageEl, "Please enter a valid 10-digit phone number.", "error");
            return;
        }
        if (password.length < 8) {
            setFeedback(messageEl, "Password must be at least 8 characters long.", "error");
            return;
        }
        if (password !== confirmPassword) {
            setFeedback(messageEl, "Password and Confirm Password do not match.", "error");
            return;
        }
        if (termsCheckbox && !termsCheckbox.checked) {
            setFeedback(messageEl, "Please agree to the Terms & Privacy Policy.", "error");
            return;
        }

        setFeedback(messageEl, "Creating your QueueLess account...", "info");
        if (submitBtn) submitBtn.disabled = true;

        try {
            const response = await fetch(`${USERS_API_URL}/register`, {
                method: "POST",
                headers: { "Content-Type": "application/json" },
                body: JSON.stringify({ fullName, email, phone, password })
            });

            const result = await response.json().catch(() => ({}));

            if (response.ok) {
                setFeedback(
                    messageEl,
                    result.message || "Registration successful! Redirecting to login...",
                    "success"
                );
                localStorage.setItem("queuelessRememberedEmail", email);
                registerForm.reset();
                setTimeout(() => {
                    window.location.href = "login.html";
                }, 1200);
            } else {
                setFeedback(messageEl, result.message || "Registration failed.", "error");
            }
        } catch (error) {
            setFeedback(messageEl, "Unable to connect to backend server (port 8081).", "error");
            console.error("Registration error:", error);
        } finally {
            if (submitBtn) submitBtn.disabled = false;
        }
    });
}

// ==========================================
// 2. LOGIN PAGE
// ==========================================

const loginForm = document.getElementById("loginForm");

if (loginForm) {
    const emailInput = document.getElementById("loginEmail");
    const passwordInput = document.getElementById("loginPassword");
    const rememberCheckbox = document.getElementById("rememberEmail");
    const messageEl = document.getElementById("loginMessage");
    const submitBtn = document.getElementById("loginSubmitBtn");

    const savedEmail = localStorage.getItem("queuelessRememberedEmail");
    if (savedEmail && emailInput) {
        emailInput.value = savedEmail;
        if (rememberCheckbox) rememberCheckbox.checked = true;
    }

    loginForm.addEventListener("submit", async function(event) {
        event.preventDefault();

        const email = emailInput.value.trim().toLowerCase();
        const password = passwordInput.value;

        if (!isValidEmail(email)) {
            setFeedback(messageEl, "Please enter a valid email address.", "error");
            return;
        }
        if (!password) {
            setFeedback(messageEl, "Please enter your password.", "error");
            return;
        }

        setFeedback(messageEl, "Verifying credentials...", "info");
        if (submitBtn) submitBtn.disabled = true;

        try {
            const response = await fetch(`${USERS_API_URL}/login`, {
                method: "POST",
                headers: { "Content-Type": "application/json" },
                body: JSON.stringify({ email, password })
            });

            const result = await response.json().catch(() => ({}));

            if (response.ok) {
                if (rememberCheckbox && rememberCheckbox.checked) {
                    localStorage.setItem("queuelessRememberedEmail", email);
                } else {
                    localStorage.removeItem("queuelessRememberedEmail");
                }

                sessionStorage.setItem("userId", result.userId);
                sessionStorage.setItem("fullName", result.fullName || "User");
                sessionStorage.setItem("email", result.email || email);

                setFeedback(messageEl, "Login successful! Opening dashboard...", "success");
                setTimeout(() => {
                    window.location.href = "dashboard.html";
                }, 700);
            } else {
                setFeedback(messageEl, result.message || "Invalid email or password.", "error");
            }
        } catch (error) {
            setFeedback(messageEl, "Unable to connect to backend server (port 8081).", "error");
            console.error("Login error:", error);
        } finally {
            if (submitBtn) submitBtn.disabled = false;
        }
    });
}

// ==========================================
// 3. DASHBOARD CONTROLLER
// ==========================================

const isDashboardPage = Boolean(document.getElementById("logoutButton"));

if (isDashboardPage) {
    const userId = sessionStorage.getItem("userId");
    const fullName = sessionStorage.getItem("fullName") || "User";
    const email = sessionStorage.getItem("email") || "";

    if (!userId) {
        window.location.href = "login.html";
    } else {
        const welcomeEl = document.getElementById("welcomeMessage");
        const profileNameEl = document.getElementById("profileName");
        const profileEmailEl = document.getElementById("profileEmail");
        const profileInitialEl = document.getElementById("profileInitial");

        if (welcomeEl) welcomeEl.textContent = `Welcome, ${fullName}!`;
        if (profileNameEl) profileNameEl.textContent = fullName;
        if (profileEmailEl) profileEmailEl.textContent = email;
        if (profileInitialEl) profileInitialEl.textContent = fullName.charAt(0).toUpperCase();
    }

    document.getElementById("logoutButton").addEventListener("click", function() {
        sessionStorage.clear();
        window.location.href = "login.html";
    });

    // Dashboard State
    let allOrganizations = [];
    let selectedCategory = "ALL";
    let userAppointments = [];
    let appointmentFilter = "ALL";
    let selectedLiveAppointmentId = sessionStorage.getItem("appointmentId")
        ? Number(sessionStorage.getItem("appointmentId"))
        : null;
    let currentOrg = null;
    let currentDept = null;
    let livePollTimer = null;

    // Elements
    const hospitalGrid = document.getElementById("hospitalGrid");
    const hospitalSearch = document.getElementById("hospitalSearch");
    const searchButton = document.getElementById("searchButton");
    const noHospitalMessage = document.getElementById("noHospitalMessage");
    const findHospitalSection = document.getElementById("find-hospital");
    const departmentSection = document.getElementById("departmentSection");
    const departmentGrid = document.getElementById("departmentGrid");
    const appointmentSection = document.getElementById("appointmentSection");
    const bookingSuccessSection = document.getElementById("bookingSuccessSection");
    const appointmentDateInput = document.getElementById("appointmentDate");
    const appointmentForm = document.getElementById("appointmentForm");
    const myAppointmentsList = document.getElementById("myAppointmentsList");
    const liveQueueContainer = document.getElementById("liveQueueContainer");
    const activeTokenSelectorWrap = document.getElementById("activeTokenSelectorWrap");
    const activeTokenSelector = document.getElementById("activeTokenSelector");
    const aiSyncTimeEl = document.getElementById("aiSyncTime");

    // Sidebar active state
    document.querySelectorAll(".sidebar-nav a").forEach((link) => {
        link.addEventListener("click", function() {
            document.querySelectorAll(".sidebar-nav a").forEach((a) => a.classList.remove("active"));
            this.classList.add("active");
        });
    });

    // Category pill filtering
    document.querySelectorAll("#categoryPills .category-pill").forEach((pill) => {
        pill.addEventListener("click", function() {
            document.querySelectorAll("#categoryPills .category-pill").forEach((p) => p.classList.remove("active"));
            this.classList.add("active");
            selectedCategory = this.dataset.type || "ALL";
            filterAndRenderOrganizations();
        });
    });

    // Appointment history filter pills
    document.querySelectorAll("#appointmentFilterPills .category-pill").forEach((pill) => {
        pill.addEventListener("click", function() {
            document.querySelectorAll("#appointmentFilterPills .category-pill").forEach((p) => p.classList.remove("active"));
            this.classList.add("active");
            appointmentFilter = this.dataset.filter || "ALL";
            renderMyAppointments();
        });
    });

    if (searchButton && hospitalSearch) {
        searchButton.addEventListener("click", filterAndRenderOrganizations);
        hospitalSearch.addEventListener("input", filterAndRenderOrganizations);
    }

    document.getElementById("backToHospitals").addEventListener("click", function() {
        departmentSection.hidden = true;
        appointmentSection.hidden = true;
        bookingSuccessSection.hidden = true;
        findHospitalSection.hidden = false;
    });

    document.getElementById("backToDepartments").addEventListener("click", function() {
        appointmentSection.hidden = true;
        departmentSection.hidden = false;
    });

    document.getElementById("jumpToLiveQueueBtn").addEventListener("click", function() {
        bookingSuccessSection.hidden = true;
        findHospitalSection.hidden = false;
        document.getElementById("queue-status").scrollIntoView({ behavior: "smooth" });
    });

    document.getElementById("bookAnotherBtn").addEventListener("click", function() {
        bookingSuccessSection.hidden = true;
        findHospitalSection.hidden = false;
        findHospitalSection.scrollIntoView({ behavior: "smooth" });
    });

    if (activeTokenSelector) {
        activeTokenSelector.addEventListener("change", function() {
            selectedLiveAppointmentId = Number(this.value);
            renderLiveQueueSection();
        });
    }

    // ==========================================
    // LOAD ORGANIZATIONS
    // ==========================================

    async function loadOrganizations() {
        if (!hospitalGrid) return;
        hospitalGrid.innerHTML = "<p>Loading organizations and AI wait estimates...</p>";

        try {
            const response = await fetch(ORGANIZATIONS_API_URL);
            if (!response.ok) throw new Error("Unable to fetch organizations.");
            allOrganizations = await response.json();
            filterAndRenderOrganizations();
        } catch (error) {
            hospitalGrid.innerHTML =
                "<p class='empty-message'>Unable to connect to backend server. Ensure Spring Boot is running on port 8081.</p>";
            console.error("Organizations fetch error:", error);
        }
    }

    function filterAndRenderOrganizations() {
        const kw = (hospitalSearch ? hospitalSearch.value : "").toLowerCase().trim();

        const filtered = allOrganizations.filter((org) => {
            const typeMatches = selectedCategory === "ALL" ||
                (org.organizationType || "HOSPITAL").toUpperCase() === selectedCategory;

            if (!typeMatches) return false;
            if (!kw) return true;

            return (
                (org.name || "").toLowerCase().includes(kw) ||
                (org.address || "").toLowerCase().includes(kw) ||
                (org.city || "").toLowerCase().includes(kw) ||
                (org.description || "").toLowerCase().includes(kw) ||
                (org.organizationType || "").toLowerCase().includes(kw)
            );
        });

        renderOrganizations(filtered);
    }

    function renderOrganizations(list) {
        hospitalGrid.innerHTML = "";

        if (!list || list.length === 0) {
            noHospitalMessage.hidden = false;
            return;
        }
        noHospitalMessage.hidden = true;

        list.forEach((org) => {
            const meta = orgTypeMeta(org.organizationType);
            const card = document.createElement("div");
            card.className = "hospital-card";

            card.innerHTML = `
                <div class="card-header-flex">
                    <span class="org-type-badge">${meta.icon} ${meta.label}</span>
                    <span class="load-badge ${loadBadgeClass(org.loadLevel)}">${org.loadLevel || "LOW"} LOAD</span>
                </div>
                <h3>${escapeHtml(org.name)}</h3>
                <p>${escapeHtml(org.description || "Smart digital queue service")}</p>
                <p>📍 ${escapeHtml(org.address || "")}${org.city ? ", " + escapeHtml(org.city) : ""}</p>
                <p>🕒 ${escapeHtml(org.openingHours || "09:00 AM - 06:00 PM")} • ☎ ${escapeHtml(org.contactNumber || "N/A")}</p>
                <div class="card-metrics-strip">
                    <div class="card-metric-item">
                        <small>In Queue Now</small>
                        <strong>${org.liveQueueCount ?? 0} people</strong>
                    </div>
                    <div class="card-metric-item">
                        <small>AI Avg Wait</small>
                        <strong>~${org.aiEstimatedWaitMinutes ?? 5} min</strong>
                    </div>
                </div>
            `;

            const selectBtn = document.createElement("button");
            selectBtn.type = "button";
            selectBtn.className = "card-action-btn";
            selectBtn.textContent = "View Counters & AI Wait →";
            selectBtn.addEventListener("click", () => selectOrganization(org));

            card.appendChild(selectBtn);
            hospitalGrid.appendChild(card);
        });
    }

    // ==========================================
    // LOAD DEPARTMENTS FOR SELECTED ORGANIZATION
    // ==========================================

    async function selectOrganization(org) {
        currentOrg = org;
        sessionStorage.setItem("selectedHospitalId", org.id);
        sessionStorage.setItem("selectedHospitalName", org.name);

        const meta = orgTypeMeta(org.organizationType);
        document.getElementById("selectedHospitalTitle").textContent =
            `${meta.icon} ${org.name} — Service Counters`;
        document.getElementById("selectedHospitalSubtitle").textContent =
            `${org.address || ""} • Open ${org.openingHours || ""}`;

        findHospitalSection.hidden = true;
        appointmentSection.hidden = true;
        bookingSuccessSection.hidden = true;
        departmentSection.hidden = false;
        departmentGrid.innerHTML = "<p>Loading live counter queues and AI estimates...</p>";
        departmentSection.scrollIntoView({ behavior: "smooth" });

        try {
            const response = await fetch(`${HOSPITALS_API_URL}/${org.id}/departments`);
            if (!response.ok) throw new Error("Unable to load departments.");
            const departments = await response.json();

            departmentGrid.innerHTML = "";
            if (!departments || departments.length === 0) {
                departmentGrid.innerHTML = "<p>No active service counters available.</p>";
                return;
            }

            departments.forEach((dept) => {
                const card = document.createElement("div");
                card.className = "hospital-card";

                card.innerHTML = `
                    <div class="card-header-flex">
                        <span class="org-type-badge">${dept.activeCounters || 2} Counters</span>
                        <span class="load-badge ${loadBadgeClass(dept.loadLevel)}">${dept.loadLevel || "LOW"}</span>
                    </div>
                    <h3>${escapeHtml(dept.departmentName)}</h3>
                    <p>${escapeHtml(dept.description || "Counter queue service")}</p>
                    <div class="card-metrics-strip">
                        <div class="card-metric-item">
                            <small>Waiting / Serving</small>
                            <strong>${dept.currentWaitingCount ?? 0} ahead • #${dept.currentServingToken ?? 0}</strong>
                        </div>
                        <div class="card-metric-item">
                            <small>AI Est. Wait</small>
                            <strong>~${dept.aiEstimatedWaitMinutes ?? 5} min</strong>
                        </div>
                    </div>
                    <div class="ai-reason-note">🤖 ${escapeHtml(dept.aiReason || "Dynamic AI calculation")}</div>
                `;

                const btn = document.createElement("button");
                btn.type = "button";
                btn.className = "card-action-btn";
                btn.textContent = "Select & Check Hourly Forecast →";
                btn.addEventListener("click", () => openBookingForDepartment(org, dept));

                card.appendChild(btn);
                departmentGrid.appendChild(card);
            });
        } catch (error) {
            departmentGrid.innerHTML = "<p class='empty-message'>Failed to load departments.</p>";
            console.error("Department loading error:", error);
        }
    }

    // ==========================================
    // BOOKING + AI 6-HOUR FORECAST
    // ==========================================

    async function openBookingForDepartment(org, dept) {
        currentDept = dept;
        sessionStorage.setItem("selectedDepartmentId", dept.id);
        sessionStorage.setItem("selectedDepartmentName", dept.departmentName);

        document.getElementById("bookingDepartmentName").textContent =
            `Book Token: ${dept.departmentName}`;
        document.getElementById("bookingOrgName").textContent =
            `${org.name} • ${dept.activeCounters || 2} active counters • ~${dept.avgServiceMinutes || 10} min avg/visit`;
        document.getElementById("bookingAiSummary").textContent =
            `🤖 Current AI Estimate: ~${dept.aiEstimatedWaitMinutes} min (${dept.currentWaitingCount} in queue) — ${dept.aiReason}`;

        const todayStr = getLocalTodayString();
        appointmentDateInput.min = todayStr;
        if (!appointmentDateInput.value || appointmentDateInput.value < todayStr) {
            appointmentDateInput.value = todayStr;
        }

        document.getElementById("appointmentMessage").textContent = "";

        departmentSection.hidden = true;
        appointmentSection.hidden = false;
        appointmentSection.scrollIntoView({ behavior: "smooth" });

        loadHourlyForecast(org.id, dept.id, appointmentDateInput.value);
    }

    appointmentDateInput.addEventListener("change", function() {
        if (currentOrg && currentDept && this.value) {
            loadHourlyForecast(currentOrg.id, currentDept.id, this.value);
        }
    });

    async function loadHourlyForecast(orgId, deptId, dateStr) {
        const barsEl = document.getElementById("forecastBars");
        const bestLabel = document.getElementById("forecastBestLabel");
        barsEl.innerHTML = "<p style='font-size:13px;color:#64748b;'>Calculating hourly AI forecast...</p>";

        try {
            const response = await fetch(
                `${HOSPITALS_API_URL}/${orgId}/departments/${deptId}/forecast?date=${encodeURIComponent(dateStr)}`
            );
            if (!response.ok) throw new Error("Unable to load AI forecast.");
            const slots = await response.json();

            if (!slots || slots.length === 0) {
                barsEl.innerHTML = "<p>No forecast slots available.</p>";
                return;
            }

            const maxWait = Math.max(20, ...slots.map((s) => s.predictedWaitMinutes));
            const bestSlot = slots.find((s) => s.recommendation === "Best Time") || slots[0];
            bestLabel.textContent = `Best: ${bestSlot.hourLabel} (~${bestSlot.predictedWaitMinutes}m)`;

            barsEl.innerHTML = "";
            slots.forEach((slot) => {
                const heightPct = Math.max(15, Math.round((slot.predictedWaitMinutes / maxWait) * 100));
                const isBest = slot.recommendation === "Best Time";
                const isPeak = slot.recommendation === "Peak Rush";

                const col = document.createElement("div");
                col.className = "forecast-col";
                col.innerHTML = `
                    <span class="forecast-val">${slot.predictedWaitMinutes}m</span>
                    <div class="forecast-bar ${isBest ? "is-best" : (isPeak ? "is-peak" : "")}" style="height:${heightPct}%"></div>
                    <span class="forecast-hour">${escapeHtml(slot.hourLabel)}</span>
                    <span class="forecast-tag">${isBest ? "★ Best" : (isPeak ? "Busy" : "")}</span>
                `;
                barsEl.appendChild(col);
            });
        } catch (error) {
            barsEl.innerHTML = "<p style='font-size:13px;color:#64748b;'>Forecast unavailable.</p>";
            console.error("Forecast error:", error);
        }
    }

    appointmentForm.addEventListener("submit", async function(event) {
        event.preventDefault();

        const deptId = sessionStorage.getItem("selectedDepartmentId");
        const appointmentDate = appointmentDateInput.value;
        const msgEl = document.getElementById("appointmentMessage");
        const bookBtn = document.getElementById("bookAppointmentButton");

        if (!userId || !deptId || !appointmentDate) {
            setFeedback(msgEl, "Please select a valid service counter and date.", "error");
            return;
        }

        setFeedback(msgEl, "Generating your digital token and calculating AI wait...", "info");
        bookBtn.disabled = true;

        try {
            const response = await fetch(`${APPOINTMENTS_API_URL}/book`, {
                method: "POST",
                headers: { "Content-Type": "application/json" },
                body: JSON.stringify({
                    userId: Number(userId),
                    departmentId: Number(deptId),
                    appointmentDate
                })
            });

            const result = await response.json().catch(() => ({}));
            if (!response.ok) {
                throw new Error(result.message || "Appointment booking failed.");
            }

            selectedLiveAppointmentId = result.appointmentId;
            sessionStorage.setItem("appointmentId", result.appointmentId);

            appointmentSection.hidden = true;
            bookingSuccessSection.hidden = false;

            document.getElementById("generatedToken").textContent = `Token #${result.tokenNumber}`;
            document.getElementById("confirmedOrganization").textContent = result.organizationName || "";
            document.getElementById("confirmedDepartment").textContent = `Counter: ${result.departmentName}`;
            document.getElementById("confirmedDate").textContent = `Date: ${result.appointmentDate} • Status: ${result.status}`;
            document.getElementById("confirmedAiWait").textContent =
                `🤖 AI Estimated Wait: ${result.aiEstimatedWaitMinutes} min (${result.peopleAhead} ahead • Est. turn: ${result.estimatedTurnTime})`;

            await Promise.all([loadUserAppointments(), loadOrganizations()]);
        } catch (error) {
            setFeedback(msgEl, error.message, "error");
            console.error("Booking error:", error);
        } finally {
            bookBtn.disabled = false;
        }
    });

    // ==========================================
    // LOAD USER APPOINTMENTS + STATS + LIVE QUEUE
    // ==========================================

    async function loadUserAppointments() {
        try {
            const response = await fetch(`${APPOINTMENTS_API_URL}/user/${userId}`);
            if (!response.ok) throw new Error("Unable to fetch user appointments.");
            userAppointments = await response.json();

            updateDashboardStats();
            renderLiveQueueSection();
            renderMyAppointments();

            if (aiSyncTimeEl) {
                const now = new Date();
                aiSyncTimeEl.textContent = `AI Synced ${now.toLocaleTimeString([], { hour: "2-digit", minute: "2-digit", second: "2-digit" })}`;
            }
        } catch (error) {
            if (myAppointmentsList) {
                myAppointmentsList.innerHTML = "<p class='empty-message'>Unable to load appointments.</p>";
            }
            console.error("Load appointments error:", error);
        }
    }

    function getActiveAppointments() {
        return userAppointments.filter(
            (a) => a.status === "WAITING" || a.status === "IN_PROGRESS"
        );
    }

    function updateDashboardStats() {
        const active = getActiveAppointments();
        const nextActive = active[0] || null;

        document.getElementById("statTotalAppointments").textContent = userAppointments.length;
        document.getElementById("statActiveTokens").textContent = active.length;

        const waitEl = document.getElementById("statEstimatedWait");
        const trendEl = document.getElementById("statWaitTrend");
        const bannerWaitEl = document.getElementById("bannerNextWait");
        const bannerCtxEl = document.getElementById("bannerNextContext");

        if (nextActive) {
            waitEl.textContent = `${nextActive.aiEstimatedWaitMinutes} min`;
            trendEl.textContent = `${formatTrendLabel(nextActive.aiTrend)} • Token #${nextActive.tokenNumber}`;
            bannerWaitEl.textContent = `${nextActive.aiEstimatedWaitMinutes} min`;
            bannerCtxEl.textContent = `${nextActive.organizationName} (#${nextActive.tokenNumber})`;
        } else {
            waitEl.textContent = "--";
            trendEl.textContent = "No active token";
            bannerWaitEl.textContent = "--";
            bannerCtxEl.textContent = "Book a token to start";
        }

        // Virtual time saved: active + completed appointments kept out of physical lobby
        const validCount = userAppointments.filter((a) => a.status !== "CANCELLED").length;
        const estimatedSaved = validCount * 18;
        document.getElementById("statTimeSaved").textContent = `${estimatedSaved} min`;
    }

    function renderLiveQueueSection() {
        const active = getActiveAppointments();

        if (active.length === 0) {
            if (activeTokenSelectorWrap) activeTokenSelectorWrap.hidden = true;
            liveQueueContainer.innerHTML = `
                <div class="dashboard-empty-state">
                    <span>🎫</span>
                    <h3>No active queue token</h3>
                    <p>Book a token from any organization below to track your live AI wait time and position.</p>
                    <a href="#find-hospital" class="primary-link" style="background:#2563eb;color:#fff;">Find an Organization</a>
                </div>
            `;
            return;
        }

        if (active.length > 1 && activeTokenSelectorWrap && activeTokenSelector) {
            activeTokenSelectorWrap.hidden = false;
            activeTokenSelector.innerHTML = "";
            active.forEach((appt) => {
                const opt = document.createElement("option");
                opt.value = appt.appointmentId;
                opt.textContent = `Token #${appt.tokenNumber} — ${appt.organizationName} (${appt.departmentName})`;
                activeTokenSelector.appendChild(opt);
            });
        } else if (activeTokenSelectorWrap) {
            activeTokenSelectorWrap.hidden = true;
        }

        let current = active.find((a) => a.appointmentId === selectedLiveAppointmentId) || active[0];
        selectedLiveAppointmentId = current.appointmentId;
        if (activeTokenSelector) activeTokenSelector.value = String(current.appointmentId);

        const meta = orgTypeMeta(current.organizationType);
        const statusLabel = current.status === "IN_PROGRESS" ? "NOW SERVING YOU!" : "IN QUEUE";

        liveQueueContainer.innerHTML = `
            <div class="live-queue-panel">
                <div class="live-queue-grid">
                    <div class="token-spotlight">
                        <small>${statusLabel}</small>
                        <div class="big-token">#${current.tokenNumber}</div>
                        <span class="status-pill status-${current.status.toLowerCase()}">${current.status}</span>
                    </div>

                    <div>
                        <div class="card-header-flex">
                            <div>
                                <span class="org-type-badge">${meta.icon} ${meta.label}</span>
                                <h3 style="margin:6px 0 2px;font-size:20px;color:#0f172a;">
                                    ${escapeHtml(current.organizationName)} — ${escapeHtml(current.departmentName)}
                                </h3>
                                <p style="font-size:13px;color:#64748b;margin:0;">
                                    Date: ${current.appointmentDate} • Trend: <strong>${formatTrendLabel(current.aiTrend)}</strong>
                                </p>
                            </div>
                            <span class="load-badge ${loadBadgeClass(current.loadLevel)}">${current.loadLevel} LOAD</span>
                        </div>

                        <div class="live-metrics-row">
                            <div class="live-metric-box">
                                <small>Now Serving</small>
                                <strong>#${current.currentServingToken ?? 0}</strong>
                            </div>
                            <div class="live-metric-box">
                                <small>People Ahead</small>
                                <strong>${current.peopleAhead}</strong>
                            </div>
                            <div class="live-metric-box">
                                <small>AI Est. Wait</small>
                                <strong style="color:#2563eb;">${current.aiEstimatedWaitMinutes} min</strong>
                            </div>
                            <div class="live-metric-box">
                                <small>Est. Turn Time</small>
                                <strong>${escapeHtml(current.estimatedTurnTime)}</strong>
                            </div>
                        </div>

                        <div>
                            <div class="card-header-flex" style="font-size:12px;font-weight:700;color:#334155;">
                                <span>Queue Progress</span>
                                <span>${current.queueProgressPercent}%</span>
                            </div>
                            <div class="progress" style="margin-top:6px;">
                                <div class="progress-bar" style="width:${current.queueProgressPercent}%"></div>
                            </div>
                        </div>

                        <div class="ai-reason-note" style="margin-top:12px;">
                            🤖 <strong>AI Prediction Basis:</strong> ${escapeHtml(current.aiInsight)}
                        </div>

                        <div class="live-actions-row">
                            <button type="button" class="card-action-btn" id="refreshLiveBtn">↻ Refresh AI Wait</button>
                            <button type="button" class="secondary-btn" id="advanceQueueDemoBtn">⚡ Simulate Next Token Served</button>
                            <button type="button" class="danger-outline-btn" id="cancelActiveTokenBtn">✕ Cancel Token</button>
                        </div>
                    </div>
                </div>
            </div>
        `;

        document.getElementById("refreshLiveBtn").addEventListener("click", async () => {
            await Promise.all([loadUserAppointments(), loadOrganizations()]);
        });

        document.getElementById("advanceQueueDemoBtn").addEventListener("click", async () => {
            const btn = document.getElementById("advanceQueueDemoBtn");
            btn.disabled = true;
            btn.textContent = "Advancing queue...";
            try {
                const resp = await fetch(
                    `${APPOINTMENTS_API_URL}/queue/advance/${current.departmentId}?date=${encodeURIComponent(current.appointmentDate)}`,
                    { method: "POST" }
                );
                if (!resp.ok) {
                    const err = await resp.json().catch(() => ({}));
                    alert(err.message || "Unable to advance queue.");
                }
                await Promise.all([loadUserAppointments(), loadOrganizations()]);
            } catch (err) {
                console.error("Advance queue error:", err);
            }
        });

        document.getElementById("cancelActiveTokenBtn").addEventListener("click", () => {
            cancelAppointmentById(current.appointmentId);
        });
    }

    function renderMyAppointments() {
        if (!myAppointmentsList) return;

        let filtered = userAppointments;
        if (appointmentFilter === "ACTIVE") {
            filtered = userAppointments.filter(
                (a) => a.status === "WAITING" || a.status === "IN_PROGRESS"
            );
        } else if (appointmentFilter === "PAST") {
            filtered = userAppointments.filter(
                (a) => a.status === "COMPLETED" || a.status === "CANCELLED"
            );
        }

        myAppointmentsList.innerHTML = "";
        if (!filtered || filtered.length === 0) {
            myAppointmentsList.innerHTML =
                "<p style='color:#64748b;'>No appointments match this filter yet.</p>";
            return;
        }

        filtered.forEach((appt) => {
            const meta = orgTypeMeta(appt.organizationType);
            const isActive = appt.status === "WAITING" || appt.status === "IN_PROGRESS";
            const card = document.createElement("div");
            card.className = "hospital-card";

            card.innerHTML = `
                <div class="card-header-flex">
                    <span class="org-type-badge">${meta.icon} ${meta.label}</span>
                    <span class="status-pill status-${appt.status.toLowerCase()}">${appt.status}</span>
                </div>
                <h3>Token #${appt.tokenNumber} — ${escapeHtml(appt.departmentName)}</h3>
                <p><strong>${escapeHtml(appt.organizationName)}</strong></p>
                <p>📅 Date: ${appt.appointmentDate}</p>
                ${isActive ? `
                    <div class="card-metrics-strip">
                        <div class="card-metric-item">
                            <small>People Ahead</small>
                            <strong>${appt.peopleAhead}</strong>
                        </div>
                        <div class="card-metric-item">
                            <small>AI Est. Wait</small>
                            <strong>${appt.aiEstimatedWaitMinutes} min</strong>
                        </div>
                    </div>
                    <div class="ai-reason-note">Turn: ${escapeHtml(appt.estimatedTurnTime)} • ${formatTrendLabel(appt.aiTrend)}</div>
                ` : ""}
            `;

            if (isActive) {
                const actions = document.createElement("div");
                actions.style.display = "flex";
                actions.style.gap = "8px";
                actions.style.marginTop = "auto";

                const trackBtn = document.createElement("button");
                trackBtn.type = "button";
                trackBtn.className = "card-action-btn";
                trackBtn.style.flex = "1";
                trackBtn.textContent = "Track Live";
                trackBtn.addEventListener("click", () => {
                    selectedLiveAppointmentId = appt.appointmentId;
                    renderLiveQueueSection();
                    document.getElementById("queue-status").scrollIntoView({ behavior: "smooth" });
                });

                const cancelBtn = document.createElement("button");
                cancelBtn.type = "button";
                cancelBtn.className = "danger-outline-btn";
                cancelBtn.textContent = "Cancel";
                cancelBtn.addEventListener("click", () => cancelAppointmentById(appt.appointmentId));

                actions.appendChild(trackBtn);
                actions.appendChild(cancelBtn);
                card.appendChild(actions);
            }

            myAppointmentsList.appendChild(card);
        });
    }

    async function cancelAppointmentById(appointmentId) {
        try {
            const response = await fetch(`${APPOINTMENTS_API_URL}/${appointmentId}/cancel`, {
                method: "PATCH"
            });
            if (!response.ok) {
                const err = await response.json().catch(() => ({}));
                alert(err.message || "Unable to cancel appointment.");
                return;
            }
            await Promise.all([loadUserAppointments(), loadOrganizations()]);
        } catch (error) {
            console.error("Cancel appointment error:", error);
        }
    }

    function escapeHtml(text) {
        const div = document.createElement("div");
        div.textContent = text == null ? "" : String(text);
        return div.innerHTML;
    }

    // Initial load + 10-second live AI polling
    if (userId) {
        loadOrganizations();
        loadUserAppointments();

        livePollTimer = setInterval(() => {
            loadUserAppointments();
        }, 10000);
    }
}
