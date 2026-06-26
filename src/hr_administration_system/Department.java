package hr_administration_system;

import Generators.IDGenerator;
import java.io.Serializable;
import java.util.ArrayList;

public class Department implements Serializable {

    private static final long serialVersionUID = 1L;

    private transient IDGenerator iDGenerator;
    private String name;
    private String location;
    private int depID;
    private Employee headOfDepartment;

    private ArrayList<Employee> employees = new ArrayList<>();
    private int headOfTheDepartmentID;

    public Department() {
    }

    public void setIDGenerator(IDGenerator generator) {
        this.iDGenerator = generator;
        if (this.depID == 0 && generator != null) {
            this.depID = iDGenerator.generateDepartmentID();
            System.out.println("Department.setIDGenerator(): Generated new ID: " + this.depID);
        } else {
            System.out.println("Department.setIDGenerator(): ID already set (" + this.depID + ") or generator is null.");
        }

    }

    /**
     * Name: addEmployee
     *
     * @author Faisal Alasfoor Purpose: Adds an employee to the department's
     * employee list.
     *
     * Input: Employee object. Output: None Effect: Links the employee to the
     * department and stores them in the list.
     *
     * @param none
     * @return void
     */
    public void addEmployee(Employee emp) {
        employees.add(emp);
    }

    /**
     * Name: alterEmpDet
     *
     * @author Faisal Alasfoor Purpose: Alters details of an employee within the
     * department.
     *
     * Input: Updated employee details. Output: None Effect: Modifies the data
     * of an employee stored in the department.
     *
     * @param none
     * @return void
     */
    public void alterEmpDet(Employee emp, String fname, String lname, String gender,
            String livingAdd, Integer payLevel) {
        if (fname != null) {
            emp.setFname(fname);
        }
        if (lname != null) {
            emp.setLname(lname);
        }
        if (gender != null) {
            emp.setGender(gender);
        }
        if (livingAdd != null) {
            emp.setLivingAdd(livingAdd);
        }
        if (payLevel != null) {
            emp.setPayLevel(payLevel);
        }
    }

    /**
     * Name: assignHeadOfDep
     *
     * @author Faisal Alasfoor Purpose: Assigns the specified employee as the
     * head of the department.
     *
     * Input: Employee object. Output: None Effect: Updates the department's
     * head reference.
     *
     * @param none
     * @return void
     */
    public void assignHeadOfDep(Employee emp) {
        this.headOfTheDepartmentID = emp.getEmpID();
        this.headOfDepartment = emp;
    }

    /**
     * Name: deleteEmployee
     *
     * @author Faisal Alasfoor Purpose: Deletes the specified employee from the
     * department.
     *
     * Input: Employee ID or reference. Output: None Effect: Removes the
     * employee from the list and updates data.
     *
     * @param none
     * @return void
     */
    public void deleteEmployee(Employee emp) {
        employees.remove(emp);
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public String getLocation() {
        return location;
    }

    public void setDepID(int depID) {
        this.depID = depID;
    }

    public int getDepID() {
        return depID;
    }

    public int getHeadOfTheDepartmentID() {
        return headOfTheDepartmentID;
    }

    public void setHeadOfTheDepartmentID(int headOfTheDepartmentID) {
        this.headOfTheDepartmentID = headOfTheDepartmentID;
    }

    public Employee getHeadOfDepartment() {
        return headOfDepartment;
    }

    public void setHeadOfDepartment(Employee headOfDepartment) {
        this.headOfDepartment = headOfDepartment;
        if (headOfDepartment != null) {
            this.headOfTheDepartmentID = headOfDepartment.getEmpID();
        } else {
            this.headOfTheDepartmentID = 0;
        }
    }

    /**
     * Name: removeEmployee
     *
     * @author Faisal Alasfoor Purpose: Removes an employee from the department
     * without deleting them from the system.
     *
     * Input: Employee object. Output: None Effect: Unlinks the employee from
     * the department.
     *
     * @param none
     * @return void
     */
    public void removeEmployee(Employee employee) {
        this.employees.remove(employee);
    }

    public ArrayList<Employee> getEmployees() {
        return employees;
    }

    @Override
    /**
     * Name: toString
     *
     * @author Faisal Alasfoor Purpose: Returns a string representation of the
     * department.
     *
     * Input: None Output: Formatted string. Effect: Used to display department
     * details in readable form.
     *
     * @param none
     * @return void
     */
    public String toString() {
        return "Department{"
                + "name='" + name + '\''
                + ", location='" + location + '\''
                + ", depID=" + depID
                + ", employees=" + employees
                + ", headOfTheDepartmentID=" + headOfTheDepartmentID
                + ", headOfDepartment=" + (headOfDepartment != null ? headOfDepartment.getFname() + " " + headOfDepartment.getLname() : "null")
                + '}';
    }
}
