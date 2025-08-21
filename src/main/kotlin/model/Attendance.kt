package model
import java.util.UUID

import java.time.LocalDateTime

data class Attendance(
    var empId: UUID = UUID.randomUUID(), // foreign key to Employee
    var checkIn: LocalDateTime = LocalDateTime.now(),
    var checkOut: LocalDateTime? = null
) {
    var attendanceId: Int = 0 // auto-increment in DB
}
