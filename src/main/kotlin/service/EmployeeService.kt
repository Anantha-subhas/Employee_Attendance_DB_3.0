package service

import db.EmployeeDAO
import model.Employee
import java.util.UUID

class EmployeeService(private val employeeDao: EmployeeDAO) {

    // Create employee
    fun createEmployee(emp: Employee): Employee {
        require(emp.firstName.isNotBlank()) { "First name cannot be blank" }
        require(emp.lastName.isNotBlank()) { "Last name cannot be blank" }
        require(emp.role.isNotBlank()) { "Role cannot be blank" }
        require(emp.department.isNotBlank()) { "Department cannot be blank" }

        // emp.empId is already generated as UUID
        employeeDao.insert(emp)
        return emp
    }

    // Get employee by UUID
    fun getEmployee(id: UUID): Employee? = employeeDao.findById(id)

    // List all employees
    fun listEmployees(): List<Employee> = employeeDao.listAll()

    // Delete employee by UUID
    fun deleteEmployee(id: UUID): Boolean {
        return employeeDao.delete(id)
    }
}
