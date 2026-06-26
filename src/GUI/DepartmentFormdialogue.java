package GUI;

import hr_administration_system.*;
import java.awt.*;
import java.io.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.util.ArrayList;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.table.TableColumnModel;
import javax.swing.table.TableCellRenderer;
import javax.swing.table.TableColumn;
import javax.swing.event.DocumentListener;
import javax.swing.event.DocumentEvent;
import java.awt.event.FocusEvent;
import java.awt.event.FocusAdapter;

public class DepartmentFormdialogue extends javax.swing.JFrame {

    private GUIManager gui;
    private HR_Administration hr = new HR_Administration();
    private Department selectedDepartment;
    private Employee selectedHead;
    private boolean showingAllEmployees = false;
    private DefaultTableModel departmentTableModel;
    private DefaultTableModel employeeTableModel;
    private String departmentSearchText = "";

    public DepartmentFormdialogue() throws FileNotFoundException, IOException, Exception {
        initComponents();
        centerFrameOnScreen();
        loadDepartmentsFromHR();
        updateDepartmentTable();

        departmentTableModel = (DefaultTableModel) DepTable.getModel();
        employeeTableModel = (DefaultTableModel) EmpTable.getModel();

        DepTable.getSelectionModel().addListSelectionListener(new DepartmentSelectionListener());
        EmpTable.getSelectionModel().addListSelectionListener(new EmployeeSelectionListener());

        Search_in1.setForeground(Color.GRAY);
        Search_in1.setText("Enter a Department Name");
        Search_in2.setForeground(Color.GRAY);
        Search_in2.setText("Enter an Employee Name");

        Search_in1.addFocusListener(new FocusAdapter() {
            public void focusGained(FocusEvent evt) {
                if (Search_in1.getText().equals("Enter a Department Name")) {
                    Search_in1.setText("");
                    Search_in1.setForeground(Color.BLACK);
                }
            }

            public void focusLost(FocusEvent evt) {
                if (Search_in1.getText().isEmpty()) {
                    Search_in1.setForeground(Color.GRAY);
                    Search_in1.setText("Enter a Department Name");
                    filterDepartments("");
                } else {
                    filterDepartments(Search_in1.getText());
                }
            }
        });

        Search_in2.addFocusListener(new FocusAdapter() {
            public void focusGained(FocusEvent evt) {
                if (Search_in2.getText().equals("Enter an Employee Name")) {
                    Search_in2.setText("");
                    Search_in2.setForeground(Color.BLACK);
                }
            }

            public void focusLost(FocusEvent evt) {
                if (Search_in2.getText().isEmpty()) {
                    Search_in2.setForeground(Color.GRAY);
                    Search_in2.setText("Enter an Employee Name");
                    filterEmployees("");
                } else {
                    filterEmployees(Search_in2.getText());
                }
            }
        });

        Search_in1.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                departmentSearchText = Search_in1.getText();
                filterDepartments(departmentSearchText);
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                departmentSearchText = Search_in1.getText();
                filterDepartments(departmentSearchText);
            }

            @Override
            public void changedUpdate(DocumentEvent e) {

            }
        });

        Search_in2.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                filterEmployees(Search_in2.getText());
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                filterEmployees(Search_in2.getText());
            }

            @Override
            public void changedUpdate(DocumentEvent e) {

            }
        });

        DepBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent evt) {
                showingAllEmployees = false;
                loadEmployeesForSelectedDepartment();
            }
        });

        EmpBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent evt) {
                showingAllEmployees = true;
                loadAllEmployees();
                String text = Search_in2.getText();
                if (text.equals("Enter an Employee Name") || text.isEmpty()) {
                    filterEmployees("");
                } else {
                    filterEmployees(text);
                }
            }
        });

    }

    /**
     * Name: setGuiManager
     *
     * @author Ali Alsaffar Purpose: Sets the reference to the main GUIManager
     *         for system interaction.
     *
     *         Input: GUIManager object. Output: None Effect: Links the form with
     *         the
     *         application controller for data access.
     *
     * @param none
     * @return void
     */
    public void setGuiManager(GUIManager guiManager) {
        this.gui = guiManager;
        this.hr = gui.getHRAdmin();
        System.out.println("DepartmentFormdialogue: setGuiManager() called. HR object: " + hr);
        loadDepartmentsFromHR();
        loadAllEmployees();

        DepBtn.setSelected(true);
        showingAllEmployees = false;
        loadEmployeesForSelectedDepartment();
        filterDepartments(departmentSearchText);
        filterEmployees(Search_in2.getText());

    }

    private java.util.ArrayList<Employee> getEmployeesByDepartmentId(String deptId) {
        java.util.ArrayList<Employee> result = new java.util.ArrayList<>();
        for (Department dept : hr.getDepartments()) {
            if (String.valueOf(dept.getDepID()).equals(deptId)) {
                result.addAll(dept.getEmployees());
                break;
            }
        }
        return result;
    }

    /**
     * Name: populateEmployeeTable
     *
     * @author Ali Alsaffar Purpose: Populates the employee table with data for
     *         the selected department.
     *
     *         Input: None Output: None Effect: Displays employee data in the GUI
     *         table.
     *
     * @param none
     * @return void
     */
    private void populateEmployeeTable(java.util.ArrayList<Employee> employees) {
        javax.swing.table.DefaultTableModel model = (javax.swing.table.DefaultTableModel) EmpTable.getModel();
        model.setRowCount(0);

        for (Employee emp : employees) {
            model.addRow(new Object[] {
                    emp.getEmpID(),
                    emp.getFname() + " " + emp.getLname(),
                    false
            });
        }
    }

    /**
     * Name: loadDepartmentsFromHR
     *
     * @author Ali Alsaffar Purpose: Loads departments from HR system and
     *         populates the GUI list.
     *
     *         Input: None Output: None Effect: Refreshes department list for user
     *         interaction.
     *
     * @param none
     * @return void
     */
    private void loadDepartmentsFromHR() {
        String[] columns = { "ID", "Name", "HeadOfTheDepartment", "Location" };
        departmentTableModel = new DefaultTableModel(columns, 0);
        DepTable.setModel(departmentTableModel);
        DepTable.addMouseListener(new java.awt.event.MouseAdapter() {
            /**
             * Name: mouseClicked
             *
             * @author Ali Alsaffar Purpose: Handles mouse click events on the
             *         table.
             *
             *         Input: MouseEvent. Output: None Effect: Updates selection or
             *         triggers relevant interaction.
             *
             * @param none
             * @return void
             */
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                if (!showingAllEmployees) {
                    int selectedRow = DepTable.getSelectedRow();
                    if (selectedRow != -1) {
                        String deptId = DepTable.getValueAt(selectedRow, 0).toString();
                        java.util.ArrayList<Employee> employeesInDept = DepartmentFormdialogue.this
                                .getEmployeesByDepartmentId(deptId);
                        DepartmentFormdialogue.this.populateEmployeeTable(employeesInDept);
                    }
                }
            }
        });

        departmentTableModel.setRowCount(0);

        ArrayList<Department> departments = hr.getDepartments();
        for (Department dep : departments) {
            String headName = (dep.getHeadOfDepartment() != null)
                    ? (dep.getHeadOfDepartment().getFname() + " " + dep.getHeadOfDepartment().getLname())
                    : "";
            departmentTableModel.addRow(new Object[] { dep.getDepID(), dep.getName(), headName, dep.getLocation() });
        }
        filterDepartments(departmentSearchText);
    }

    /**
     * Name: centerFrameOnScreen
     *
     * @author Ali Alsaffar Purpose: Centers the window on the screen for user
     *         convenience.
     *
     *         Input: None Output: None Effect: Adjusts window position to screen
     *         center.
     *
     * @param none
     * @return void
     */
    private void centerFrameOnScreen() {
        Dimension dimension = Toolkit.getDefaultToolkit().getScreenSize();
        int x = (int) ((dimension.getWidth() - this.getWidth()) / 2);
        int y = (int) ((dimension.getHeight() - this.getHeight()) / 2);
        this.setLocation(x, y);
    }

    /**
     * Name: filterDepartments
     *
     * @author Ali Alsaffar Purpose: Applies filters to department data based on
     *         search criteria.
     *
     *         Input: Search field input. Output: None Effect: Updates the displayed
     *         department list.
     *
     * @param none
     * @return void
     */
    private void filterDepartments(String searchText) {
        departmentTableModel.setRowCount(0);
        ArrayList<Department> departments = hr.getDepartments();
        String trimmedSearchText = searchText.trim().toLowerCase();
        for (Department dep : departments) {
            String headName = (dep.getHeadOfDepartment() != null)
                    ? (dep.getHeadOfDepartment().getFname() + " " + dep.getHeadOfDepartment().getLname()).toLowerCase()
                    : "";
            if (trimmedSearchText.isEmpty()
                    || String.valueOf(dep.getDepID()).contains(trimmedSearchText)
                    || dep.getName().toLowerCase().contains(trimmedSearchText)
                    || headName.contains(trimmedSearchText)
                    || dep.getLocation().toLowerCase().contains(trimmedSearchText)) {
                departmentTableModel
                        .addRow(new Object[] { dep.getDepID(), dep.getName(), headName, dep.getLocation() });
            }
        }
    }

    /**
     * Name: loadAllEmployees
     *
     * @author Ali Alsaffar Purpose: Loads all employees from the HR system.
     *
     *         Input: None Output: None Effect: Populates the employee table without
     *         filtering.
     *
     * @param none
     * @return void
     */
    private void loadAllEmployees() {
        String[] columns = { "ID", "Names", "Select" };
        employeeTableModel.setColumnIdentifiers(columns);
        employeeTableModel.setRowCount(0);

        ArrayList<Employee> employees = hr.getAllEmployees();
        for (Employee emp : employees) {
            employeeTableModel.addRow(new Object[] { emp.getEmpID(), emp.getFname() + " " + emp.getLname(), false });
        }

        TableColumnModel columnModel = EmpTable.getColumnModel();
        if (EmpTable.getColumnCount() < 3) {
            columnModel.addColumn(new TableColumn(2));
            columnModel.getColumn(2).setHeaderValue("Select");
            columnModel.getColumn(2).setCellRenderer(new CheckBoxRenderer());
            columnModel.getColumn(2).setCellEditor(new CheckBoxEditor());
        }
    }

    /**
     * Name: filterEmployees
     *
     * @author Ali Alsaffar Purpose: Filters the list of employees shown based
     *         on user input.
     *
     *         Input: Text field content. Output: None Effect: Narrows down employee
     *         list in GUI.
     *
     * @param none
     * @return void
     */
    private void filterEmployees(String searchText) {
        employeeTableModel.setRowCount(0);
        ArrayList<Employee> employees = (showingAllEmployees) ? hr.getAllEmployees()
                : (selectedDepartment != null ? selectedDepartment.getEmployees() : new ArrayList<>());
        String trimmedSearchText = searchText.trim().toLowerCase();

        for (Employee emp : employees) {
            if (trimmedSearchText.isEmpty()
                    || String.valueOf(emp.getEmpID()).contains(trimmedSearchText)
                    || (emp.getFname() + " " + emp.getLname()).toLowerCase().contains(trimmedSearchText)) {
                employeeTableModel
                        .addRow(new Object[] { emp.getEmpID(), emp.getFname() + " " + emp.getLname(), false });
            }
        }

        TableColumnModel columnModel = EmpTable.getColumnModel();
        if (EmpTable.getColumnCount() < 3) {
            columnModel.addColumn(new TableColumn(2));
            columnModel.getColumn(2).setHeaderValue("Select");
            columnModel.getColumn(2).setCellRenderer(new CheckBoxRenderer());
            columnModel.getColumn(2).setCellEditor(new CheckBoxEditor());
        } else if (EmpTable.getColumnCount() == 3) {
            columnModel.getColumn(2).setCellRenderer(new CheckBoxRenderer());
            columnModel.getColumn(2).setCellEditor(new CheckBoxEditor());
        }
    }

    /**
     * Name: loadEmployeesForSelectedDepartment
     *
     * @author Ali Alsaffar Purpose: Loads employees assigned to the currently
     *         selected department.
     *
     *         Input: Selected department from list. Output: None Effect: Updates
     *         the
     *         employee table accordingly.
     *
     * @param none
     * @return void
     */
    private void loadEmployeesForSelectedDepartment() {
        employeeTableModel.setRowCount(0);
        if (selectedDepartment != null) {
            for (Employee emp : selectedDepartment.getEmployees()) {
                employeeTableModel
                        .addRow(new Object[] { emp.getEmpID(), emp.getFname() + " " + emp.getLname(), false });
            }
        }

        TableColumnModel columnModel = EmpTable.getColumnModel();
        if (EmpTable.getColumnCount() < 3) {
            columnModel.addColumn(new TableColumn(2));
            columnModel.getColumn(2).setHeaderValue("Select");
            columnModel.getColumn(2).setCellRenderer(new CheckBoxRenderer());
            columnModel.getColumn(2).setCellEditor(new CheckBoxEditor());
        } else if (EmpTable.getColumnCount() == 3) {
            columnModel.getColumn(2).setCellRenderer(new CheckBoxRenderer());
            columnModel.getColumn(2).setCellEditor(new CheckBoxEditor());
        }
    }

    /**
     * Name: updateDepartmentTable
     *
     * @author Ali Alsaffar Purpose: Updates the GUI table with current
     *         department data.
     *
     *         Input: None Output: None Effect: Ensures department data displayed is
     *         up-to-date.
     *
     * @param none
     * @return void
     */
    private void updateDepartmentTable() {
        DefaultTableModel model = (DefaultTableModel) DepTable.getModel();
        model.setRowCount(0);

        for (Department dept : hr.getDepartments()) {
            model.addRow(new Object[] { dept.getDepID(), dept.getName(), dept.getLocation() });
        }
    }

    /**
     * Name: serializeDataViaGUI
     *
     * @author Ali Alsaffar Purpose: Serializes all system data triggered via
     *         the GUI.
     *
     *         Input: None Output: None Effect: Saves application state to file.
     *
     * @param none
     * @return void
     */
    private void serializeDataViaGUI() {
        if (gui != null) {
            gui.serializeData();
        }
    }

    private class DepartmentSelectionListener implements ListSelectionListener {

        @Override
        /**
         * Name: valueChanged
         *
         * @author Ali Alsaffar Purpose: Responds to changes in selection lists
         *         or tables.
         *
         *         Input: Selection change event. Output: None Effect: Updates GUI or
         *         internal states based on selection.
         *
         * @param none
         * @return void
         */
        public void valueChanged(ListSelectionEvent event) {
            if (!event.getValueIsAdjusting()) {
                int selectedRow = DepTable.getSelectedRow();
                if (selectedRow != -1) {
                    int departmentId = (int) departmentTableModel.getValueAt(selectedRow, 0);
                    selectedDepartment = hr.getDepartments().stream()
                            .filter(dep -> dep.getDepID() == departmentId)
                            .findFirst()
                            .orElse(null);
                    if (selectedDepartment != null) {
                        Name_in.setText(selectedDepartment.getName());
                        Location_in.setText(selectedDepartment.getLocation());
                        Head_in.setText((selectedDepartment.getHeadOfDepartment() != null)
                                ? selectedDepartment.getHeadOfDepartment().getFname() + " "
                                        + selectedDepartment.getHeadOfDepartment().getLname()
                                : "");
                        if (!showingAllEmployees) {
                            loadEmployeesForSelectedDepartment();
                            filterEmployees(Search_in2.getText());
                        }

                    } else {
                        selectedDepartment = null;
                    }
                    if (!showingAllEmployees) {
                        employeeTableModel.setRowCount(0);
                    }

                }
            }
        }
    }

    private class EmployeeSelectionListener implements ListSelectionListener {

        @Override
        public void valueChanged(ListSelectionEvent event) {
            if (!event.getValueIsAdjusting()) {
                int selectedRow = EmpTable.getSelectedRow();
                if (selectedRow != -1) {
                    int employeeId = (int) employeeTableModel.getValueAt(selectedRow, 0);
                    selectedHead = hr.getAllEmployees().stream()
                            .filter(emp -> emp.getEmpID() == employeeId)
                            .findFirst()
                            .orElse(null);
                    if (selectedHead != null) {
                        Head_in.setText(selectedHead.getFname() + " " + selectedHead.getLname());
                    }
                }
            }
        }
    }

    class CheckBoxRenderer implements TableCellRenderer {

        JCheckBox checkBox = new JCheckBox();

        /**
         * Name: getTableCellRendererComponent
         *
         * @author Ali Alsaffar Purpose: Returns a renderer component for a
         *         specific cell.
         *
         *         Input: Table cell properties. Output: Component. Effect: Controls how
         *         a table cell is displayed.
         *
         * @param none
         * @return void
         */
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus,
                int row, int column) {
            checkBox.setSelected((value != null && (Boolean) value));
            checkBox.setHorizontalAlignment(JCheckBox.CENTER);
            return checkBox;
        }
    }

    class CheckBoxEditor extends DefaultCellEditor {

        JCheckBox checkBox = new JCheckBox();
        private boolean currentValue;

        public CheckBoxEditor() {
            super(new JCheckBox());
            checkBox.setHorizontalAlignment(JCheckBox.CENTER);
        }

        /**
         * Name: getTableCellEditorComponent
         *
         * @author Ali Alsaffar Purpose: Returns an editor component for a
         *         specific table cell.
         *
         *         Input: Table cell properties. Output: Component. Effect: Allows
         *         editing table cell contents.
         *
         * @param none
         * @return void
         */
        public Component getTableCellEditorComponent(JTable table, Object value,
                boolean isSelected, int row, int column) {
            currentValue = (value != null && (Boolean) value);
            checkBox.setSelected(currentValue);
            return checkBox;
        }

        /**
         * Name: getCellEditorValue
         *
         * @author Ali Alsaffar Purpose: Fetches the value entered in a table
         *         cell editor.
         *
         *         Input: None Output: Object (cell value). Effect: Returns edited value
         *         from GUI component.
         *
         * @param none
         * @return void
         */
        public Object getCellEditorValue() {
            return checkBox.isSelected();
        }
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated
    // <editor-fold defaultstate="collapsed" desc="Generated
    // <editor-fold defaultstate="collapsed" desc="Generated
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        buttonGroup1 = new javax.swing.ButtonGroup();
        MainPnl = new javax.swing.JPanel();
        Title_lbl = new javax.swing.JLabel();
        Name_lbl = new javax.swing.JLabel();
        Name_in = new javax.swing.JTextField();
        Location_lbl = new javax.swing.JLabel();
        Location_in = new javax.swing.JTextField();
        Head_lbl = new javax.swing.JLabel();
        Head_in = new javax.swing.JTextField();
        AddDepBtn = new javax.swing.JButton();
        DelDepBtn = new javax.swing.JButton();
        AssignHeadBtn = new javax.swing.JButton();
        EditDepBtn = new javax.swing.JButton();
        MainMenubtn = new javax.swing.JButton();
        TablesPnl = new javax.swing.JPanel();
        DepBtn = new javax.swing.JRadioButton();
        EmpBtn = new javax.swing.JRadioButton();
        RemoveEmpFromDepBtn = new javax.swing.JButton();
        AddEmpToDepBtn = new javax.swing.JButton();
        Search_in1 = new javax.swing.JTextField();
        Search_lbl1 = new javax.swing.JLabel();
        Search_lbl2 = new javax.swing.JLabel();
        Search_in2 = new javax.swing.JTextField();
        TableScroll1 = new javax.swing.JScrollPane();
        DepTable = new javax.swing.JTable();
        TableScroll2 = new javax.swing.JScrollPane();
        EmpTable = new javax.swing.JTable();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setSize(new java.awt.Dimension(0, 0));

        getContentPane().setBackground(new java.awt.Color(0, 51, 102));
        MainPnl.setBackground(new java.awt.Color(0, 0, 102));

        Title_lbl.setFont(new java.awt.Font("Segoe UI Variable", 1, 24)); // NOI18N
        Title_lbl.setForeground(new java.awt.Color(255, 255, 255));
        Title_lbl.setText("Departments");

        Name_lbl.setFont(new java.awt.Font("Segoe UI Variable", 1, 18)); // NOI18N
        Name_lbl.setForeground(new java.awt.Color(255, 255, 255));
        Name_lbl.setText("Name");

        Name_in.setBackground(new java.awt.Color(255, 255, 255));
        Name_in.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        Name_in.setForeground(new java.awt.Color(0, 0, 0));

        Location_lbl.setFont(new java.awt.Font("Segoe UI Variable", 1, 18)); // NOI18N
        Location_lbl.setForeground(new java.awt.Color(255, 255, 255));
        Location_lbl.setText("Location");

        Location_in.setBackground(new java.awt.Color(255, 255, 255));
        Location_in.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        Location_in.setForeground(new java.awt.Color(0, 0, 0));

        Head_lbl.setFont(new java.awt.Font("Segoe UI Variable", 1, 18)); // NOI18N
        Head_lbl.setForeground(new java.awt.Color(255, 255, 255));
        Head_lbl.setText("Head");

        Head_in.setBackground(new java.awt.Color(255, 255, 255));
        Head_in.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        Head_in.setForeground(new java.awt.Color(0, 0, 0));

        AddDepBtn.setBackground(new java.awt.Color(102, 153, 255));
        AddDepBtn.setFont(new java.awt.Font("Segoe UI Variable", 1, 18)); // NOI18N
        AddDepBtn.setForeground(new java.awt.Color(0, 0, 0));
        AddDepBtn.setText("Add Department");
        AddDepBtn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                AddDepBtnActionPerformed(evt);
            }
        });

        DelDepBtn.setBackground(new java.awt.Color(102, 153, 255));
        DelDepBtn.setFont(new java.awt.Font("Segoe UI Variable", 1, 18)); // NOI18N
        DelDepBtn.setForeground(new java.awt.Color(0, 0, 0));
        DelDepBtn.setText("Delete Department");
        DelDepBtn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                DelDepBtnActionPerformed(evt);
            }
        });

        AssignHeadBtn.setBackground(new java.awt.Color(102, 153, 255));
        AssignHeadBtn.setFont(new java.awt.Font("Segoe UI Variable", 1, 18)); // NOI18N
        AssignHeadBtn.setForeground(new java.awt.Color(0, 0, 0));
        AssignHeadBtn.setText("Assign Department Head");
        AssignHeadBtn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                AssignHeadBtnActionPerformed(evt);
            }
        });

        EditDepBtn.setBackground(new java.awt.Color(102, 153, 255));
        EditDepBtn.setFont(new java.awt.Font("Segoe UI Variable", 1, 18)); // NOI18N
        EditDepBtn.setForeground(new java.awt.Color(0, 0, 0));
        EditDepBtn.setText("Edit Department");
        EditDepBtn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                EditDepBtnActionPerformed(evt);
            }
        });

        MainMenubtn.setBackground(new java.awt.Color(102, 153, 255));
        MainMenubtn.setFont(new java.awt.Font("Segoe UI Variable", 1, 18)); // NOI18N
        MainMenubtn.setForeground(new java.awt.Color(0, 0, 0));
        MainMenubtn.setText("Return to Main Menu");
        MainMenubtn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                MainMenubtnActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout MainPnlLayout = new javax.swing.GroupLayout(MainPnl);
        MainPnl.setLayout(MainPnlLayout);
        MainPnlLayout.setHorizontalGroup(
            MainPnlLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(MainPnlLayout.createSequentialGroup()
                .addGroup(MainPnlLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(MainPnlLayout.createSequentialGroup()
                        .addGap(74, 74, 74)
                        .addGroup(MainPnlLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(DelDepBtn, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(EditDepBtn, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(Name_lbl, javax.swing.GroupLayout.PREFERRED_SIZE, 97, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(Location_lbl, javax.swing.GroupLayout.PREFERRED_SIZE, 97, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(Head_lbl, javax.swing.GroupLayout.PREFERRED_SIZE, 97, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(Name_in)
                            .addComponent(Location_in)
                            .addComponent(AddDepBtn, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(Head_in)
                            .addComponent(AssignHeadBtn, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(MainMenubtn, javax.swing.GroupLayout.PREFERRED_SIZE, 361, javax.swing.GroupLayout.PREFERRED_SIZE)))
                    .addGroup(MainPnlLayout.createSequentialGroup()
                        .addGap(175, 175, 175)
                        .addComponent(Title_lbl, javax.swing.GroupLayout.PREFERRED_SIZE, 147, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap(65, Short.MAX_VALUE))
        );
        MainPnlLayout.setVerticalGroup(
            MainPnlLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(MainPnlLayout.createSequentialGroup()
                .addGap(21, 21, 21)
                .addComponent(Title_lbl, javax.swing.GroupLayout.PREFERRED_SIZE, 51, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(Name_lbl, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(Name_in, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(Location_lbl, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(Location_in, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(30, 30, 30)
                .addComponent(AddDepBtn, javax.swing.GroupLayout.PREFERRED_SIZE, 35, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(EditDepBtn, javax.swing.GroupLayout.PREFERRED_SIZE, 35, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(DelDepBtn, javax.swing.GroupLayout.PREFERRED_SIZE, 35, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(22, 22, 22)
                .addComponent(Head_lbl, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(Head_in, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(AssignHeadBtn, javax.swing.GroupLayout.PREFERRED_SIZE, 35, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 65, Short.MAX_VALUE)
                .addComponent(MainMenubtn, javax.swing.GroupLayout.PREFERRED_SIZE, 38, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(29, 29, 29))
        );

        TablesPnl.setBackground(new java.awt.Color(204, 255, 204));

        DepBtn.setBackground(new java.awt.Color(102, 153, 255));
        buttonGroup1.add(DepBtn);
        DepBtn.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        DepBtn.setForeground(new java.awt.Color(0, 0, 0));
        DepBtn.setText("Department");
        DepBtn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                DepBtnActionPerformed(evt);
            }
        });

        EmpBtn.setBackground(new java.awt.Color(102, 153, 255));
        buttonGroup1.add(EmpBtn);
        EmpBtn.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        EmpBtn.setForeground(new java.awt.Color(0, 0, 0));
        EmpBtn.setText("Employees");

        RemoveEmpFromDepBtn.setBackground(new java.awt.Color(102, 153, 255));
        RemoveEmpFromDepBtn.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        RemoveEmpFromDepBtn.setForeground(new java.awt.Color(0, 0, 0));
        RemoveEmpFromDepBtn.setText("Remove Employee/s to department");
        RemoveEmpFromDepBtn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                RemoveEmpFromDepBtnActionPerformed(evt);
            }
        });

        AddEmpToDepBtn.setBackground(new java.awt.Color(102, 153, 255));
        AddEmpToDepBtn.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        AddEmpToDepBtn.setForeground(new java.awt.Color(0, 0, 0));
        AddEmpToDepBtn.setText("Add Employee/s to department");
        AddEmpToDepBtn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                AddEmpToDepBtnActionPerformed(evt);
            }
        });

        Search_in1.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        Search_in1.setText(" Enter a Department Name");

        Search_lbl1.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        Search_lbl1.setForeground(new java.awt.Color(0, 0, 0));
        Search_lbl1.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        Search_lbl1.setText("Search");

        Search_lbl2.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        Search_lbl2.setForeground(new java.awt.Color(0, 0, 0));
        Search_lbl2.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        Search_lbl2.setText("Search");

        Search_in2.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        Search_in2.setText(" Enter an Employee Name");

        DepTable.setBackground(new java.awt.Color(205, 252, 165));
        DepTable.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "ID", "Names", "HeadOfTheDepartment", "Location"
            }
        ));
        TableScroll1.setViewportView(DepTable);

        EmpTable.setBackground(new java.awt.Color(205, 252, 165));
        EmpTable.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null},
                {null, null},
                {null, null},
                {null, null},
                {null, null},
                {null, null},
                {null, null},
                {null, null},
                {null, null},
                {null, null},
                {null, null},
                {null, null},
                {null, null},
                {null, null},
                {null, null},
                {null, null}
            },
            new String [] {
                "ID", "Names"
            }
        ));
        TableScroll2.setViewportView(EmpTable);

        javax.swing.GroupLayout TablesPnlLayout = new javax.swing.GroupLayout(TablesPnl);
        TablesPnl.setLayout(TablesPnlLayout);
        TablesPnlLayout.setHorizontalGroup(
            TablesPnlLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(TableScroll1)
            .addComponent(TableScroll2)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, TablesPnlLayout.createSequentialGroup()
                .addGroup(TablesPnlLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(Search_lbl2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(Search_lbl1, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(javax.swing.GroupLayout.Alignment.LEADING, TablesPnlLayout.createSequentialGroup()
                        .addContainerGap()
                        .addGroup(TablesPnlLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(DepBtn, javax.swing.GroupLayout.DEFAULT_SIZE, 139, Short.MAX_VALUE)
                            .addComponent(EmpBtn, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))))
                .addGroup(TablesPnlLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(TablesPnlLayout.createSequentialGroup()
                        .addGap(41, 41, 41)
                        .addComponent(AddEmpToDepBtn)
                        .addGap(35, 35, 35)
                        .addComponent(RemoveEmpFromDepBtn))
                    .addGroup(TablesPnlLayout.createSequentialGroup()
                        .addGap(7, 7, 7)
                        .addComponent(Search_in1, javax.swing.GroupLayout.PREFERRED_SIZE, 622, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, TablesPnlLayout.createSequentialGroup()
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(Search_in2, javax.swing.GroupLayout.PREFERRED_SIZE, 622, javax.swing.GroupLayout.PREFERRED_SIZE))))
        );
        TablesPnlLayout.setVerticalGroup(
            TablesPnlLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(TablesPnlLayout.createSequentialGroup()
                .addGroup(TablesPnlLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(Search_in1, javax.swing.GroupLayout.DEFAULT_SIZE, 40, Short.MAX_VALUE)
                    .addComponent(Search_lbl1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(TableScroll1, javax.swing.GroupLayout.PREFERRED_SIZE, 254, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGroup(TablesPnlLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(TablesPnlLayout.createSequentialGroup()
                        .addGap(13, 13, 13)
                        .addComponent(DepBtn, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(EmpBtn, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(TablesPnlLayout.createSequentialGroup()
                        .addGap(27, 27, 27)
                        .addGroup(TablesPnlLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(AddEmpToDepBtn, javax.swing.GroupLayout.PREFERRED_SIZE, 33, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(RemoveEmpFromDepBtn, javax.swing.GroupLayout.PREFERRED_SIZE, 33, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(0, 0, Short.MAX_VALUE)))
                .addGap(18, 18, 18)
                .addGroup(TablesPnlLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(Search_in2)
                    .addComponent(Search_lbl2, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(TableScroll2, javax.swing.GroupLayout.PREFERRED_SIZE, 427, javax.swing.GroupLayout.PREFERRED_SIZE))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(MainPnl, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(TablesPnl, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(MainPnl, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(TablesPnl, javax.swing.GroupLayout.PREFERRED_SIZE, 0, Short.MAX_VALUE)
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    /**
     * Name: EditDepBtnActionPerformed
     *
     * @author Ali Alsaffar Purpose: Triggered when the Edit Department button
     *         is clicked.
     *
     *         Input: Action event. Output: None Effect: Updates selected
     *         department's
     *         details.
     *
     * @param none
     * @return void
     */
    private void EditDepBtnActionPerformed(java.awt.event.ActionEvent evt) {// GEN-FIRST:event_EditDepBtnActionPerformed
        if (selectedDepartment != null) {
            String name = Name_in.getText();
            String location = Location_in.getText();

            if (name.isEmpty() || location.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Department name and location are required.", "Input Error",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }
            int confirm = JOptionPane.showConfirmDialog(this,
                    "Are you sure you want to update this department's information?", "Confirmation",
                    JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                String comparison = "Department updated successfully!\n\n"
                        + "Old Data:\n"
                        + "Name: " + selectedDepartment.getName() + "\n"
                        + "Location: " + selectedDepartment.getLocation() + "\n\n"
                        + "New Data:\n"
                        + "Name: " + name + "\n"
                        + "Location: " + location;

                selectedDepartment.setName(name);
                selectedDepartment.setLocation(location);
                updateDepartmentTable();
                serializeDataViaGUI();
                JOptionPane.showMessageDialog(this, comparison, "Update Successful", JOptionPane.INFORMATION_MESSAGE);
                Name_in.setText("");
                Location_in.setText("");
                DepTable.clearSelection();
                selectedDepartment = null;
            }
        } else {
            JOptionPane.showMessageDialog(this, "Please select a department to edit.", "Selection Required",
                    JOptionPane.WARNING_MESSAGE);
        }
    }// GEN-LAST:event_EditDepBtnActionPerformed

    /**
     * Name: DepBtnActionPerformed
     *
     * @author Ali Alsaffar Purpose: Handles a department-related action
     *         triggered via a button.
     *
     *         Input: Action event. Output: None Effect: Processes
     *         department-specific
     *         GUI logic.
     *
     * @param none
     * @return void
     */
    private void DepBtnActionPerformed(java.awt.event.ActionEvent evt) {// GEN-FIRST:event_DepBtnActionPerformed
        // Handled in the ActionListener
    }// GEN-LAST:event_DepBtnActionPerformed

    /**
     * Name: AddEmpToDepBtnActionPerformed
     *
     * @author Ali Alsaffar Purpose: Triggered when adding an employee to a
     *         department.
     *
     *         Input: Action event. Output: None Effect: Links employee to selected
     *         department.
     *
     * @param none
     * @return void
     */
    private void AddEmpToDepBtnActionPerformed(java.awt.event.ActionEvent evt) {// GEN-FIRST:event_AddEmpToDepBtnActionPerformed
        if (selectedDepartment == null) {
            JOptionPane.showMessageDialog(this, "Please select a department first.", "Selection Required",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (!showingAllEmployees) {
            JOptionPane.showMessageDialog(this, "Please select 'Employees' radio button to add employees.",
                    "Mode Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        DefaultTableModel empTableModel = (DefaultTableModel) EmpTable.getModel();
        if (EmpTable.isEditing()) {
            EmpTable.getCellEditor().stopCellEditing();
        }
        ArrayList<Employee> employeesToAdd = new ArrayList<>();

        for (int i = 0; i < empTableModel.getRowCount(); i++) {
            Boolean isSelected = (Boolean) empTableModel.getValueAt(i, 2);
            if (isSelected != null && isSelected) {
                int employeeIdToAdd = (int) empTableModel.getValueAt(i, 0);
                Employee employeeToAdd = hr.getAllEmployees().stream()
                        .filter(emp -> emp.getEmpID() == employeeIdToAdd)
                        .findFirst()
                        .orElse(null);

                if (employeeToAdd != null) {
                    boolean isInAnyDepartment = hr.getDepartments().stream()
                            .anyMatch(dep -> dep.getEmployees().contains(employeeToAdd));

                    if (isInAnyDepartment) {
                        JOptionPane.showMessageDialog(this,
                                "Employee " + employeeToAdd.getFname() + " " + employeeToAdd.getLname()
                                        + " must be in no Department.",
                                "Invalid Assignment",
                                JOptionPane.ERROR_MESSAGE);
                        return;
                    } else {
                        employeesToAdd.add(employeeToAdd);
                    }
                }
            }
        }

        for (Employee emp : employeesToAdd) {
            selectedDepartment.addEmployee(emp);
            System.out.println("Added " + emp.getFname() + " to " + selectedDepartment.getName());
        }

        for (int i = 0; i < empTableModel.getRowCount(); i++) {
            empTableModel.setValueAt(false, i, 2);
        }

        loadEmployeesForSelectedDepartment();
        serializeDataViaGUI();
        JOptionPane.showMessageDialog(this, "Selected employees added to " + selectedDepartment.getName() + ".",
                "Employees Added", JOptionPane.INFORMATION_MESSAGE);
    }// GEN-LAST:event_AddEmpToDepBtnActionPerformed

    /**
     * Name: RemoveEmpFromDepBtnActionPerformed
     *
     * @author Ali Alsaffar Purpose: Triggered when removing an employee from a
     *         department.
     *
     *         Input: Action event. Output: None Effect: Removes employee from
     *         department's list.
     *
     * @param none
     * @return void
     */
    private void RemoveEmpFromDepBtnActionPerformed(java.awt.event.ActionEvent evt) {// GEN-FIRST:event_RemoveEmpFromDepBtnActionPerformed
        if (selectedDepartment == null) {
            JOptionPane.showMessageDialog(this, "Please select a department first.", "Selection Required",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (showingAllEmployees) {
            JOptionPane.showMessageDialog(this, "Please select 'Department' radio button to remove employees.",
                    "Mode Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        DefaultTableModel empTableModel = (DefaultTableModel) EmpTable.getModel();
        if (EmpTable.isEditing()) {
            EmpTable.getCellEditor().stopCellEditing();
        }
        ArrayList<Employee> employeesToRemove = new ArrayList<>();

        for (int i = 0; i < empTableModel.getRowCount(); i++) {
            Boolean isSelected = (Boolean) empTableModel.getValueAt(i, 2);
            if (isSelected != null && isSelected) {
                int employeeIdToRemove = (int) empTableModel.getValueAt(i, 0);
                Employee employeeToRemove = hr.getAllEmployees().stream()
                        .filter(emp -> emp.getEmpID() == employeeIdToRemove)
                        .findFirst()
                        .orElse(null);

                if (employeeToRemove != null && selectedDepartment.getEmployees().contains(employeeToRemove)) {
                    employeesToRemove.add(employeeToRemove);
                }
            }
        }

        for (Employee emp : employeesToRemove) {
            if (selectedDepartment.getHeadOfDepartment() != null &&
                    selectedDepartment.getHeadOfDepartment().equals(emp)) {
                selectedDepartment.setHeadOfDepartment(null);
                System.out.println("Unassigned " + emp.getFname() + " as department head.");
            }
            selectedDepartment.removeEmployee(emp);
            System.out.println("Removed " + emp.getFname() + " from " + selectedDepartment.getName());
        }

        for (int i = 0; i < empTableModel.getRowCount(); i++) {
            empTableModel.setValueAt(false, i, 2);
        }

        loadDepartmentsFromHR();
        loadEmployeesForSelectedDepartment();
        serializeDataViaGUI();
        JOptionPane.showMessageDialog(this,
                "Selected employees removed from " + selectedDepartment.getName() + ".",
                "Employees Removed", JOptionPane.INFORMATION_MESSAGE);
    }// GEN-LAST:event_RemoveEmpFromDepBtnActionPerformed

    /**
     * Name: MainMenubtnActionPerformed
     *
     * @author Ali Alsaffar Purpose: Navigates user back to the main menu.
     *
     *         Input: Action event. Output: None Effect: Closes department form and
     *         shows main menu.
     *
     * @param none
     * @return void
     */
    private void MainMenubtnActionPerformed(java.awt.event.ActionEvent evt) {// GEN-FIRST:event_MainMenubtnActionPerformed
        dispose();
        gui.showMainMenuForm(true);
    }// GEN-LAST:event_MainMenubtnActionPerformed

    /**
     * Name: AddDepBtnActionPerformed
     *
     * @author Ali Alsaffar Purpose: Triggered to add a new department to the
     *         system.
     *
     *         Input: Action event. Output: None Effect: Creates and stores new
     *         department.
     *
     * @param none
     * @return void
     */
    private void AddDepBtnActionPerformed(java.awt.event.ActionEvent evt) {// GEN-FIRST:event_AddDepBtnActionPerformed
        String name = Name_in.getText();
        String location = Location_in.getText();

        if (name.isEmpty() || location.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Department name and location are required.", "Input Error",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to add this new department?",
                "Confirmation", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            Department newDep = new Department();
            newDep.setIDGenerator(gui.getIdGenerator());
            newDep.setName(name);
            newDep.setLocation(location);

            hr.addDepartment(newDep);

            JOptionPane.showMessageDialog(this, "Department added successfully.", "Success",
                    JOptionPane.INFORMATION_MESSAGE);

            System.out.println("Total Departments: " + hr.getDepartments().size());

            loadDepartmentsFromHR();
            Search_in1.setText("");
            filterDepartments("");
            serializeDataViaGUI();

            Name_in.setText("");
            Location_in.setText("");
        }
    }// GEN-LAST:event_AddDepBtnActionPerformed

    /**
     * Name: DelDepBtnActionPerformed
     *
     * @author Ali Alsaffar Purpose: Triggered to delete the selected
     *         department.
     *
     *         Input: Action event. Output: None Effect: Removes department from
     *         system
     *         if no employees exist.
     *
     * @param none
     * @return void
     */
    private void DelDepBtnActionPerformed(java.awt.event.ActionEvent evt) {// GEN-FIRST:event_DelDepBtnActionPerformed
        int selectedRow = DepTable.getSelectedRow();
        if (selectedRow != -1) {
            DefaultTableModel model = (DefaultTableModel) DepTable.getModel();
            int departmentIdToDelete = (int) model.getValueAt(selectedRow, 0);
            Department departmentToDelete = hr.getDepartments().stream()
                    .filter(dep -> dep.getDepID() == departmentIdToDelete)
                    .findFirst()
                    .orElse(null);

            if (departmentToDelete != null) {
                int confirm = JOptionPane.showConfirmDialog(this,
                        "Are you sure you want to delete department: " + departmentToDelete.getName() + "?",
                        "Confirmation", JOptionPane.YES_NO_OPTION);
                if (confirm == JOptionPane.YES_OPTION) {
                    hr.getDepartments().remove(departmentToDelete);
                    loadDepartmentsFromHR();
                    serializeDataViaGUI();
                    JOptionPane.showMessageDialog(this, "Department deleted successfully.", "Success",
                            JOptionPane.INFORMATION_MESSAGE);
                    Name_in.setText("");
                    Location_in.setText("");
                    DepTable.clearSelection();
                    selectedDepartment = null;
                }
            } else {
                JOptionPane.showMessageDialog(this, "Error: Department not found.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        } else {
            JOptionPane.showMessageDialog(this, "Please select a department to delete.", "Selection Required",
                    JOptionPane.WARNING_MESSAGE);
        }
    }// GEN-LAST:event_DelDepBtnActionPerformed

    /**
     * Name: AssignHeadBtnActionPerformed
     *
     * @author Ali Alsaffar Purpose: Assigns a selected employee as the head of
     *         a department.
     *
     *         Input: Action event. Output: None Effect: Updates department to
     *         reflect
     *         new head assignment.
     *
     * @param none
     * @return void
     */
    private void AssignHeadBtnActionPerformed(java.awt.event.ActionEvent evt) {// GEN-FIRST:event_AssignHeadBtnActionPerformed
        if (!DepBtn.isSelected()) {
            JOptionPane.showMessageDialog(this,
                    "You must select a Department radio button to assign head. Head must be in the same department.",
                    "Department Not Selected",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }
        if (selectedDepartment != null && selectedHead != null) {
            selectedDepartment.setHeadOfDepartment(selectedHead);
            loadDepartmentsFromHR();
            serializeDataViaGUI();
            JOptionPane.showMessageDialog(this, selectedHead.getFname() + " " + selectedHead.getLname()
                    + " is now the head of " + selectedDepartment.getName() + ".", "Head Assigned",
                    JOptionPane.INFORMATION_MESSAGE);
            Head_in.setText("");
            selectedHead = null;
            DepTable.clearSelection();
        } else {
            JOptionPane.showMessageDialog(this, "Please select a department and an employee to assign as head.",
                    "Selection Required", JOptionPane.WARNING_MESSAGE);
        }
    }// GEN-LAST:event_AssignHeadBtnActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton AddDepBtn;
    private javax.swing.JButton AddEmpToDepBtn;
    private javax.swing.JButton AssignHeadBtn;
    private javax.swing.JButton DelDepBtn;
    private javax.swing.JRadioButton DepBtn;
    private javax.swing.JTable DepTable;
    private javax.swing.JButton EditDepBtn;
    private javax.swing.JRadioButton EmpBtn;
    private javax.swing.JTable EmpTable;
    private javax.swing.JTextField Head_in;
    private javax.swing.JLabel Head_lbl;
    private javax.swing.JTextField Location_in;
    private javax.swing.JLabel Location_lbl;
    private javax.swing.JButton MainMenubtn;
    private javax.swing.JPanel MainPnl;
    private javax.swing.JTextField Name_in;
    private javax.swing.JLabel Name_lbl;
    private javax.swing.JButton RemoveEmpFromDepBtn;
    private javax.swing.JTextField Search_in1;
    private javax.swing.JTextField Search_in2;
    private javax.swing.JLabel Search_lbl1;
    private javax.swing.JLabel Search_lbl2;
    private javax.swing.JScrollPane TableScroll1;
    private javax.swing.JScrollPane TableScroll2;
    private javax.swing.JPanel TablesPnl;
    private javax.swing.JLabel Title_lbl;
    private javax.swing.ButtonGroup buttonGroup1;
    // End of variables declaration//GEN-END:variables
}
