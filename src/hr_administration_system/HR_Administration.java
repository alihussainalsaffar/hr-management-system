package hr_administration_system;

import java.io.Serializable;
import java.util.ArrayList;

import Generators.IDGenerator;

public class HR_Administration implements Serializable {

    private static final long serialVersionUID = 1L;

    private ArrayList<Department> departments = new ArrayList<>();
    private ArrayList<Employee> employees = new ArrayList<>();
    private IDGenerator idGenerator = new IDGenerator();

    public ArrayList<Department> getDepartments() {
        return departments;
    }

    public void setDepartments(ArrayList<Department> departments) {
        this.departments = departments;
    }

    public ArrayList<Employee> getAllEmployees() {
        return employees;
    }

    public void setAllEmployees(ArrayList<Employee> employees) {
        this.employees = employees;
    }

    public IDGenerator getIdGenerator() {
        return idGenerator;
    }

    /**
     * Name: addDepartment
     *
     * @author Ali Alsaffar Purpose: Adds a new department to the HR system.
     *
     * Input: Department object. Output: None Effect: Stores department in the
     * internal list.
     *
     * @param none
     * @return void
     */
    public void addDepartment(Department dept) {
        if (!departments.contains(dept)) {
            departments.add(dept);
        }
    }

    /**
     * Name: addEmployee
     *
     * @author Ali Alsaffar Purpose: Adds a new employee to the HR system.
     *
     * Input: Employee object. Output: None Effect: Stores employee in the
     * internal list.
     *
     * @param none
     * @return void
     */
    public void addEmployee(Employee emp) {
        if (!employees.contains(emp)) {
            employees.add(emp);
        }
    }

    /**
     * Name: alterEmpDet
     *
     * @author Ali Abdulla Purpose: Updates an employee’s details in the HR
     * system.
     *
     * Input: Updated employee object. Output: None Effect: Replaces old
     * employee data with new values.
     *
     * @param none
     * @return void
     */
    public void alterEmpDet(Employee emp, String fName, String lName, String gender, String address, int payLevel) {
        for (Employee existingEmp : employees) {
            if (existingEmp.getEmpID() == emp.getEmpID()) {
                existingEmp.setFname(fName);
                existingEmp.setLname(lName);
                existingEmp.setGender(gender);
                existingEmp.setLivingAdd(address);
                existingEmp.setPayLevel(payLevel);
                return;
            }
        }
        System.out.println("Employee with ID " + emp.getEmpID() + " not found for update.");
    }
}
