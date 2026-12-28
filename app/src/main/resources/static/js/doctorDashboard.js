// doctorDashboard.js
// Doctor dashboard: lists the doctor's appointments for a date, with patient-name search.

import { getAllAppointments } from "./services/appointmentRecordService.js";
import { createPatientRow } from "./components/patientRows.js";

// Today's date as YYYY-MM-DD in the local time zone
// (toISOString() would use UTC and can shift the date).
function getToday() {
  const now = new Date();
  const month = String(now.getMonth() + 1).padStart(2, "0");
  const day = String(now.getDate()).padStart(2, "0");
  return `${now.getFullYear()}-${month}-${day}`;
}

const tableBody = document.getElementById("patientTableBody");
let selectedDate = getToday();
const token = localStorage.getItem("token");
let patientName = null;

// Search by patient name ("null" tells the backend there is no name filter)
document.getElementById("searchBar").addEventListener("input", (event) => {
  const value = event.target.value.trim();
  patientName = value !== "" ? value : "null";
  loadAppointments();
});

// "Today's Appointments" button: reset to today
document.getElementById("todayButton").addEventListener("click", () => {
  selectedDate = getToday();
  document.getElementById("datePicker").value = selectedDate;
  loadAppointments();
});

// Date picker: show appointments for the chosen date
document.getElementById("datePicker").addEventListener("change", (event) => {
  selectedDate = event.target.value;
  loadAppointments();
});

// Show a single full-width message row in the table
function showMessageRow(message) {
  tableBody.innerHTML = `<tr><td colspan="5" class="noPatientRecord">${message}</td></tr>`;
}

// Fetch and render appointments for selectedDate and patientName
async function loadAppointments() {
  try {
    // Step 1: Fetch appointments
    const response = await getAllAppointments(selectedDate, patientName ?? "null", token);
    const appointments = response?.appointments || [];

    // Step 2: Clear the table
    tableBody.innerHTML = "";

    // Step 3: Nothing found
    if (appointments.length === 0) {
      showMessageRow("No Appointments found for today.");
      return;
    }

    // Step 4: One row per appointment
    appointments.forEach((appointment) => {
      // Supports both a nested patient object and flat DTO fields
      const patient = {
        id: appointment.patient?.id ?? appointment.patientId,
        name: appointment.patient?.name ?? appointment.patientName,
        phone: appointment.patient?.phone ?? appointment.patientPhone,
        email: appointment.patient?.email ?? appointment.patientEmail,
      };
      const doctorId = appointment.doctor?.id ?? appointment.doctorId;

      tableBody.appendChild(createPatientRow(patient, appointment.id, doctorId));
    });
  } catch (error) {
    // Step 5: Error fallback
    console.error("Error loading appointments:", error);
    showMessageRow("Error loading appointments. Try again later.");
  }
}

// Initial render
document.addEventListener("DOMContentLoaded", () => {
  if (typeof renderContent === "function") {
    renderContent();
  }
  document.getElementById("datePicker").value = selectedDate;
  loadAppointments();
});
