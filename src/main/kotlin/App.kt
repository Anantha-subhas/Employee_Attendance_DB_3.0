import db.AttendanceDAO
import db.EmployeeDAO
import io.dropwizard.Application
import io.dropwizard.jdbi3.JdbiFactory
import io.dropwizard.setup.Bootstrap
import io.dropwizard.setup.Environment
import org.jdbi.v3.core.Jdbi
import resource.EmployeeResource
import resource.AttendanceResource
import service.EmployeeService
import service.AttendanceService
import com.fasterxml.jackson.module.kotlin.KotlinModule
import org.slf4j.LoggerFactory
import org.slf4j.bridge.SLF4JBridgeHandler
import resource.LoginResource
import service.UserService
import java.util.logging.LogManager
import org.eclipse.jetty.servlets.CrossOriginFilter
import javax.servlet.DispatcherType
import java.util.EnumSet

class App : Application<AppConfig>() {

    private val logger = LoggerFactory.getLogger(App::class.java)

    override fun initialize(bootstrap: Bootstrap<AppConfig>) {
        // Redirect java.util.logging (JUL) to SLF4J
        LogManager.getLogManager().reset()
        SLF4JBridgeHandler.install()
        logger.info("Application initialization complete")
    }

    override fun run(config: AppConfig, env: Environment) {
        // Register Kotlin module for Jackson
        env.objectMapper.registerModule(KotlinModule())
        logger.info("Registered Kotlin module with Jackson")

        // Enable CORS
        val cors = env.servlets().addFilter("CORS", CrossOriginFilter::class.java)
        cors.setInitParameter(CrossOriginFilter.ALLOWED_ORIGINS_PARAM, "*") // allow all origins
        cors.setInitParameter(
            CrossOriginFilter.ALLOWED_HEADERS_PARAM,
            "X-Requested-With,Content-Type,Accept,Origin,Authorization"
        )
        cors.setInitParameter(
            CrossOriginFilter.ALLOWED_METHODS_PARAM,
            "OPTIONS,GET,PUT,POST,DELETE,HEAD"
        )
        cors.setInitParameter(CrossOriginFilter.ALLOW_CREDENTIALS_PARAM, "true")
        cors.addMappingForUrlPatterns(EnumSet.allOf(DispatcherType::class.java), true, "/*")
        logger.info("CORS filter registered")

        // Create Jdbi instance
        val factory = JdbiFactory()
        val jdbi: Jdbi = factory.build(env, config.database, "postgresql")
        logger.info("Jdbi instance created and connected to PostgreSQL")

        // Create DAOs
        val employeeDao = EmployeeDAO(jdbi)
        val attendanceDao = AttendanceDAO(jdbi)
        logger.debug("DAOs initialized: EmployeeDAO, AttendanceDAO")

        // Create Services
        val employeeService = EmployeeService(employeeDao)
        val attendanceService = AttendanceService(employeeDao, attendanceDao)
        logger.debug("EmployeeService and AttendanceService created")

        // Register REST resources
        env.jersey().register(EmployeeResource(employeeService))
        env.jersey().register(AttendanceResource(attendanceService))
        env.jersey().register(LoginResource(UserService()))

        logger.info("Resources registered")
    }
}

fun main(args: Array<String>) {
    App().run(*args)
}
