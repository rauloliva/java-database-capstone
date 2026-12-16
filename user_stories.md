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

