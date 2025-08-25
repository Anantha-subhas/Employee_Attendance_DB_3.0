package resource

import service.UserService
import javax.ws.rs.*
import javax.ws.rs.core.MediaType
import javax.ws.rs.core.Response

data class LoginRequest(val email: String = "", val password: String = "")
data class LoginResponse(val success: Boolean, val message: String)

@Path("/login")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
class LoginResource(private val userService: UserService) {

    @POST
    fun login(request: LoginRequest): Response {
        return if (userService.authenticate(request.email, request.password)) {
            Response.ok(LoginResponse(true, "Login successful")).build()
        } else {
            Response.status(Response.Status.UNAUTHORIZED)
                .entity(LoginResponse(false, "Invalid email or password"))
                .build()
        }
    }
}
