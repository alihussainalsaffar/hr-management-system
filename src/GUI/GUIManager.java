package GUI;

import Generators.IDGenerator;
import Generators.PayrollReportGenerator;
import hr_administration_system.Department;
import hr_administration_system.Employee;
import hr_administration_system.HR_Administration;
import java.io.*;
import java.util.ArrayList;

public class GUIManager {

    private HR_Administration hrAdmin = new HR_Administration();
    private static final String STARTUP_FILE = "startup.txt";
    private IDGenerator idGenerator = new IDGenerator();
    private static final String ID_GENERATOR_FILE = "id_generator.dat";

    public GUIManager() {
        loadIdGenerator();
        loadStartupData();
        System.out.println("Number of departments in HRAdmin after startup: " + hrAdmin.getDepartments().size()); 
        if (!hrAdmin.getDepartments().isEmpty()) {
            System.out.println("First department loaded: " + hrAdmin.getDepartments().get(0)); 
            if (!hrAdmin.getDepartments().get(0).getEmployees().isEmpty()) {
                System.out.println("First employee in first department: " + hrAdmin.getDepartments().get(0).getEmployees().get(0)); 
            }
        }
    }

    /**
     * Name: loadIdGenerator
     *
     * @author Ali Alsaffar Purpose: Attempts to load a serialized IDGenerator
     * object from file.
     *
     * Input: None Output: None Effect: Loads ID generator if file exists, else
     * keeps default and logs error.
     *
     * @param none
     * @return void
     */
    private void loadIdGenerator() {
        File idFile = new File(ID_GENERATOR_FILE);
        if (idFile.exists()) {
            try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(idFile))) {
                idGenerator = (IDGenerator) ois.readObject();
            } catch (IOException | ClassNotFoundException e) {
                System.err.println("Error loading ID generator, using default: " + e.getMessage());
            }
        }
    }

    /**
     * Name: saveIdGenerator
     *
     * @author Ali Alsaffar Purpose: Serializes the IDGenerator object and saves
     * it to file.
     *
     * Input: None Output: None Effect: Saves ID generator to maintain
     * continuity between sessions.
     *
     * @param none
     * @return void
     */
    private void saveIdGenerator() {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(ID_GENERATOR_FILE))) {
            oos.writeObject(idGenerator);
        } catch (IOException e) {
            System.err.println("Error saving ID generator: " + e.getMessage());
        }
    }

    /**
     * Name: loadStartupData
     *
     * @author Ali Abdulla Purpose: Initializes system from startup file if no
     * serialized data exists.
     *
     * Input: None Output: None Effect: Populates departments and employees from
     * startup.txt and serializes data.
     *
     * @param none
     * @return void
     */
    private void loadStartupData() {
        File startupFile = new File(STARTUP_FILE);
        System.out.println("Checking startup file: " + startupFile.getAbsolutePath() + ", exists=" + startupFile.exists() + ", length=" + startupFile.length() + ", hasSerialized=" + hasSerializedData());
        if (startupFile.exists() && startupFile.length() > 0 && !hasSerializedData()) {
            try (BufferedReader br = new BufferedReader(new FileReader(startupFile))) {
                System.out.println("Attempting to load startup data.");
                int numDepartments = Integer.parseInt(br.readLine().trim());
                System.out.println("Number of departments to load: " + numDepartments);
                for (int i = 0; i < numDepartments; i++) {
                    String deptName = br.readLine().trim();
                    String deptLocation = br.readLine().trim();
                    Department newDept = new Department();
                    newDept.setIDGenerator(idGenerator);
                    newDept.setName(deptName);
                    newDept.setLocation(deptLocation);
                    hrAdmin.addDepartment(newDept);
                    System.out.println("Loaded department: " + newDept);
                    int numEmployees = Integer.parseInt(br.readLine().trim());
                    System.out.println("Number of employees in " + deptName + ": " + numEmployees);
                    for (int j = 0; j < numEmployees; j++) {
                        String fName = br.readLine().trim();
                        String lName = br.readLine().trim();
                        String gender = br.readLine().trim();
                        String address = br.readLine().trim();
                        String payLevelStr = br.readLine().trim();

                        try {
                            int payLevel = Integer.parseInt(payLevelStr);
                            Employee newEmp = new Employee();
                            newEmp.setIDGenerator(idGenerator);
                            newEmp.setFname(fName);
                            newEmp.setLname(lName);
                            newEmp.setGender(gender);
                            newEmp.setLivingAdd(address);
                            newEmp.setPayLevel(payLevel);
                            hrAdmin.addEmployee(newEmp);
                            newDept.addEmployee(newEmp);
                            System.out.println("Loaded employee: " + newEmp + " into " + deptName);
                        } catch (NumberFormatException e) {
                            System.err.println("Error parsing pay level... skipping employee.");
                            for (int k = 0; k < 4; k++) {
                                if (br.ready()) {
                                    br.readLine();
                                }
                            }
                        }
                    }
                }
                System.out.println("Startup data loading completed.");
                serializeData();
            } catch (IOException | NumberFormatException e) {
                System.err.println("Error loading startup data: " + e.getMessage());
                e.printStackTrace();
            }
        } else if (hasSerializedData()) {
            deserializeData();
            System.out.println("Serialized data loaded.");
        } else {
            System.out.println("No startup data to load or serialized data found.");
        }
    }

    /**
     * Name: hasSerializedData
     *
     * @author Ali Alsaffar Purpose: Checks if serialized data files exist and
     * are non-empty.
     *
     * Input: None Output: Boolean Effect: Returns true if system can be
     * initialized from saved state.
     *
     * @param none
     * @return void
     */
    private boolean hasSerializedData() {
        File dataFile = new File("employees.dat");
        return dataFile.exists() && dataFile.length() > 0;
    }

    /**
     * Name: serializeData
     *
     * @author Ali Alsaffar Purpose: Serializes HR admin data and ID generator
     * to disk.
     *
     * Input: None Output: None Effect: Ensures current data state is saved to
     * disk.
     *
     * @param none
     * @return void
     */
    public void serializeData() {
        File dataFile = new File("employees.dat");
        try (FileOutputStream fileOut = new FileOutputStream(dataFile); ObjectOutputStream out = new ObjectOutputStream(fileOut)) {
            out.writeObject(hrAdmin.getDepartments());
            out.writeObject(hrAdmin.getAllEmployees());
            out.writeObject(idGenerator);
            System.out.println("Data serialized successfully.");
            System.out.println("Number of employees serialized: " + hrAdmin.getAllEmployees().size());
        } catch (IOException e) {
            System.err.println("Error serializing data: " + e.getMessage());
        }
    }

    /**
     * Name: deserializeData
     *
     * @author Ali Alsaffar Purpose: Loads HR admin data and ID generator from
     * disk.
     *
     * Input: None Output: None Effect: Restores application state from
     * previously saved files.
     *
     * @param none
     * @return void
     */
    private void deserializeData() {
        File dataFile = new File("employees.dat");
        try (FileInputStream fileIn = new FileInputStream(dataFile); ObjectInputStream in = new ObjectInputStream(fileIn)) {
            hrAdmin.setDepartments((ArrayList<Department>) in.readObject());
            hrAdmin.setAllEmployees((ArrayList<Employee>) in.readObject());
            idGenerator = (IDGenerator) in.readObject();

            for (Department dept : hrAdmin.getDepartments()) {
                dept.setIDGenerator(idGenerator);
                int headID = dept.getHeadOfTheDepartmentID();
                if (headID != 0) {
                    for (Employee emp : hrAdmin.getAllEmployees()) {
                        if (emp.getEmpID() == headID) {
                            dept.setHeadOfDepartment(emp);
                            break;
                        }
                    }
                }
                for (Employee emp : dept.getEmployees()) {
                    emp.setIDGenerator(idGenerator);
                    System.out.println("Deserialize (in department): Employee ID after setting generator: " + emp.getEmpID());
                }
            }
            for (Employee emp : hrAdmin.getAllEmployees()) {
                emp.setIDGenerator(idGenerator);
                System.out.println("Deserialize (all employees): Employee ID after setting generator: " + emp.getEmpID());
            }
            System.out.println("Data deserialized successfully.");
            System.out.println("Number of Employees after deserialization: " + hrAdmin.getAllEmployees().size());
            if (hrAdmin.getAllEmployees().size() > 0) {
                System.out.println("First Employee: " + hrAdmin.getAllEmployees().get(0));
            }

        } catch (IOException | ClassNotFoundException e) {
            System.err.println("Error deserializing data: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Name: getHRAdmin
     *
     * @author Ali Abdulla Purpose: Returns reference to the HR_Administration
     * instance.
     *
     * Input: None Output: HR_Administration object Effect: Provides access to
     * core business logic.
     *
     * @param none
     * @return void
     */
    public HR_Administration getHRAdmin() {
        return hrAdmin;
    }

    /**
     * Name: launchApplication
     *
     * @author Abdelrahman Musa Purpose: Begins application execution including
     * loading data and displaying GUI.
     *
     * Input: None Output: None Effect: Launches app, loads state, and shows
     * main menu.
     *
     * @param none
     * @return void
     */
    public void launchApplication() {
        showMainMenuForm(true);
    }

    /**
     * Name: showEmloyeeForm
     *
     * @author Faisal Alasfoor Purpose: Opens the Employee form GUI.
     *
     * Input: None Output: None Effect: Allows managing employee data.
     *
     * @param none
     * @return void
     */
    public void showEmloyeeForm(boolean visible) {
        try {
            EmployeeFormdialogue employeeForm = new EmployeeFormdialogue();
            employeeForm.setGuiManager(this);
            employeeForm.setVisible(visible);
        } catch (FileNotFoundException s) {
            System.out.println(s.getMessage());
        } catch (IOException e) {
            System.out.println(e);
        } catch (Exception f) {
            System.out.println(f);
        }
    }

    /**
     * Name: showDepartmentForm
     *
     * @author Faisal Alasfoor Purpose: Opens the Department form GUI.
     *
     * Input: None Output: None Effect: Allows managing department data.
     *
     * @param none
     * @return void
     */
    public void showDepartmentForm(boolean visible) {
        try {
            DepartmentFormdialogue departmentForm = new DepartmentFormdialogue();
            departmentForm.setGuiManager(this);
            departmentForm.setVisible(visible);
        } catch (FileNotFoundException s) {
            System.out.println(s.getMessage());
        } catch (IOException e) {
            System.out.println(e);
        } catch (Exception f) {
            System.out.println(f);
        }
    }

    /**
     * Name: showMainMenuForm
     *
     * @author Faisal Alasfoor Purpose: Opens the main menu GUI.
     *
     * Input: None Output: None Effect: Navigates user to the main menu screen.
     *
     * @param none
     * @return void
     */
    public void showMainMenuForm(boolean visible) {
        MainMenuFormdialogue mainMenuForm = new MainMenuFormdialogue();
        mainMenuForm.setGuiManager(this);
        mainMenuForm.setVisible(visible);
    }

    /**
     * Name: generatePayrollReport
     *
     * @author Faisal Alasfoor Purpose: Triggers the payroll report generation
     * process.
     *
     * Input: None Output: None Effect: Produces a text-based report with
     * employee salaries.
     *
     * @param none
     * @return void
     */
    public void generatePayrollReport() {
        new PayrollReportGenerator(hrAdmin);
    }

    /**
     * Name: exitApplication
     *
     * @author Abdelrahman Musa Purpose: Saves current data and exits the
     * program.
     *
     * Input: None Output: None Effect: Preserves session state and safely
     * closes app.
     *
     * @param none
     * @return void
     */
    public void exitApplication() {
        serializeData();
        saveIdGenerator();
        System.exit(0);
    }

    /**
     * Name: setHrAdmin
     *
     * @author Ali Abdulla Purpose: Sets the HR_Administration object.
     *
     * Input: HR_Administration object Output: None Effect: Links GUI to the
     * core system logic.
     *
     * @param none
     * @return void
     */
    public void setHrAdmin(HR_Administration hrAdmin) {
        this.hrAdmin = hrAdmin;
    }

    /**
     * Name: getIdGenerator
     *
     * @author Ali Alsaffar Purpose: Returns the IDGenerator object.
     *
     * Input: None Output: IDGenerator object Effect: Used to generate unique
     * employee and department IDs.
     *
     * @param none
     * @return void
     */
    public IDGenerator getIdGenerator() {
        return idGenerator;
    }
}
