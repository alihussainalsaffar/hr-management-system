package GUI;

import hr_administration_system.*;

import java.io.EOFException;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.util.ArrayList;
import javax.swing.event.ListSelectionListener;

import javax.swing.event.DocumentListener;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.DocumentEvent;
import javax.swing.table.DefaultTableModel;

import javax.swing.*;
import java.awt.*;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;

public class EmployeeFormdialogue extends javax.swing.JFrame {

    private final String PLACEHOLDER_TEXT = "Enter an Employee Name";
    private final Color PLACEHOLDER_COLOR = Color.GRAY;
    private final Color TEXT_COLOR = Color.BLACK;
    private boolean showingHint = true;
    private GUIManager gui;
    private HR_Administration hr;
    private Employee selectedEmployee;
    private File file = new File("employees.dat");

    public EmployeeFormdialogue() throws FileNotFoundException, IOException, Exception {
        initComponents();
        centerFrameOnScreen();
        deserializeEmployees();
        EmpTable.getSelectionModel().addListSelectionListener(new EmployeeTableSelectionListener());
        Search_in.setForeground(PLACEHOLDER_COLOR);
        Search_in.setText(PLACEHOLDER_TEXT);

        Search_in.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                if (Search_in.getText().equals(PLACEHOLDER_TEXT)) {
                    Search_in.setText("");
                    Search_in.setForeground(TEXT_COLOR);
                    showingHint = false;
                }
            }

            @Override
            public void focusLost(FocusEvent e) {
                if (Search_in.getText().isEmpty()) {
                    Search_in.setForeground(PLACEHOLDER_COLOR);
                    Search_in.setText(PLACEHOLDER_TEXT);
                    showingHint = true;
                }
            }
        });

        Search_in.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                filterEmployees();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                filterEmployees();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {

            }
        });
    }

    /**
     * Name: setGuiManager
     *
     * @author Ali Abdulla Purpose: Sets the reference to GUIManager for system
     * control access.
     *
     * Input: GUIManager object. Output: None Effect: Allows GUI components to
     * interact with system logic.
     *
     * @param none
     * @return void
     */
    public void setGuiManager(GUIManager guiManager) {
        this.gui = guiManager;
        this.hr = gui.getHRAdmin();
    }

    /**
     * Name: filterEmployees
     *
     * @author Ali Abdulla Purpose: Filters employees based on input text.
     *
     * Input: Text from search field. Output: None Effect: Displays only
     * matching employees in the table.
     *
     * @param none
     * @return void
     */
    private void filterEmployees() {
        if (Search_in != null && EmpTable != null && hr != null) {
            String searchText = Search_in.getText().toLowerCase();
            if (!searchText.equals(PLACEHOLDER_TEXT.toLowerCase()) && !searchText.isEmpty()) {
                DefaultTableModel model = (DefaultTableModel) EmpTable.getModel();
                model.setRowCount(0);

                for (Employee emp : hr.getAllEmployees()) {
                    String fullName = (emp.getFname() + " " + emp.getLname()).toLowerCase();
                    if (fullName.contains(searchText)) {
                        model.addRow(new Object[]{emp.getEmpID(), emp.getFname() + " " + emp.getLname()});
                    }
                }
            } else if (searchText.isEmpty() || searchText.equals(PLACEHOLDER_TEXT.toLowerCase())) {
                deserializeEmployees();
            }
        }
    }

    /**
     * Name: centerFrameOnScreen
     *
     * @author Ali Abdulla Purpose: Centers the form window on the screen.
     *
     * Input: None Output: None Effect: Aligns window for better visibility and
     * usability.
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
     * Name: deserializeEmployees
     *
     * @author Ali Abdulla Purpose: Loads saved employee data from serialized
     * storage.
     *
     * Input: None Output: None Effect: Restores employee data into the form.
     *
     * @param none
     * @return void
     */
    private void deserializeEmployees() {
        String[] columns = {"ID", "Name"};
        DefaultTableModel model = new DefaultTableModel(columns, 0);
        EmpTable.setModel(model);
        model.setRowCount(0);

        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file))) {
            try {
                ArrayList<Department> departments = (ArrayList<Department>) ois.readObject();
                ArrayList<Employee> employees = (ArrayList<Employee>) ois.readObject();
                System.out.println("EmployeeFormdialogue.deserializeEmployees() - Number of Employees Deserialized: "
                        + employees.size());

                for (Employee emp : employees) {
                    System.out.println("EmployeeFormdialogue.deserializeEmployees() - Adding to table: ID="
                            + emp.getEmpID() + ", Name=" + emp.getFname() + " " + emp.getLname());
                    model.addRow(new Object[]{emp.getEmpID(), emp.getFname() + " " + emp.getLname()});
                }
                if (employees.isEmpty()) {
                    System.out.println("EmployeeFormdialogue.deserializeEmployees() - employees list is empty");
                }
                model.fireTableDataChanged();
            } catch (ClassNotFoundException e) {
                e.printStackTrace();
            } catch (EOFException e) {

                System.out.println("EmployeeFormdialogue.deserializeEmployees() - EOFException");
            }
        } catch (IOException e) {
            if (file.exists() && file.length() > 0) {
                e.printStackTrace();
            }
            System.out.println("EmployeeFormdialogue.deserializeEmployees() - IOException: " + e.getMessage());
        }
    }

    /**
     * Name: populateEmployeeFields
     *
     * @author Ali Abdulla Purpose: Fills form fields with data from selected
     * employee.
     *
     * Input: Selected employee object. Output: None Effect: Populates GUI
     * fields with existing data for editing.
     *
     * @param none
     * @return void
     */
    private void populateEmployeeFields(Employee employee) {
        FName_in.setText(employee.getFname());
        LName_in.setText(employee.getLname());
        Gender_in.setSelectedItem(employee.getGender());
        Address_in.setText(employee.getLivingAdd());
        PayLevel_in.setText(String.valueOf(employee.getPayLevel()));
        selectedEmployee = employee;
    }

    private class EmployeeTableSelectionListener implements ListSelectionListener {

        @Override
        /**
         * Name: valueChanged
         *
         * @author Ali Abdulla Purpose: Handles table/list selection changes.
         *
         * Input: Selection event. Output: None Effect: Updates selected record
         * display or logic.
         *
         * @param none
         * @return void
         */
        public void valueChanged(ListSelectionEvent event) {
            if (!event.getValueIsAdjusting() && EmpTable.getSelectedRow() != -1) {
                int selectedRow = EmpTable.getSelectedRow();
                DefaultTableModel model = (DefaultTableModel) EmpTable.getModel();
                int employeeId = (int) model.getValueAt(selectedRow, 0);

                for (Employee emp : hr.getAllEmployees()) {
                    if (emp.getEmpID() == employeeId) {
                        populateEmployeeFields(emp);
                        break;
                    }
                }
            }
        }
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated
    // <editor-fold defaultstate="collapsed" desc="Generated
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        buttonGroup1 = new javax.swing.ButtonGroup();
        MainPnl = new javax.swing.JPanel();
        Title_lbl = new javax.swing.JLabel();
        FName_lbl = new javax.swing.JLabel();
        FName_in = new javax.swing.JTextField();
        LName_lbl = new javax.swing.JLabel();
        LName_in = new javax.swing.JTextField();
        Gender_lbl = new javax.swing.JLabel();
        AddEmpBtn = new javax.swing.JButton();
        EditEmpBtn = new javax.swing.JButton();
        DelEmpBtn = new javax.swing.JButton();
        MainMenuBtn = new javax.swing.JButton();
        Address_in = new javax.swing.JTextField();
        Address_lbl = new javax.swing.JLabel();
        PayLevel_in = new javax.swing.JTextField();
        PayLevel_lbl = new javax.swing.JLabel();
        Gender_in = new javax.swing.JComboBox<>();
        TablesPnl = new javax.swing.JPanel();
        Search_in = new javax.swing.JTextField();
        Search_lbl = new javax.swing.JLabel();
        TableScroll = new javax.swing.JScrollPane();
        EmpTable = new javax.swing.JTable();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setSize(new java.awt.Dimension(0, 0));

        getContentPane().setBackground(new java.awt.Color(0, 51, 102));
        MainPnl.setBackground(new java.awt.Color(0, 0, 102));

        Title_lbl.setFont(new java.awt.Font("Segoe UI Variable", 1, 24)); // NOI18N
        Title_lbl.setForeground(new java.awt.Color(255, 255, 255));
        Title_lbl.setText("Employees");

        FName_lbl.setFont(new java.awt.Font("Segoe UI Variable", 1, 18)); // NOI18N
        FName_lbl.setForeground(new java.awt.Color(255, 255, 255));
        FName_lbl.setText("First Name");

        FName_in.setBackground(new java.awt.Color(255, 255, 255));
        FName_in.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        FName_in.setForeground(new java.awt.Color(0, 0, 0));

        LName_lbl.setFont(new java.awt.Font("Segoe UI Variable", 1, 18)); // NOI18N
        LName_lbl.setForeground(new java.awt.Color(255, 255, 255));
        LName_lbl.setText("Last Name");

        LName_in.setBackground(new java.awt.Color(255, 255, 255));
        LName_in.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        LName_in.setForeground(new java.awt.Color(0, 0, 0));

        Gender_lbl.setFont(new java.awt.Font("Segoe UI Variable", 1, 18)); // NOI18N
        Gender_lbl.setForeground(new java.awt.Color(255, 255, 255));
        Gender_lbl.setText("Gender");

        AddEmpBtn.setBackground(new java.awt.Color(102, 153, 255));
        AddEmpBtn.setFont(new java.awt.Font("Segoe UI Variable", 1, 18)); // NOI18N
        AddEmpBtn.setForeground(new java.awt.Color(0, 0, 0));
        AddEmpBtn.setText("Add Employee");
        AddEmpBtn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                AddEmpBtnActionPerformed(evt);
            }
        });

        EditEmpBtn.setBackground(new java.awt.Color(102, 153, 255));
        EditEmpBtn.setFont(new java.awt.Font("Segoe UI Variable", 1, 18)); // NOI18N
        EditEmpBtn.setForeground(new java.awt.Color(0, 0, 0));
        EditEmpBtn.setText("Edit Employee");
        EditEmpBtn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                EditEmpBtnActionPerformed(evt);
            }
        });

        DelEmpBtn.setBackground(new java.awt.Color(102, 153, 255));
        DelEmpBtn.setFont(new java.awt.Font("Segoe UI Variable", 1, 18)); // NOI18N
        DelEmpBtn.setForeground(new java.awt.Color(0, 0, 0));
        DelEmpBtn.setText("Delete Employee");
        DelEmpBtn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                DelEmpBtnActionPerformed(evt);
            }
        });

        MainMenuBtn.setBackground(new java.awt.Color(102, 153, 255));
        MainMenuBtn.setFont(new java.awt.Font("Segoe UI Variable", 1, 18)); // NOI18N
        MainMenuBtn.setForeground(new java.awt.Color(0, 0, 0));
        MainMenuBtn.setText("Return to Main Menu");
        MainMenuBtn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                MainMenuBtnActionPerformed(evt);
            }
        });

        Address_in.setBackground(new java.awt.Color(255, 255, 255));
        Address_in.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        Address_in.setForeground(new java.awt.Color(0, 0, 0));

        Address_lbl.setFont(new java.awt.Font("Segoe UI Variable", 1, 18)); // NOI18N
        Address_lbl.setForeground(new java.awt.Color(255, 255, 255));
        Address_lbl.setText("Address");

        PayLevel_in.setBackground(new java.awt.Color(255, 255, 255));
        PayLevel_in.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        PayLevel_in.setForeground(new java.awt.Color(0, 0, 0));

        PayLevel_lbl.setFont(new java.awt.Font("Segoe UI Variable", 1, 18)); // NOI18N
        PayLevel_lbl.setForeground(new java.awt.Color(255, 255, 255));
        PayLevel_lbl.setText("Pay Level");

        Gender_in.setBackground(new java.awt.Color(255, 255, 255));
        Gender_in.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        Gender_in.setForeground(new java.awt.Color(0, 0, 0));
        Gender_in.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Choose a gender", "M", "F" }));

        javax.swing.GroupLayout MainPnlLayout = new javax.swing.GroupLayout(MainPnl);
        MainPnl.setLayout(MainPnlLayout);
        MainPnlLayout.setHorizontalGroup(
            MainPnlLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(MainPnlLayout.createSequentialGroup()
                .addGroup(MainPnlLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(MainPnlLayout.createSequentialGroup()
                        .addGap(175, 175, 175)
                        .addComponent(Title_lbl, javax.swing.GroupLayout.PREFERRED_SIZE, 147, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(MainPnlLayout.createSequentialGroup()
                        .addGap(74, 74, 74)
                        .addGroup(MainPnlLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(PayLevel_lbl, javax.swing.GroupLayout.PREFERRED_SIZE, 97, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(Address_lbl, javax.swing.GroupLayout.PREFERRED_SIZE, 97, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(AddEmpBtn, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(FName_lbl, javax.swing.GroupLayout.PREFERRED_SIZE, 97, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(LName_lbl, javax.swing.GroupLayout.PREFERRED_SIZE, 97, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(FName_in)
                            .addComponent(LName_in)
                            .addComponent(EditEmpBtn, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(DelEmpBtn, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(MainMenuBtn, javax.swing.GroupLayout.DEFAULT_SIZE, 361, Short.MAX_VALUE)
                            .addComponent(Address_in)
                            .addComponent(Gender_lbl, javax.swing.GroupLayout.PREFERRED_SIZE, 97, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(PayLevel_in)
                            .addComponent(Gender_in, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))))
                .addContainerGap(65, Short.MAX_VALUE))
        );
        MainPnlLayout.setVerticalGroup(
            MainPnlLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(MainPnlLayout.createSequentialGroup()
                .addGap(21, 21, 21)
                .addComponent(Title_lbl, javax.swing.GroupLayout.PREFERRED_SIZE, 51, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(FName_lbl, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(FName_in, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(LName_lbl, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(LName_in, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(Gender_lbl, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(Gender_in, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(Address_lbl, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(Address_in, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(PayLevel_lbl, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(PayLevel_in, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(26, 26, 26)
                .addComponent(AddEmpBtn, javax.swing.GroupLayout.PREFERRED_SIZE, 35, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(EditEmpBtn, javax.swing.GroupLayout.PREFERRED_SIZE, 35, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(DelEmpBtn, javax.swing.GroupLayout.PREFERRED_SIZE, 35, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(MainMenuBtn, javax.swing.GroupLayout.PREFERRED_SIZE, 38, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(29, Short.MAX_VALUE))
        );

        TablesPnl.setBackground(new java.awt.Color(204, 255, 204));

        Search_in.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        Search_in.setText("Enter Employee Name");

        Search_lbl.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        Search_lbl.setForeground(new java.awt.Color(0, 0, 0));
        Search_lbl.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        Search_lbl.setText("Search");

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
                {null, null},
                {null, null},
                {null, null}
            },
            new String [] {
                "ID", "Names"
            }
        ));
        TableScroll.setViewportView(EmpTable);

        javax.swing.GroupLayout TablesPnlLayout = new javax.swing.GroupLayout(TablesPnl);
        TablesPnl.setLayout(TablesPnlLayout);
        TablesPnlLayout.setHorizontalGroup(
            TablesPnlLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, TablesPnlLayout.createSequentialGroup()
                .addGroup(TablesPnlLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(TableScroll, javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(TablesPnlLayout.createSequentialGroup()
                        .addComponent(Search_lbl, javax.swing.GroupLayout.DEFAULT_SIZE, 144, Short.MAX_VALUE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(Search_in, javax.swing.GroupLayout.PREFERRED_SIZE, 622, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGap(0, 0, 0))
        );
        TablesPnlLayout.setVerticalGroup(
            TablesPnlLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(TablesPnlLayout.createSequentialGroup()
                .addGroup(TablesPnlLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(Search_in, javax.swing.GroupLayout.DEFAULT_SIZE, 40, Short.MAX_VALUE)
                    .addComponent(Search_lbl, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(TableScroll))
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
            .addComponent(TablesPnl, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    /**
     * Name: DelEmpBtnActionPerformed
     *
     * @author Ali Abdulla Purpose: Triggered to delete the selected employee.
     *
     * Input: Action event. Output: None Effect: Removes employee from the HR
     * system.
     *
     * @param none
     * @return void
     */

    private void DelEmpBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_DelEmpBtnActionPerformed
        JTable table = EmpTable;
        int selectedRow = table.getSelectedRow();

        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select an employee to delete from the table.", "Information", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        DefaultTableModel model = (DefaultTableModel) table.getModel();
        int employeeIdToDelete = (int) model.getValueAt(selectedRow, 0);

        int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to delete employee with ID: " + employeeIdToDelete + "?", "Confirmation", JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            Employee employeeToDelete = null;
            for (Employee emp : hr.getAllEmployees()) {
                if (emp.getEmpID() == employeeIdToDelete) {
                    employeeToDelete = emp;
                    break;
                }
            }

            if (employeeToDelete != null) {
                hr.getAllEmployees().remove(employeeToDelete);
                gui.serializeData();
                deserializeEmployees();
                JOptionPane.showMessageDialog(this, "Employee with ID: " + employeeIdToDelete + " has been deleted.", "Success", JOptionPane.INFORMATION_MESSAGE);
                FName_in.setText("");
                LName_in.setText("");
                Gender_in.setSelectedIndex(0);;
                Address_in.setText("");
                PayLevel_in.setText("");
                selectedEmployee = null;
            } else {
                JOptionPane.showMessageDialog(this, "Error: Employee with ID " + employeeIdToDelete + " not found in the system.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }//GEN-LAST:event_DelEmpBtnActionPerformed

    /**
     * Name: EditEmpBtnActionPerformed
     *
     * @author Ali Abdulla Purpose: Triggered to edit an existing employee's
     * information.
     *
     * Input: Action event. Output: None Effect: Updates employee details in the
     * system.
     *
     * @param none
     * @return void
     */
    private void EditEmpBtnActionPerformed(java.awt.event.ActionEvent evt) {// GEN-FIRST:event_EditEmpBtnActionPerformed
        if (selectedEmployee == null) {
            JOptionPane.showMessageDialog(this, "Please select an employee to edit.", "Information",
                    JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        String fName = FName_in.getText();
        String lName = LName_in.getText();
        String gender = (String) Gender_in.getSelectedItem();
        String address = Address_in.getText();
        String payLevelStr = PayLevel_in.getText();

        if (fName.isEmpty() || lName.isEmpty() || gender.isEmpty() || address.isEmpty() || payLevelStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "All fields are required.", "Input Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            int payLevel = Integer.parseInt(payLevelStr);
            if (payLevel < 1 || payLevel > 8) {
                JOptionPane.showMessageDialog(this, "Pay level must be between 1 and 8.", "Input Error",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }

            int confirm = JOptionPane.showConfirmDialog(this,
                    "Are you sure you want to update this employee's information?", "Confirmation",
                    JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                String comparison = "Employee updated successfully!\n\n"
                        + "Old Data:\n"
                        + "Name: " + selectedEmployee.getFname() + " " + selectedEmployee.getLname() + "\n"
                        + "Gender: " + selectedEmployee.getGender() + "\n"
                        + "Address: " + selectedEmployee.getLivingAdd() + "\n"
                        + "Pay Level: " + selectedEmployee.getPayLevel() + "\n\n"
                        + "New Data:\n"
                        + "Name: " + fName + " " + lName + "\n"
                        + "Gender: " + gender + "\n"
                        + "Address: " + address + "\n"
                        + "Pay Level: " + payLevelStr;
                hr.alterEmpDet(selectedEmployee, fName, lName, gender, address, payLevel);
                gui.serializeData();
                deserializeEmployees();

                JOptionPane.showMessageDialog(this, comparison, "Update Successful", JOptionPane.INFORMATION_MESSAGE);

                FName_in.setText("");
                LName_in.setText("");
                Gender_in.setSelectedIndex(0);
                Address_in.setText("");
                PayLevel_in.setText("");
                selectedEmployee = null;
            }

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Invalid pay level. Please enter a number.", "Input Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }// GEN-LAST:event_EditEmpBtnActionPerformed

    /**
     * Name: MainMenuBtnActionPerformed
     *
     * @author Ali Abdulla Purpose: Navigates back to the main menu screen.
     *
     * Input: Action event. Output: None Effect: Closes the form and shows the
     * main menu.
     *
     * @param none
     * @return void
     */
    private void MainMenuBtnActionPerformed(java.awt.event.ActionEvent evt) {// GEN-FIRST:event_jButton4ActionPerformed
        dispose();
        gui.showMainMenuForm(true);
    }

    /**
     * Name: AddEmpBtnActionPerformed
     *
     * @author Ali Abdulla Purpose: Triggered to add a new employee to the
     * system.
     *
     * Input: Action event. Output: None Effect: Creates and stores a new
     * employee.
     *
     * @param none
     * @return void
     */
    private void AddEmpBtnActionPerformed(java.awt.event.ActionEvent evt) {// GEN-FIRST:event_jButton1ActionPerformed
        String fName = FName_in.getText();
        String lName = LName_in.getText();
        String gender = (String) Gender_in.getSelectedItem();
        String address = Address_in.getText();
        String payLevelStr = PayLevel_in.getText();

        if (fName.isEmpty() || lName.isEmpty() || gender.isEmpty() || address.isEmpty() || payLevelStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "All fields are required.", "Input Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            int payLevel = Integer.parseInt(payLevelStr);
            if (payLevel < 1 || payLevel > 8) {
                JOptionPane.showMessageDialog(this, "Pay level must be between 1 and 8.", "Input Error",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }

            if (!gender.equals("M") && !gender.equals("F")) {
                JOptionPane.showMessageDialog(this, "Invalid gender. Only 'M' or 'F' is allowed.", "Input Error", JOptionPane.ERROR_MESSAGE);
                JOptionPane.showMessageDialog(this, "Failed to add employee.", "Add Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to add this new employee?",
                    "Confirmation", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                Employee newEmp = new Employee();
                newEmp.setIDGenerator(gui.getIdGenerator());
                newEmp.setFname(fName);
                newEmp.setLname(lName);
                newEmp.setGender(gender);
                newEmp.setLivingAdd(address);
                newEmp.setPayLevel(payLevel);
                hr.addEmployee(newEmp);
                System.out.println("Total Employees after add: " + hr.getAllEmployees().size());
                gui.serializeData();
                deserializeEmployees();
                FName_in.setText("");
                LName_in.setText("");
                Gender_in.setSelectedIndex(0);
                Address_in.setText("");
                PayLevel_in.setText("");
            }

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Invalid pay level. Please enter a number.", "Input Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton AddEmpBtn;
    private javax.swing.JTextField Address_in;
    private javax.swing.JLabel Address_lbl;
    private javax.swing.JButton DelEmpBtn;
    private javax.swing.JButton EditEmpBtn;
    private javax.swing.JTable EmpTable;
    private javax.swing.JTextField FName_in;
    private javax.swing.JLabel FName_lbl;
    private javax.swing.JComboBox<String> Gender_in;
    private javax.swing.JLabel Gender_lbl;
    private javax.swing.JTextField LName_in;
    private javax.swing.JLabel LName_lbl;
    private javax.swing.JButton MainMenuBtn;
    private javax.swing.JPanel MainPnl;
    private javax.swing.JTextField PayLevel_in;
    private javax.swing.JLabel PayLevel_lbl;
    private javax.swing.JTextField Search_in;
    private javax.swing.JLabel Search_lbl;
    private javax.swing.JScrollPane TableScroll;
    private javax.swing.JPanel TablesPnl;
    private javax.swing.JLabel Title_lbl;
    private javax.swing.ButtonGroup buttonGroup1;
    // End of variables declaration//GEN-END:variables
}
