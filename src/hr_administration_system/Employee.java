package hr_administration_system;

import Generators.IDGenerator;
import java.io.Serializable;

public class Employee implements Serializable {

    private static final long serialVersionUID = 1L;
    private int empID;
    private String fname;
    private String lname;
    private String gender;
    private String livingAdd;
    private int payLevel;
    private double[] AnnualSalaries = {44245.75, 48670.32, 53537.35, 58891.09, 64780.20, 71258.22, 80946.95, 96336.34};

    public Employee() {
    }

    public void setIDGenerator(IDGenerator idGenerator) {
        if (this.empID == 0 && idGenerator != null) {
            this.empID = idGenerator.generateEmployeeId();
            System.out.println("Employee.setIDGenerator(): Generated new ID: " + this.empID);
        } else {
            System.out.println("Employee.setIDGenerator(): ID already set (" + this.empID + ") or generator is null.");
        }
    }

    public void setEmpID(int empID) {
        this.empID = empID;
    }

    public int getEmpID() {
        return empID;
    }

    public void setFname(String fname) {
        this.fname = fname;
    }

    public String getFname() {
        return fname;
    }

    public void setLname(String lname) {
        this.lname = lname;
    }

    public String getLname() {
        return lname;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }

    public String getGender() {
        return gender;
    }

    public void setLivingAdd(String livingAdd) {
        this.livingAdd = livingAdd;
    }

    public String getLivingAdd() {
        return livingAdd;
    }

    public double getAnnualSalary() {
        if (payLevel >= 1 && payLevel <= AnnualSalaries.length) {
            return AnnualSalaries[payLevel - 1];
        } else {
            System.err.println("Error: Invalid pay level (" + payLevel + ") for employee ID " + empID);
            return 0;
        }
    }

    public void setPayLevel(int payLevel) {
        this.payLevel = payLevel;
    }

    public int getPayLevel() {
        return payLevel;
    }

    @Override
    /**
     * Name: toString
     *
     * @author Abdelrahman Musa Purpose: Returns a string representation of the
     * employee.
     *
     * Input: None Output: Formatted string with employee details. Effect: Used
     * to display employee information in readable form.
     *
     * @param none
     * @return void
     */
    public String toString() {
        return "Employee{"
                + "fname='" + fname + '\''
                + ", lname='" + lname + '\''
                + ", gender='" + gender + '\''
                + ", empID=" + empID
                + ", livingAdd='" + livingAdd + '\''
                + ", AnnualSalary=" + getAnnualSalary()
                + ", payLevel=" + payLevel
                + '}';
    }
}
