package service

import db.AttendanceDAO
import db.EmployeeDAO
import model.Attendance
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.Duration

class AttendanceService(
    private val employeeDao: EmployeeDAO,
    private val attendanceDao: AttendanceDAO
) {

    // Check-in
    fun checkIn(empId: Int, checkIn: LocalDateTime): Attendance {
        val employee = employeeDao.findById(empId)
            ?: throw IllegalArgumentException("Employee with id $empId not found")

        require(!checkIn.isAfter(LocalDateTime.now())) { "Check-in time cannot be in the future" }

        val openRecord = attendanceDao.findLatestOpenAttendance(empId)
        require(openRecord == null) { "Employee ${employee.firstName} already has an open check-in" }

        val attendance = Attendance(empId = empId, checkIn = checkIn)
        val id = attendanceDao.insertCheckIn(attendance)
        attendance.attendanceId = id
        return attendance
    }

    // Check-out
    fun checkOut(empId: Int, checkOut: LocalDateTime?): Attendance {
        val employee = employeeDao.findById(empId)
            ?: throw IllegalArgumentException("Employee with id $empId not found")

        val openRecord = attendanceDao.findLatestOpenAttendance(empId)
            ?: throw IllegalArgumentException("No open check-in found for employee $empId")

        val finalCheckOut = checkOut ?: LocalDateTime.now()

        require(finalCheckOut.isAfter(openRecord.checkIn)) {
            "Check-out time must be after check-in time"
        }

        openRecord.checkOut = finalCheckOut
        attendanceDao.updateCheckOut(openRecord)
        return openRecord
    }

    // Total working hours (all time)
    fun getTotalWorkingHours(empId: Int): Long {
        require(empId > 0) { "Invalid employee id" }
        val records = attendanceDao.findByEmployee(empId)
        return records.sumOf { record ->
            if (record.checkOut != null) Duration.between(record.checkIn, record.checkOut).toHours()
            else 0
        }
    }

    // Working hours in date range
    fun getWorkingHoursInRange(empId: Int, from: LocalDate, to: LocalDate): Long {
        require(empId > 0) { "Invalid employee id" }
        require(!from.isAfter(to)) { "From date cannot be after To date" }
        require(!to.isAfter(LocalDate.now())) { "To date cannot be in the future" }

        val records = attendanceDao.findByEmployeeInRange(empId, from, to)
        return records.sumOf { record ->
            if (record.checkOut != null) Duration.between(record.checkIn, record.checkOut).toHours()
            else 0
        }
    }
}
