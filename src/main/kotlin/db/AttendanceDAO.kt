package db

import model.Attendance
import org.jdbi.v3.core.Jdbi
import org.jdbi.v3.core.mapper.reflect.BeanMapper
import java.time.LocalDate
import java.time.LocalDateTime

class AttendanceDAO(private val jdbi: Jdbi) {

    init {
        jdbi.registerRowMapper(BeanMapper.factory(Attendance::class.java))
    }

    fun insertCheckIn(att: Attendance): Int {
        return jdbi.withHandle<Int, Exception> { handle ->
            handle.createUpdate(
                """
                INSERT INTO attendance (emp_id, check_in)
                VALUES (:empId, :checkIn)
                """
            )
                .bind("empId", att.empId)
                .bind("checkIn", att.checkIn)
                .executeAndReturnGeneratedKeys("attendance_id")
                .mapTo(Int::class.java)
                .one()
        }
    }

    fun updateCheckOut(att: Attendance): Int {
        return jdbi.withHandle<Int, Exception> { handle ->
            handle.createUpdate(
                """
                UPDATE attendance
                SET check_out = :checkOut
                WHERE attendance_id = :attendanceId
                """
            )
                .bind("checkOut", att.checkOut)
                .bind("attendanceId", att.attendanceId)
                .execute()
        }
    }

    fun findLatestOpenAttendance(empId: Int): Attendance? {
        return jdbi.withHandle<Attendance?, Exception> { handle ->
            handle.createQuery(
                """
                SELECT attendance_id AS "attendanceId",
                       emp_id AS "empId",
                       check_in AS "checkIn",
                       check_out AS "checkOut"
                FROM attendance
                WHERE emp_id = :empId AND check_out IS NULL
                ORDER BY check_in DESC
                LIMIT 1
                """
            )
                .bind("empId", empId)
                .mapTo(Attendance::class.java)
                .findOne()
                .orElse(null)
        }
    }

    fun findByEmployee(empId: Int): List<Attendance> {
        return jdbi.withHandle<List<Attendance>, Exception> { handle ->
            handle.createQuery(
                """
                SELECT attendance_id AS "attendanceId",
                       emp_id AS "empId",
                       check_in AS "checkIn",
                       check_out AS "checkOut"
                FROM attendance
                WHERE emp_id = :empId
                """
            )
                .bind("empId", empId)
                .mapTo(Attendance::class.java)
                .list()
        }
    }

    fun findByEmployeeInRange(empId: Int, from: LocalDate, to: LocalDate): List<Attendance> {
        return jdbi.withHandle<List<Attendance>, Exception> { handle ->
            handle.createQuery(
                """
                SELECT attendance_id AS "attendanceId",
                       emp_id AS "empId",
                       check_in AS "checkIn",
                       check_out AS "checkOut"
                FROM attendance
                WHERE emp_id = :empId 
                  AND DATE(check_in) >= :fromDate
                  AND DATE(check_in) <= :toDate
                """
            )
                .bind("empId", empId)
                .bind("fromDate", from)
                .bind("toDate", to)
                .mapTo(Attendance::class.java)
                .list()
        }
    }
}
