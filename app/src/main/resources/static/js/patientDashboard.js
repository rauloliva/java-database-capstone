// patientDashboard.js
// Public patient dashboard: browse/filter doctors, and log in or sign up.

import { createDoctorCard } from "./components/doctorCard.js";
import { openModal } from "./components/modals.js";
import { getDoctors, filterDoctors } from "./services/doctorServices.js";
import { patientLogin, patientSignup } from "./services/patientServices.js";

// Load all doctors when the page is ready
document.addEventListener("DOMContentLoaded", () => {
  loadDoctorCards();
});

// Signup button → signup modal
document.addEventListener("DOMContentLoaded", () => {
  const btn = document.getElementById("patientSignup");
  if (btn) btn.addEventListener("click", () => openModal("patientSignup"));
});

// Login button → login modal
document.addEventListener("DOMContentLoaded", () => {
  const loginBtn = document.getElementById("patientLogin");
  if (loginBtn) loginBtn.addEventListener("click", () => openModal("patientLogin"));
});

// Fetch every doctor and display them as cards
async function loadDoctorCards() {
  try {
    const doctors = await getDoctors();
    renderDoctorCards(doctors);
  } catch (error) {
    console.error("Failed to load doctors:", error);
    document.getElementById("content").innerHTML =
      "<p>Could not load doctors. Please try again later.</p>";
  }
}

// Re-filter whenever the search text or a dropdown changes
document.getElementById("searchBar").addEventListener("input", filterDoctorsOnChange);
document.getElementById("filterTime").addEventListener("change", filterDoctorsOnChange);
document.getElementById("filterSpecialty").addEventListener("change", filterDoctorsOnChange);

// Filter doctors by name, available time (AM/PM) and specialty
async function filterDoctorsOnChange() {
  // Gather values, normalizing empty ones to null
  const name = document.getElementById("searchBar").value.trim() || null;
  const time = document.getElementById("filterTime").value || null;
  const specialty = document.getElementById("filterSpecialty").value || null;

  try {
    const response = await filterDoctors(name, time, specialty);
    const doctors = response?.doctors || [];

    if (doctors.length > 0) {
      renderDoctorCards(doctors);
    } else {
      document.getElementById("content").innerHTML =
        "<p>No doctors found with the given filters.</p>";
    }
  } catch (error) {
    console.error("Failed to filter doctors:", error);
    alert("An error occurred while filtering doctors.");
  }
}

// Render a list of doctors into #content (exported for reuse)
export function renderDoctorCards(doctors) {
  const contentDiv = document.getElementById("content");
  contentDiv.innerHTML = "";
  doctors.forEach((doctor) => {
    contentDiv.appendChild(createDoctorCard(doctor));
  });
}

// Signup form handler (bound to the Signup button by modals.js)
window.signupPatient = async function () {
  try {
    const data = {
      name: document.getElementById("name").value.trim(),
      email: document.getElementById("email").value.trim(),
      password: document.getElementById("password").value,
      phone: document.getElementById("phone").value.trim(),
      address: document.getElementById("address").value.trim(),
    };

    const { success, message } = await patientSignup(data);

    if (success) {
      alert(message || "Signup successful!");
      document.getElementById("modal").style.display = "none";
      window.location.reload();
    } else {
      alert(message || "Signup failed.");
    }
  } catch (error) {
    console.error("Signup failed:", error);
    alert("An error occurred while signing up.");
  }
};

// Login form handler (bound to the Login button by modals.js)
window.loginPatient = async function () {
  try {
    const data = {
      email: document.getElementById("email").value.trim(),
      password: document.getElementById("password").value,
    };

    const response = await patientLogin(data);

    if (response.ok) {
      const result = await response.json();
      localStorage.setItem("token", result.token);
      selectRole("loggedPatient"); // saves the role (render.js)
      window.location.href = "/pages/loggedPatientDashboard.html";
    } else {
      alert("Invalid credentials!");
    }
  } catch (error) {
    console.error("Error :: loginPatient ::", error);
    alert("Failed to log in. Please try again later.");
  }
};
