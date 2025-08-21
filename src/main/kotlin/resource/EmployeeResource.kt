package resource

import model.Employee
import service.EmployeeService
import org.slf4j.LoggerFactory
import javax.ws.rs.*
import javax.ws.rs.core.MediaType
import javax.ws.rs.core.Response

@Path("/employees")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
class EmployeeResource(private val employeeService: EmployeeService) {

    private val logger = LoggerFactory.getLogger(EmployeeResource::class.java)

    // Create new employee
    @POST
    fun createEmployee(emp: Employee): Response {
        logger.trace("Entering createEmployee with employee={}", emp)
        return try {
            val created = employeeService.createEmployee(emp)
            logger.info("Employee created successfully, id={}", created.empId)
            Response.status(Response.Status.CREATED).entity(created).build()
        } catch (e: IllegalArgumentException) {
            logger.warn("Validation failed while creating employee: {}", e.message)
            Response.status(Response.Status.BAD_REQUEST)
                .entity(mapOf("error" to e.message))
                .build()
        } catch (e: Exception) {
            logger.error("Unexpected error while creating employee", e)
            Response.serverError()
                .entity(mapOf("error" to "Internal server error"))
                .build()
        }.also { logger.trace("Exiting createEmployee") }
    }

    // Get employee by ID
    @GET
    @Path("/{id}")
    fun getEmployee(@PathParam("id") id: Int): Response {
        val emp = employeeService.getEmployee(id)
        return if (emp != null) Response.ok(emp).build()
        else Response.status(Response.Status.NOT_FOUND).build()
    }

    // List all employees
    @GET
    fun listEmployees(): List<Employee> = employeeService.listEmployees()

    // Delete employee by ID
//    @DELETE
//    @Path("/{id}")
//    fun deleteEmployee(@PathParam("id") id: Int): Response {
//        return if (employeeService.deleteEmployee(id)) Response.noContent().build()
//        else Response.status(Response.Status.NOT_FOUND).build()
//    }
    @DELETE
    @Path("/{id}")
    fun deleteEmployee(@PathParam("id") id: Int): Response {
        return try {
            val deleted = employeeService.deleteEmployee(id)
            if (deleted) {
                Response.noContent().build()
            } else {
                logger.warn("Attempted to delete non-existing employee with id=$id")
                Response.status(Response.Status.NOT_FOUND).build()
            }
        } catch (e: Exception) {
            logger.error("Error deleting employee with id=$id", e)
            Response.serverError()
                .entity(mapOf("error" to "Internal server error"))
                .build()
        }
    }

}
