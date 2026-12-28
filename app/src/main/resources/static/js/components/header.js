// header.js
// Renders the role-based header into <div id="header"></div>.

const LOGO_HTML = `
  <div class="logo-section">
    <img src="/assets/images/logo/logo.png" alt="Hospital CMS Logo" class="logo-img">
    <span class="logo-title">Hospital CMS</span>
  </div>`;

function renderHeader() {
  const headerDiv = document.getElementById("header");
  if (!headerDiv) return;

  // Home page (role selection): clear the session and show only the logo.
  if (window.location.pathname.endsWith("/")) {
    localStorage.removeItem("userRole");
    localStorage.removeItem("token");
    headerDiv.innerHTML = `<header class="header">${LOGO_HTML}</header>`;
    return;
  }

  const role = localStorage.getItem("userRole");
  const token = localStorage.getItem("token");

  // Roles that require a login must have a token.
  if ((role === "loggedPatient" || role === "admin" || role === "doctor") && !token) {
    localStorage.removeItem("userRole");
    alert("Session expired or invalid login. Please log in again.");
    window.location.href = "/";
    return;
  }

  let headerContent = `<header class="header">${LOGO_HTML}<nav>`;

  if (role === "admin") {
    headerContent += `
      <button id="addDocBtn" class="adminBtn">Add Doctor</button>
      <a href="#" id="logoutBtn">Logout</a>`;
  } else if (role === "doctor") {
    headerContent += `
      <button id="doctorHome" class="adminBtn">Home</button>
      <a href="#" id="logoutBtn">Logout</a>`;
  } else if (role === "patient") {
    // Click handlers for these two are attached in patientDashboard.js.
    headerContent += `
      <button id="patientLogin" class="adminBtn">Login</button>
      <button id="patientSignup" class="adminBtn">Sign Up</button>`;
  } else if (role === "loggedPatient") {
    headerContent += `
      <button id="home" class="adminBtn">Home</button>
      <button id="patientAppointments" class="adminBtn">Appointments</button>
      <a href="#" id="logoutPatientBtn">Logout</a>`;
  }

  headerContent += `</nav></header>`;

  headerDiv.innerHTML = headerContent;
  attachHeaderButtonListeners();
}

// The buttons above are created dynamically, so listeners are attached after insertion.
function attachHeaderButtonListeners() {
  const addDocBtn = document.getElementById("addDocBtn");
  if (addDocBtn) {
    // openModal is exported from an ES module, so load it on demand.
    addDocBtn.addEventListener("click", async () => {
      const { openModal } = await import("/js/components/modals.js");
      openModal("addDoctor");
    });
  }

  const doctorHome = document.getElementById("doctorHome");
  if (doctorHome) {
    doctorHome.addEventListener("click", () => selectRole("doctor"));
  }

  const home = document.getElementById("home");
  if (home) {
    home.addEventListener("click", () => {
      window.location.href = "/pages/loggedPatientDashboard.html";
    });
  }

  const appointments = document.getElementById("patientAppointments");
  if (appointments) {
    appointments.addEventListener("click", () => {
      window.location.href = "/pages/patientAppointments.html";
    });
  }

  const logoutBtn = document.getElementById("logoutBtn");
  if (logoutBtn) {
    logoutBtn.addEventListener("click", (e) => {
      e.preventDefault();
      logout();
    });
  }

  const logoutPatientBtn = document.getElementById("logoutPatientBtn");
  if (logoutPatientBtn) {
    logoutPatientBtn.addEventListener("click", (e) => {
      e.preventDefault();
      logoutPatient();
    });
  }
}

// Clear the session and go back to role selection.
function logout() {
  localStorage.removeItem("token");
  localStorage.removeItem("userRole");
  window.location.href = "/";
}

// Log the patient out but keep the "patient" role so Login/Sign Up show again.
function logoutPatient() {
  localStorage.removeItem("token");
  localStorage.setItem("userRole", "patient");
  window.location.href = "/pages/patientDashboard.html";
}

renderHeader();
