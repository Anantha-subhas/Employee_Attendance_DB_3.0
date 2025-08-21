import db.AttendanceDAO
import db.EmployeeDAO
import io.dropwizard.Application
import io.dropwizard.jdbi3.JdbiFactory
import io.dropwizard.setup.Bootstrap
import io.dropwizard.setup.Environment
import org.jdbi.v3.core.Jdbi
import resource.EmployeeResource
import service.EmployeeService
import com.fasterxml.jackson.module.kotlin.KotlinModule
import org.slf4j.LoggerFactory
import org.slf4j.bridge.SLF4JBridgeHandler
import java.util.logging.LogManager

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

        // Create Jdbi instance
        val factory = JdbiFactory()
        val jdbi: Jdbi = factory.build(env, config.database, "postgresql")
        logger.info("Jdbi instance created and connected to PostgreSQL")

        // Create DAOs
        val employeeDao = EmployeeDAO(jdbi)
        val attendanceDao = AttendanceDAO(jdbi)
        logger.debug("DAOs initialized: EmployeeDAO, AttendanceDAO")

        // Create Service
        val employeeService = EmployeeService(employeeDao, attendanceDao)
        logger.debug("EmployeeService created")

        // Register REST resources with Service layer
        env.jersey().register(EmployeeResource(employeeService))
        logger.info("EmployeeResource registered with Jersey")
    }
}

fun main(args: Array<String>) {
    App().run(*args)
}
