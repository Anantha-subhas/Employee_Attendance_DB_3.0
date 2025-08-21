package service

import db.EmployeeDAO
import model.Employee

class EmployeeService(private val employeeDao: EmployeeDAO) {

    // Create employee
    fun createEmployee(emp: Employee): Employee {
        require(emp.firstName.isNotBlank()) { "First name cannot be blank" }
        require(emp.lastName.isNotBlank()) { "Last name cannot be blank" }
        require(emp.role.isNotBlank()) { "Role cannot be blank" }
        require(emp.department.isNotBlank()) { "Department cannot be blank" }

        val id = employeeDao.insert(emp)
        emp.empId = id
        return emp
    }

    // Get employee by ID
    fun getEmployee(id: Int): Employee? = employeeDao.findById(id)

    // List all employees
    fun listEmployees(): List<Employee> = employeeDao.listAll()

    // Delete employee
    fun deleteEmployee(id: Int): Boolean {
        require(id > 0) { "Employee id must be positive" }
        return employeeDao.delete(id)
    }
}
