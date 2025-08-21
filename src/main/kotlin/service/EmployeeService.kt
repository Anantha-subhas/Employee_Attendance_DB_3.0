package service

import db.EmployeeDAO
import db.AttendanceDAO
import model.Attendance
import model.Employee
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.Duration

class EmployeeService(
    private val employeeDao: EmployeeDAO,
    private val attendanceDao: AttendanceDAO
) {


    // Employee services


    fun createEmployee(emp: Employee): Employee {
        require(emp.firstName.isNotBlank()) { "First name cannot be blank" }
        require(emp.lastName.isNotBlank()) { "Last name cannot be blank" }
        require(emp.role.isNotBlank()) { "Role cannot be blank" }
        require(emp.department.isNotBlank()) { "Department cannot be blank" }

        val id = employeeDao.insert(emp)
        emp.empId = id
        return emp
    }

    fun getEmployee(id: Int): Employee? = employeeDao.findById(id)

    fun listEmployees(): List<Employee> = employeeDao.listAll()

    fun deleteEmployee(id: Int): Boolean {
        require(id > 0) { "Employee id must be positive" }
        return employeeDao.delete(id)
    }


    // Attendance services


    fun checkIn(empId: Int, checkIn: LocalDateTime): Attendance {
        // Employee must exist
        val employee = employeeDao.findById(empId)
            ?: throw IllegalArgumentException("Employee with id $empId not found")

        // No future check-ins allowed
        require(!checkIn.isAfter(LocalDateTime.now())) { "Check-in time cannot be in the future" }

        // Prevent duplicate open check-in
        val openRecord = attendanceDao.findLatestOpenAttendance(empId)
        require(openRecord == null) { "Employee ${employee.firstName} already has an open check-in" }

        val attendance = Attendance(empId = empId, checkIn = checkIn)
        val id = attendanceDao.insertCheckIn(attendance)
        attendance.attendanceId = id
        return attendance
    }

//    fun checkOut(empId: Int, checkOut: LocalDateTime?): Attendance {
//        val employee = employeeDao.findById(empId)
//            ?: throw IllegalArgumentException("Employee with id $empId not found")
//
//        val openRecord = attendanceDao.findLatestOpenAttendance(empId)
//            ?: throw IllegalArgumentException("No open check-in found for employee $empId")
//
//        val finalCheckOut = checkOut ?: LocalDateTime.now()
//
//        // not be before check-in
//        require(finalCheckOut.isAfter(openRecord.checkIn)) {
//            "Check-out time must be after check-in time"
//        }
//
//        // not be in the future
//        require(!finalCheckOut.isAfter(LocalDateTime.now())) {
//            "Check-out time cannot be in the future"
//        }
//
//        openRecord.checkOut = finalCheckOut
//        attendanceDao.updateCheckOut(openRecord)
//        return openRecord
//    }
fun checkOut(empId: Int, checkOut: LocalDateTime?): Attendance {
    // Ensure employee exists
    val employee = employeeDao.findById(empId)
        ?: throw IllegalArgumentException("Employee with id $empId not found")

    // Find latest open attendance
    val openRecord = attendanceDao.findLatestOpenAttendance(empId)
        ?: throw IllegalArgumentException("No open check-in found for employee $empId")

    // Use provided check-out or now if null
    val finalCheckOut = checkOut ?: LocalDateTime.now()

    // Must be after check-in
    require(finalCheckOut.isAfter(openRecord.checkIn)) {
        "Check-out time must be after check-in time"
    }

    // Assign and update
    openRecord.checkOut = finalCheckOut
    attendanceDao.updateCheckOut(openRecord)

    return openRecord
}
    fun getTotalWorkingHours(empId: Int): Long {
        require(empId > 0) { "Invalid employee id" }
        val records = attendanceDao.findByEmployee(empId)
        return records.sumOf { record ->
            if (record.checkOut != null) {
                Duration.between(record.checkIn, record.checkOut).toHours()
            } else 0
        }
    }

    fun getWorkingHoursInRange(empId: Int, from: LocalDate, to: LocalDate): Long {
        require(empId > 0) { "Invalid employee id" }
        require(!from.isAfter(to)) { "From date cannot be after To date" }
        require(!to.isAfter(LocalDate.now())) { "To date cannot be in the future" }

        val records = attendanceDao.findByEmployeeInRange(empId, from, to)
        return records.sumOf { record ->
            if (record.checkOut != null) {
                Duration.between(record.checkIn, record.checkOut).toHours()
            } else 0
        }
    }
}
