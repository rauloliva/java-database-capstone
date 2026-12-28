// adminDashboard.js
// Admin dashboard: lists doctors, filters them, and adds new doctors via a modal.

import { openModal } from "./components/modals.js";
import { getDoctors, filterDoctors, saveDoctor } from "./services/doctorServices.js";
import { createDoctorCard } from "./components/doctorCard.js";

// Open the "Add Doctor" modal when the header button is clicked
const addDocBtn = document.getElementById("addDocBtn");
if (addDocBtn) {
  addDocBtn.addEventListener("click", () => {
    openModal("addDoctor");
  });
}

// Load all doctors once the page is ready
document.addEventListener("DOMContentLoaded", () => {
  loadDoctorCards();
});

// Fetch every doctor and display them as cards
async function loadDoctorCards() {
  try {
    const doctors = await getDoctors();
    renderDoctorCards(doctors);
  } catch (error) {
    console.error("Failed to load doctors:", error);
  }
}

// Re-filter whenever the search text or a dropdown changes
document.getElementById("searchBar").addEventListener("input", filterDoctorsOnChange);
document.getElementById("filterTime").addEventListener("change", filterDoctorsOnChange);
document.getElementById("filterSpecialty").addEventListener("change", filterDoctorsOnChange);

// Filter doctors by name, available time (AM/PM) and specialty
async function filterDoctorsOnChange() {
  try {
    // Read current values, normalizing empty ones to null
    const name = document.getElementById("searchBar").value.trim() || null;
    const time = document.getElementById("filterTime").value || null;
    const specialty = document.getElementById("filterSpecialty").value || null;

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

// Render a list of doctors into the content area
function renderDoctorCards(doctors) {
  const contentDiv = document.getElementById("content");
  contentDiv.innerHTML = "";

  doctors.forEach((doctor) => {
    contentDiv.appendChild(createDoctorCard(doctor));
  });
}

// Collect the "Add Doctor" form and save the new doctor.
// Exposed globally because modals.js binds it to the Save button.
window.adminAddDoctor = async function () {
  // Collect form values
  const name = document.getElementById("doctorName").value.trim();
  const specialty = document.getElementById("specialization").value;
  const email = document.getElementById("doctorEmail").value.trim();
  const password = document.getElementById("doctorPassword").value;
  const phone = document.getElementById("doctorPhone").value.trim();
  const availableTimes = Array.from(
    document.querySelectorAll('input[name="availability"]:checked')
  ).map((checkbox) => checkbox.value);

  // Make sure the admin is authenticated
  const token = localStorage.getItem("token");
  if (!token) {
    alert("Admin session expired or not found. Please log in again.");
    return;
  }

  // Build the doctor object and send it to the backend
  const doctor = { name, specialty, email, password, phone, availableTimes };

  try {
    const { success, message } = await saveDoctor(doctor, token);

    if (success) {
      alert(message || "Doctor added successfully!");
      document.getElementById("modal").style.display = "none";
      await loadDoctorCards();
    } else {
      alert("Error: " + (message || "Could not add doctor."));
    }
  } catch (error) {
    console.error("Error adding doctor:", error);
    alert("Something went wrong while adding the doctor.");
  }
};
