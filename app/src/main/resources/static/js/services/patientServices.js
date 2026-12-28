// patientServices.js
// Service layer for all patient-related API calls.

import { API_BASE_URL } from "../config/config.js";

const PATIENT_API = API_BASE_URL + "/patient";

// Register a new patient. Returns { success, message }.
export async function patientSignup(data) {
  try {
    // Step 1: Send the patient details as JSON
    const response = await fetch(PATIENT_API, {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify(data),
    });

    // Step 2: Read the server's message
    const result = await response.json();
    if (!response.ok) {
      throw new Error(result.message || "Signup failed");
    }

    // Step 3: Return a structured result
    return { success: true, message: result.message };
  } catch (error) {
    console.error("Error :: patientSignup ::", error);
    return { success: false, message: error.message };
  }
}

// Log a patient in. Returns the raw fetch Response so the caller can
// check the status and read the token.
export async function patientLogin(data) {
  // Development aid: log who is logging in (never log the password)
  console.log("patientLogin ::", data.email);

  return await fetch(`${PATIENT_API}/login`, {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify(data),
  });
}

// Fetch the logged-in patient's details (name, id, ...). Returns the
// patient object, or null on failure.
export async function getPatientData(token) {
  try {
    // Step 1: Request the patient tied to this token
    const response = await fetch(`${PATIENT_API}/${token}`);
    const data = await response.json();

    // Step 2: Return the patient only if the request succeeded
    return response.ok ? data.patient : null;
  } catch (error) {
    console.error("Error fetching patient details:", error);
    return null;
  }
}

// Fetch a patient's appointments. The same endpoint serves both dashboards:
// `user` is "patient" (patient dashboard) or "doctor" (patient record view).
// Returns the appointments array, or null on failure.
export async function getPatientAppointments(id, token, user) {
  try {
    // Step 1: Build the role-aware URL and request it
    const response = await fetch(`${PATIENT_API}/${id}/${user}/${token}`);
    const data = await response.json();

    // Step 2: Return the appointments if successful
    if (response.ok) {
      return data.appointments;
    }
    console.error("Failed to fetch appointments:", data.message || response.statusText);
    return null;
  } catch (error) {
    console.error("Error fetching patient appointments:", error);
    return null;
  }
}

// Filter the patient's appointments by condition ("past"/"future") and
// doctor name. Empty values are sent as the literal "null" path segment.
// Returns { appointments: [...] } (empty array on failure).
export async function filterAppointments(condition, name, token) {
  const segment = (value) => (value ? encodeURIComponent(value) : "null");

  try {
    // Step 1: Request the filtered endpoint
    const response = await fetch(
      `${PATIENT_API}/filter/${segment(condition)}/${segment(name)}/${token}`
    );

    // Step 2: Return the data if successful, otherwise an empty list
    if (response.ok) {
      const data = await response.json();
      return { ...data, appointments: data.appointments || [] };
    }
    console.error("Failed to filter appointments:", response.statusText);
    return { appointments: [] };
  } catch (error) {
    // Step 3: Unexpected error — log and alert the user
    console.error("Error filtering appointments:", error);
    alert("Something went wrong while filtering appointments.");
    return { appointments: [] };
  }
}
