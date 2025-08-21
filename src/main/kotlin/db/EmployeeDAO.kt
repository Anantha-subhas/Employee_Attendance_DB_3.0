package db

import model.Employee
import org.jdbi.v3.core.Jdbi
import org.jdbi.v3.core.mapper.reflect.BeanMapper
import java.util.UUID

class EmployeeDAO(private val jdbi: Jdbi) {

    init {
        // Register BeanMapper once for Employee
        jdbi.registerRowMapper(BeanMapper.factory(Employee::class.java))
    }

    // Insert employee (empId already UUID, generated in model)
    fun insert(emp: Employee) {
        jdbi.useHandle<Exception> { handle ->
            handle.createUpdate(
                """
                INSERT INTO employees (emp_id, first_name, last_name, role, department, reporting_to)
                VALUES (:empId, :firstName, :lastName, :role, :department, :reportingTo)
                """
            )
                .bindBean(emp)
                .execute()
        }
    }

    // Find employee by UUID
    fun findById(id: UUID): Employee? {
        return jdbi.withHandle<Employee?, Exception> { handle ->
            handle.createQuery(
                """
                SELECT 
                    emp_id AS "empId",
                    first_name AS "firstName",
                    last_name AS "lastName",
                    role,
                    department,
                    reporting_to AS "reportingTo"
                FROM employees
                WHERE emp_id = :id
                """
            )
                .bind("id", id)
                .mapTo(Employee::class.java)
                .findOne()
                .orElse(null)
        }
    }

    // List all employees
    fun listAll(): List<Employee> {
        return jdbi.withHandle<List<Employee>, Exception> { handle ->
            handle.createQuery(
                """
                SELECT 
                    emp_id AS "empId",
                    first_name AS "firstName",
                    last_name AS "lastName",
                    role,
                    department,
                    reporting_to AS "reportingTo"
                FROM employees
                """
            )
                .mapTo(Employee::class.java)
                .list()
        }
    }

    // Delete employee by UUID
    fun delete(id: UUID): Boolean {
        return jdbi.withHandle<Int, Exception> { handle ->
            handle.createUpdate("DELETE FROM employees WHERE emp_id = :id")
                .bind("id", id)
                .execute()
        } > 0
    }
}
