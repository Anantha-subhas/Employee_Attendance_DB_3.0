package resource

import org.slf4j.LoggerFactory
import model.Attendance
import model.Employee
import service.EmployeeService
import java.time.LocalDate
import javax.ws.rs.*
import javax.ws.rs.core.MediaType
import javax.ws.rs.core.Response

@Path("/employees")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
class EmployeeResource(private val employeeService: EmployeeService) {

    private val logger = LoggerFactory.getLogger(EmployeeResource::class.java)
    // Employee APIs
    @POST
    fun createEmployee(emp: Employee): Response {
        logger.trace("Entering createEmployee with employee={}", emp)
        return try {
            val created = employeeService.createEmployee(emp)
            logger.info("Employee created successfully, id={}", created.empId)
            Response.status(Response.Status.CREATED).entity(created).build()
        } catch (e: IllegalArgumentException) {
            logger.warn("Validation failed while creating employee: {}", e.message)
            Response.status(Response.Status.BAD_REQUEST).entity(mapOf("error" to e.message)).build()
        } catch (e: Exception) {
            logger.error("Unexpected error while creating employee", e)
            Response.serverError().entity(mapOf("error" to "Internal server error")).build()
        }.also {
            logger.trace("Exiting createEmployee")
        }
    }

    @GET
    @Path("/{id}")
    fun getEmployee(@PathParam("id") id: Int): Response {
        val emp = employeeService.getEmployee(id)
        return if (emp != null) Response.ok(emp).build()
        else Response.status(Response.Status.NOT_FOUND).build()
    }

    @GET
    fun listEmployees(): List<Employee> = employeeService.listEmployees()

    @DELETE
    @Path("/{id}")
    fun deleteEmployee(@PathParam("id") id: Int): Response {
        return if (employeeService.deleteEmployee(id)) Response.noContent().build()
        else Response.status(Response.Status.NOT_FOUND).build()
    }

    // Attendance APIs
    // 1. Check-in
    @POST
    @Path("/{id}/attendance/checkin")
    fun checkIn(@PathParam("id") empId: Int, attendance: Attendance): Response {
        return try {
            val saved = employeeService.checkIn(empId, attendance.checkIn)
            Response.status(Response.Status.CREATED).entity(saved).build()
        } catch (e: IllegalArgumentException) {
            Response.status(Response.Status.BAD_REQUEST).entity(mapOf("error" to e.message)).build()
        }
    }

    // 2. Check-out
    @POST
    @Path("/{id}/attendance/checkout")
    fun checkOut(@PathParam("id") empId: Int, attendance: Attendance): Response {
        return try {
            val saved = employeeService.checkOut(empId, attendance.checkOut)
            Response.ok(saved).build()
        } catch (e: IllegalArgumentException) {
            Response.status(Response.Status.BAD_REQUEST).entity(mapOf("error" to e.message)).build()
        }
    }

    // 3. Total working hours (all time)
    @GET
    @Path("/{id}/attendance/hours")
    fun getTotalWorkingHours(@PathParam("id") empId: Int): Response {
        val hours = employeeService.getTotalWorkingHours(empId)
        return Response.ok(mapOf("empId" to empId, "totalHours" to hours)).build()
    }

    // 4. Summarize working hours from -> to
    @GET
    @Path("/{id}/attendance/hours-range")
    fun getWorkingHoursInRange(
        @PathParam("id") empId: Int,
        @QueryParam("from") from: String,
        @QueryParam("to") to: String
    ): Response {
        return try {
            val fromDate = LocalDate.parse(from)
            val toDate = LocalDate.parse(to)
            val hours = employeeService.getWorkingHoursInRange(empId, fromDate, toDate)
            Response.ok(
                mapOf(
                    "empId" to empId,
                    "from" to from,
                    "to" to to,
                    "totalHours" to hours
                )
            ).build()
        } catch (e: Exception) {
            Response.status(Response.Status.BAD_REQUEST).entity(mapOf("error" to e.message)).build()
        }
    }
}
