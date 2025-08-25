### Working of employee-attendance

When the application starts, Dropwizard boots up on top of Jetty, which is the embedded HTTP server responsible for handling all incoming HTTP requests and responses

client → Jetty → Jersey → Resource → Service → DAO → Jdbi → Database

then it first initializes logging by redirecting Java’s default logging to SLF4J, ensuring all logs are consistent and structured. 
The Jackson Kotlin module is registered for proper JSON serialization and deserialization of Kotlin data classes. 



The system then sets up CORS (Cross-Origin Resource Sharing) to allow requests from any origin, making the API accessible from frontend clients like React . 

Next, a Jdbi instance is created to handle database operations, and two Data Access Objects (EmployeeDAO and AttendanceDAO) are initialized to interact with employee and attendance tables.

Business logic is encapsulated in the EmployeeService and AttendanceService, which rely on the DAOs for CRUD operations. 

The application exposes REST endpoints through Dropwizard resources: EmployeeResource for managing employee data, AttendanceResource for handling check-in/check-out and attendance tracking, and LoginResource for user authentication via UserService.

This setup provides a full workflow where users can log in, employees can be managed, and attendance can be recorded and retrieved, with all requests properly logged and handled via a structured API layer.


the data factory is handled by the JdbiFactory class, which acts as a helper to create database connections.

 When the application runs, a new JdbiFactory is created and its build() method is called with the Dropwizard environment, the database configuration from AppConfig, and the database name (in this case "postgresql").

 This step initializes the Jdbi instance by reading the connection details (URL, username, password, driver) from the configuration file and binding it to the application’s lifecycle through the environment. 

 Once initialized, this Jdbi instance is passed into your DAOs (EmployeeDAO and AttendanceDAO), which in turn provide a clean interface for database queries. 
 The DAOs are then used by the services, ensuring that all database operations flow through a properly initialized and managed connection.




## Features

- Employee Management
Create, read, update, delete employee records.
Assign departments and reporting managers.

- Attendance Management
Check-in and check-out functionality.
Track total working hours per employee.
summarize the work.

- Authentication,
Basic login system with LoginResource and UserService.

- Database,
PostgreSQL backend
Connection pooling via DatasourceFactory (configurable in config.yml).

## Database Flow

### DAO Layer

EmployeeDAO.kt & AttendanceDAO.kt handle database queries.

### Service Layer

EmployeeService.kt, AttendanceService.kt contain business logic.

### Resource Layer

Exposes REST endpoints through Dropwizard:

EmployeeResource.kt → Employee endpoints

AttendanceResource.kt → Attendance endpoints

LoginResource.kt → Authentication endpoints

### Connection Pool

Managed via DatasourceFactory from config.yml.
AtomicInteger or pool tracks available connections to prevent exceeding DB limits.