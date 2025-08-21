package model

import java.util.UUID

data class Employee(
    var firstName: String = "",
    var lastName: String = "",
    var role: String = "",
    var department: String = "",
    var reportingTo: String? = null
) {
    var empId: UUID = UUID.randomUUID() // UUID instead of Int
}
