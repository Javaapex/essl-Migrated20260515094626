**Test Plan for Migrated Java Project**

**Unit Test Inventory:**

1. `AttendanceController`:
	* `buildSummary` method: assert correct label and count formatting.
	* `sendAttendanceEmailHtml` method: assert email content and attachment.
2. `AttendanceCronPM`:
	* `sendDailyEmail` method: assert email content and attachment.
3. `AttendanceService`, `EmailService`, `WeeklyAttendanceReportService`, `AttendanceReportLogService`:
	* Test method implementations (e.g., `getAttendanceRecords`, `sendEmail`, `generateReport`).
4. `SoapClient` and `SoapParser`:
	* Test SOAP request and response parsing.

**Automated Test Plan:**

1. Integration Tests:
	* Test API endpoints (e.g., `/api/attendance`).
	* Test SOAP client interactions.
2. Regression Suite:
	* Test attendance record creation and retrieval.
	* Test email sending functionality.
	* Test weekly attendance report generation.
3. API Checks:
	* Test API response status codes (e.g., 200, 404).
	* Test API response content (e.g., JSON, XML).

**Manual Test Cases:**

1. User Flow 1: Attendance Record Creation
	* Steps:
		1. Log in to the application.
		2. Navigate to the attendance record creation page.
		3. Fill out the attendance record form.
		4. Submit the form.
	* Expected Results:
		1. Attendance record is created successfully.
		2. Attendance record is displayed on the attendance record list page.
2. User Flow 2: Email Sending
	* Steps:
		1. Log in to the application.
		2. Navigate to the email sending page.
		3. Fill out the email sending form.
		4. Submit the form.
	* Expected Results:
		1. Email is sent successfully.
		2. Email content is correct.
3. User Flow 3: Weekly Attendance Report Generation
	* Steps:
		1. Log in to the application.
		2. Navigate to the weekly attendance report generation page.
		3. Select the report date range.
		4. Submit the form.
	* Expected Results:
		1. Weekly attendance report is generated successfully.
		2. Report content is correct.

**Version-Migration Focus:**

1. Dependency version changes:
	* Test compatibility with new dependency versions.
2. Runtime version changes:
	* Test compatibility with new runtime versions (e.g., Java 11 to Java 17).
3. API changes:
	* Test API endpoint changes (e.g., URL changes, method changes).
4. Database changes:
	* Test database schema changes (e.g., table changes, column changes).
5. Security changes:
	* Test security changes (e.g., authentication changes, authorization changes).