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
