## Admin User Stories

# User Story 1: Admin Login

**Title:**
As an admin, I want to log into the portal with my username and password, so that I can manage the platform securely.

**Acceptance Criteria:**
1. The login page displays input fields for username and password, along with a submit button.
2. Entering valid admin credentials authenticates the user and redirects them to the admin dashboard.
3. Entering invalid credentials displays a clear error message without granting access to the system.

**Priority:** High
**Story Points:** 3
**Notes:**
- Passwords must be masked during input and validated securely on the backend.
- Consider implementing rate limiting or temporary lockout after multiple failed login attempts.

# User Story 2: Admin Logout

**Title:**
As an admin, I want to log out of the portal, so that I can protect system access.

**Acceptance Criteria:**
1. A visible "Log out" button is accessible from the admin dashboard navigation bar.
2. Clicking "Log out" invalidates the current session token and redirects the user to the login page.
3. Attempting to navigate back to protected admin routes after logging out redirects to the login screen.

**Priority:** High
**Story Points:** 2
**Notes:**
- Ensure browser cache headers prevent viewing sensitive cached dashboard pages via the browser's "Back" button after logout.

# User Story 3: Add Doctor to Portal

**Title:**
As an admin, I want to add doctors to the portal, so that they can be registered and available on the platform.

**Acceptance Criteria:**
1. The admin dashboard provides an "Add Doctor" form with required fields (e.g., full name, specialty, email, phone number, and initial credentials).
2. Submitting valid data saves the new doctor record in the database and displays a confirmation message.
3. Submitting incomplete data or a duplicate email address prevents creation and highlights the validation errors.

**Priority:** High
**Story Points:** 5
**Notes:**
- Validate email format and ensure unique constraints on email/license IDs to avoid duplicate profiles.

# User Story 4: Delete Doctor's Profile

**Title:**
As an admin, I want to delete a doctor's profile from the portal, so that inactive or unauthorized doctors are removed from the system.

**Acceptance Criteria:**
1. Each doctor entry in the admin management list includes a "Delete" action button.
2. Clicking "Delete" triggers a confirmation modal warning the admin before permanently removing or deactivating the record.
3. Upon confirmation, the doctor's profile is removed from the active portal list and a success notification is shown.

**Priority:** High
**Story Points:** 3
**Notes:**
- Handle edge cases where the doctor has upcoming scheduled appointments (e.g., block deletion until appointments are reassigned or use a soft-delete flag to preserve historical records).

# User Story 5: Monthly Appointments Stored Procedure

**Title:**
As an admin, I want to run a stored procedure in MySQL CLI to get the number of appointments per month, so that I can track usage statistics.

**Acceptance Criteria:**
1. A stored procedure (e.g., GetMonthlyAppointments()) is created and stored in the MySQL database.
2. Executing CALL GetMonthlyAppointments(); in the MySQL CLI returns a structured result set showing the year/month and total count of appointments.
3. Months with appointments are accurately grouped and ordered chronologically.

**Priority:** Medium
**Story Points:** 3
**Notes:**
- Clarify whether cancelled appointments should be excluded from the count or displayed in a separate column.
- Ensure the admin database user has EXECUTE privileges on the stored procedure.

## Patient User Stories

# User Story 1: View List of Doctors (Guest Access)

**Title:**
As a patient, I want to view a list of doctors without logging in, so that I can explore options before registering.

**Acceptance Criteria:**
1. The public portal displays a list of available doctors, including key details such as name, specialty, and general availability.
2. Unauthenticated visitors can browse and filter the doctor directory without being redirected to a login screen.
3. Clicking on a "Book Appointment" button while logged out prompts the user to sign up or log in.

**Priority:** High
**Story Points:** 3
**Notes:**
- Ensure sensitive doctor contact information (e.g., personal phone numbers or internal IDs) is hidden from public views.

# User Story 2: Patient Sign Up

**Title:**
As a patient, I want to sign up using my email and password, so that I can create an account to book appointments.

**Acceptance Criteria:**
1. The registration page includes input fields for full name, email address, password, and password confirmation.
2. Submitting valid details creates a new patient account in the database and redirects to the login page or patient dashboard.
3. Entering an already-registered email address or a weak password displays clear validation error messages.

**Priority:** High
**Story Points:** 3
**Notes:**
- Enforce standard password security rules (e.g., minimum 8 characters) and hash passwords before storing them in the database.

# User Story 3: Patient Login

**Title:**
As a patient, I want to log into the portal with my email and password, so that I can manage my bookings.

**Acceptance Criteria:**
1. The login page provides fields for email and password along with a submit button.
2. Entering valid patient credentials authenticates the session and redirects the user to their personal dashboard.
3. Entering incorrect credentials displays an error message without revealing whether the email or password was wrong.

**Priority:** High
**Story Points:** 3
**Notes:**
- Ensure role-based access control restricts patient accounts from accessing admin or doctor routes.

# User Story 4: Patient Logout

**Title:**
As a patient, I want to log out of the portal, so that I can secure my account.

**Acceptance Criteria:**
1. A "Log out" button is clearly visible in the navigation menu when a patient is logged in.
2. Clicking "Log out" terminates the active session and redirects the user to the public home or login page.
3. Attempting to access protected patient pages after logging out redirects the user back to the login screen.

**Priority:** High
**Story Points:** 2
**Notes:**
- Invalidate session tokens/cookies on the backend and prevent cached dashboard pages from loading via the browser's back button.

# User Story 5: Book an Hour-Long Appointment

**Title:**
As a patient, I want to log in and book an hour-long appointment with a doctor, so that I can consult with them.

**Acceptance Criteria:**
1. Logged-in patients can select a doctor, choose an available date, and pick an open 1-hour time slot.
2. Confirming the booking saves the appointment in the database, marks that 1-hour slot as unavailable, and displays a booking confirmation.
3. Attempting to book an already-occupied time slot or a past date is prevented with an appropriate error message.

**Priority:** High
**Story Points:** 5
**Notes:**
- Handle concurrency edge cases so two patients cannot book the exact same 1-hour slot simultaneously.
- Enforce a strict 60-minute duration per appointment slot.

## Doctor User Stories

# User Story 1: Doctor Login

**Title:**
As a doctor, I want to log into the portal, so that I can manage my appointments.

**Acceptance Criteria:**
1. The login page displays input fields for email/username and password, along with a submit button.
2. Entering valid doctor credentials authenticates the user and redirects them to the doctor dashboard.
3. Entering invalid credentials displays a clear error message without granting access to the system.

**Priority:** High
**Story Points:** 3
**Notes:**
- Ensure role-based access control restricts doctor accounts from accessing admin-only management routes.

# User Story 2: Doctor Logout

**Title:**
As a doctor, I want to log out of the portal, so that I can protect my data.

**Acceptance Criteria:**
1. A "Log out" button is prominently visible in the navigation bar of the doctor portal.
2. Clicking "Log out" invalidates the active session and redirects the user to the login page.
3. Attempting to navigate back to protected doctor pages after logging out redirects to the login screen.

**Priority:** High
**Story Points:** 2
**Notes:**
- Prevent cached patient or schedule data from being viewed via the browser's "Back" button after logging out.

# User Story 3: View Appointment Calendar

**Title:**
As a doctor, I want to view my appointment calendar, so that I can stay organized.

**Acceptance Criteria:**
1. The doctor dashboard displays a calendar or schedule view showing all booked appointments organized by date and 1-hour time slots.
2. Each scheduled slot clearly indicates the time, status, and patient name.
3. The doctor can navigate between different days or weeks to review upcoming and past schedules.

**Priority:** High
**Story Points:** 5
**Notes:**
- Ensure all appointment times render accurately in the clinic's or user's configured time zone.

# User Story 4: Mark Unavailability

**Title:**
As a doctor, I want to mark my unavailability, so that patients are only informed of available slots.

**Acceptance Criteria:**
1. The doctor can select specific dates or 1-hour time blocks on their schedule and mark them as unavailable.
2. Marked unavailable slots are immediately hidden or disabled on the patient-facing booking calendar.
3. Attempting to mark a time slot as unavailable when a patient appointment is already booked displays a warning or prevents the action until resolved.

**Priority:** High
**Story Points:** 5
**Notes:**
- Support both single-slot blocks (e.g., 1 hour) and full-day blocks (e.g., vacation or leave).

# User Story 5: Update Doctor Profile

**Title:**
As a doctor, I want to update my profile with my specialization and contact information, so that patients have up-to-date information.

**Acceptance Criteria:**
1. The doctor portal includes a "Profile Settings" page displaying current fields for name, specialization, contact details (phone/email), and bio.
2. Editing fields with valid data and clicking "Save" updates the database and reflects the changes on the public doctor directory.
3. Submitting empty required fields or invalid contact formats triggers validation error messages.

**Priority:** Medium
**Story Points:** 3
**Notes:**
- Consider whether email updates require re-verification or affect login credentials.

# User Story 6: View Patient Details for Upcoming Appointments

**Title:**
As a doctor, I want to view the patient details for upcoming appointments, so that I can be prepared.

**Acceptance Criteria:**
1. Clicking on an upcoming appointment in the calendar opens a detail view or modal with the patient's profile information (full name, contact info, age/gender, and reason for visit if provided).
2. Doctors can only access details for patients who have a scheduled appointment with them.
3. If optional patient notes are empty, the interface displays a clean placeholder (e.g., "No additional notes provided").

**Priority:** Medium
**Story Points:** 3
**Notes:**
- Enforce strict authorization
