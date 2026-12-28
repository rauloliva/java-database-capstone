// doctorServices.js
// Service layer for all doctor-related API calls.

import { API_BASE_URL } from "../config/config.js";

const DOCTOR_API = API_BASE_URL + "/doctor";

// Fetch all doctors. Returns an array (empty on failure).
export async function getDoctors() {
  try {
    const response = await fetch(DOCTOR_API);
    const data = await response.json();
    return data.doctors || [];
  } catch (error) {
    console.error("Error fetching doctors:", error);
    return [];
  }
}

// Delete a doctor by ID (admin token required). Returns { success, message }.
export async function deleteDoctor(id, token) {
  try {
    const response = await fetch(`${DOCTOR_API}/${id}/${token}`, {
      method: "DELETE",
    });
    const data = await response.json();
    return {
      success: response.ok,
      message: data.message || "Doctor deleted",
    };
  } catch (error) {
    console.error("Error deleting doctor:", error);
    return { success: false, message: "Failed to delete doctor" };
  }
}

// Create a new doctor (admin token required). Returns { success, message }.
export async function saveDoctor(doctor, token) {
  try {
    const response = await fetch(`${DOCTOR_API}/${token}`, {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify(doctor),
    });
    const data = await response.json();
    return {
      success: response.ok,
      message: data.message || "Doctor saved",
    };
  } catch (error) {
    console.error("Error saving doctor:", error);
    return { success: false, message: "Failed to save doctor" };
  }
}

// Filter doctors by name, time (AM/PM) and specialty.
// Empty filters are sent as the literal "null" path segment.
// Returns { doctors: [...] } (empty array on failure).
export async function filterDoctors(name, time, specialty) {
  const segment = (value) =>
    value ? encodeURIComponent(value) : "null";

  try {
    const response = await fetch(
      `${DOCTOR_API}/filter/${segment(name)}/${segment(time)}/${segment(specialty)}`
    );

    if (response.ok) {
      const data = await response.json();
      return { doctors: data.doctors || [] };
    }

    console.error("Failed to fetch filtered doctors:", response.statusText);
    return { doctors: [] };
  } catch (error) {
    console.error("Error filtering doctors:", error);
    alert("Something went wrong while filtering doctors.");
    return { doctors: [] };
  }
}
