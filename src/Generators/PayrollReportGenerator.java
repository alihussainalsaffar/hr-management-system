package Generators;

import hr_administration_system.*;
import java.io.*;
import java.time.LocalDate;
import java.util.ArrayList;
import javax.swing.JOptionPane;

public class PayrollReportGenerator {

    private HR_Administration hr;
    private LocalDate currentDate = LocalDate.now();
    private String reportContent;
    private double totalFortnightSalaryAllDepartments;

    public PayrollReportGenerator(HR_Administration hrAdmin) {
        this.hr = hrAdmin;
        generateReport();
    }

    /**
     * Name: generateReport
     *
     * @author Abdelrahman Musa Purpose: Generates a payroll report with
     * departments, employee salaries, and totals.
     *
     * Input: None Output: None Effect: Writes a formatted payroll report to
     * 'payroll.txt'.
     *
     * @param none
     * @return void
     */
    public void generateReport() {
        reportContent = "PayRoll Report\nIssue Date: " + currentDate + "\n\n";
        totalFortnightSalaryAllDepartments = 0;
        ArrayList<Department> departmentsList = hr.getDepartments();

        if (departmentsList != null) {
            for (Department department : departmentsList) {
                reportContent += "Department name : " + department.getName() + "\n";
                reportContent += "Department id : " + department.getDepID() + "\n";
                double totalFortnightSalaryDepartment = 0;

                if (department.getEmployees() != null && !department.getEmployees().isEmpty()) {
                    for (Employee employee : department.getEmployees()) {
                        double employeeFortnightSalary = calculateFornightlyPay(employee.getAnnualSalary());
                        reportContent += "Employee id : " + employee.getEmpID() + "\n";
                        reportContent += "Employee name : " + employee.getFname() + " " + employee.getLname() + "\n";
                        reportContent += "Employee fortnight salary : $" + String.format("%,.2f", employeeFortnightSalary) + "\n";
                        totalFortnightSalaryDepartment += employeeFortnightSalary;
                    }
                    reportContent += "\nTotal fortnight salary : $" + String.format("%,.2f", totalFortnightSalaryDepartment) + "\n\n";
                    totalFortnightSalaryAllDepartments += totalFortnightSalaryDepartment;
                } else {
                    reportContent += "No employees in this department.\n\n";
                }
            }
            reportContent += "\nTotal fortnights salary for all departments: $" + String.format("%,.2f", totalFortnightSalaryAllDepartments);

            try (BufferedWriter writer = new BufferedWriter(new FileWriter("payroll.txt"))) {
                writer.write(reportContent);
                System.out.println("Payroll report generated successfully in payroll.txt");
                JOptionPane.showMessageDialog(null, "Payroll report generated successfully!", "Report Status", JOptionPane.INFORMATION_MESSAGE);
            } catch (IOException e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(null, "Error generating payroll report!", "Report Status", JOptionPane.ERROR_MESSAGE);
            }

        } else {
            reportContent += "No departments found to generate payroll report.";
            try (BufferedWriter writer = new BufferedWriter(new FileWriter("payroll.txt"))) {
                writer.write(reportContent);
                JOptionPane.showMessageDialog(null, "No departments found to generate payroll report.", "Report Status", JOptionPane.INFORMATION_MESSAGE);
            } catch (IOException e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(null, "Error writing payroll report (no departments)!", "Report Status", JOptionPane.ERROR_MESSAGE);
            }
            System.out.println("No departments found to generate payroll report.");
        }
    }

    /**
     * Name: calculateFornightlyPay
     *
     * @author Abdelrahman Musa Purpose: Calculates fortnightly salary from
     * annual salary value.
     *
     * Input: An annual salary value (double). Output: Fortnightly salary
     * (double). Effect: Returns the result of dividing annual salary by 26.
     *
     * @param none
     * @return void
     */
    public double calculateFornightlyPay(double annualSalary) {
        return annualSalary / 26;
    }
}
