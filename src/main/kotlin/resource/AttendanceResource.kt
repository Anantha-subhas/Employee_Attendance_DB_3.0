package resource

import model.Attendance
import service.AttendanceService
import java.time.LocalDate
import java.util.UUID
import javax.ws.rs.*
import javax.ws.rs.core.MediaType
import javax.ws.rs.core.Response

@Path("/attendance")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
class AttendanceResource(private val attendanceService: AttendanceService) {

    // Check-in
    @POST
    @Path("/{empId}/checkin")
    fun checkIn(@PathParam("empId") empId: UUID, attendance: Attendance): Response {
        return try {
            val saved = attendanceService.checkIn(empId, attendance.checkIn)
            Response.status(Response.Status.CREATED).entity(saved).build()
        } catch (e: IllegalArgumentException) {
            Response.status(Response.Status.BAD_REQUEST)
                .entity(mapOf("error" to e.message))
                .build()
        }
    }

    // Check-out
    @POST
    @Path("/{empId}/checkout")
    fun checkOut(@PathParam("empId") empId: UUID, attendance: Attendance): Response {
        return try {
            val saved = attendanceService.checkOut(empId, attendance.checkOut)
            Response.ok(saved).build()
        } catch (e: IllegalArgumentException) {
            Response.status(Response.Status.BAD_REQUEST)
                .entity(mapOf("error" to e.message))
                .build()
        }
    }

    // Total working hours
    @GET
    @Path("/{empId}/hours")
    fun getTotalWorkingHours(@PathParam("empId") empId: UUID): Response {
        val hours = attendanceService.getTotalWorkingHours(empId)
        return Response.ok(mapOf("empId" to empId, "totalHours" to hours)).build()
    }

    // Working hours in date range
    @GET
    @Path("/{empId}/hours-range")
    fun getWorkingHoursInRange(
        @PathParam("empId") empId: UUID,
        @QueryParam("from") from: String,
        @QueryParam("to") to: String
    ): Response {
        return try {
            val fromDate = LocalDate.parse(from)
            val toDate = LocalDate.parse(to)
            val hours = attendanceService.getWorkingHoursInRange(empId, fromDate, toDate)
            Response.ok(
                mapOf(
                    "empId" to empId,
                    "from" to from,
                    "to" to to,
                    "totalHours" to hours
                )
            ).build()
        } catch (e: Exception) {
            Response.status(Response.Status.BAD_REQUEST)
                .entity(mapOf("error" to e.message))
                .build()
        }
    }
}
