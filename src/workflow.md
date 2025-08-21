
---

## **1. Project Structure**

**Packages:**

* `model` – Holds the data models.

    * `Employee.kt` → Employee data, uses `UUID` for `empId`.
    * `Attendance.kt` → Attendance data, includes `attendanceId` (incrementing Int) and `empId` (UUID).

* `db` – Handles database interactions with JDBI.

    * `EmployeeDAO.kt` → CRUD operations for employees.
    * `AttendanceDAO.kt` → CRUD operations for attendance records.

* `service` – Business logic layer.

    * `EmployeeService.kt` → Validates and manages employees.
    * `AttendanceService.kt` → Handles check-in, check-out, and working hours calculations.

* `resource` – REST API endpoints.

    * `EmployeeResource.kt` → `/employees` endpoints.
    * `AttendanceResource.kt` → `/attendance` endpoints.

* `App.kt` – Dropwizard main application, sets up JDBI, services, and registers resources.

---

## **2. Database Schema**

**Employees table:**

```sql
CREATE TABLE employees (
    emp_id UUID PRIMARY KEY,
    first_name VARCHAR(100) NOT NULL,
    last_name VARCHAR(100) NOT NULL,
    role VARCHAR(50) NOT NULL,
    department VARCHAR(50) NOT NULL,
    reporting_to VARCHAR(50)
);
```

**Attendance table:**

```sql
CREATE TABLE attendance (
    attendance_id SERIAL PRIMARY KEY,
    emp_id UUID NOT NULL REFERENCES employees(emp_id) ON DELETE CASCADE,
    check_in TIMESTAMP NOT NULL,
    check_out TIMESTAMP
);
```

* `ON DELETE CASCADE` ensures deleting an employee also deletes their attendance records.

---

## **3. Workflow / How It Works**

### **A. Employee Management**

1. **Create Employee**

    * POST `/employees` → EmployeeResource → EmployeeService → EmployeeDAO → Inserts employee in DB.

2. **Get Employee**

    * GET `/employees/{id}` → EmployeeResource → EmployeeService → EmployeeDAO → Returns employee data.

3. **Delete Employee**

    * DELETE `/employees/{id}` → EmployeeResource → EmployeeService → EmployeeDAO → Deletes employee and cascades to attendance.

---

### **B. Attendance Management**

1. **Check-in**

    * POST `/attendance/{empId}/checkin` → AttendanceResource → AttendanceService
    * Validations:

        * Employee exists.
        * Check-in time not in future.
        * No open attendance already.
    * Inserts a new record in `attendance`.

2. **Check-out**

    * POST `/attendance/{empId}/checkout` → AttendanceResource → AttendanceService
    * Validations:

        * Employee exists.
        * Open check-in exists.
        * Check-out after check-in.
    * Updates `check_out` for the latest open attendance record.

3. **Calculate Hours**

    * GET `/attendance/{empId}/hours` → Total working hours for all days.
    * GET `/attendance/{empId}/hours-range?from=YYYY-MM-DD&to=YYYY-MM-DD` → Hours in date range.

---

### **C. Key Notes**

* **UUID for Employee:** Ensures unique, non-guessable IDs.
* **Auto-increment Attendance ID:** For easier relational mapping.
* **Service layer:** Handles validations, calculations, and business rules.
* **DAO layer:** Handles all DB interactions with JDBI.
* **Resource layer:** Exposes REST endpoints.
* **Cascade Delete:** Automatically removes attendance when an employee is deleted.

---

### **4. Typical Flow Example**

1. Admin creates a new employee → gets `empId` (UUID).
2. Employee checks in → a new attendance row is inserted.
3. Employee checks out → existing attendance row updated with `check_out`.
4. Admin requests working hours → AttendanceService calculates total using `Duration.between(checkIn, checkOut)`.
5. Admin deletes employee → Employee and related attendance records removed.

---

If you want, I can **draw a complete visual flow diagram** showing the **REST endpoint → service → DAO → DB → back** workflow. It makes it super clear.

Do you want me to do that?
