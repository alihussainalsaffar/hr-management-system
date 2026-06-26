package GUI;

import java.awt.*;
import java.awt.event.ActionEvent;

public class MainMenuFormdialogue extends javax.swing.JFrame {

    private GUIManager gui;

    public MainMenuFormdialogue() {
        initComponents();
        getContentPane().setBackground(new java.awt.Color(0, 51, 102));
        centerFrameOnScreen();
    }

    /**
     * Name: setGuiManager
     *
     * @author Abdelrahman Musa Purpose: Sets reference to GUIManager for
     * application control.
     *
     * Input: GUIManager object. Output: None Effect: Allows menu buttons to
     * communicate with system controller.
     *
     * @param none
     * @return void
     */
    public void setGuiManager(GUIManager guiManager) {
        this.gui = guiManager;
    }

    /**
     * Name: centerFrameOnScreen
     *
     * @author Abdelrahman Musa Purpose: Centers the main menu window on screen.
     *
     * Input: None Output: None Effect: Improves user interface positioning.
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

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        mainPanel = new javax.swing.JPanel();
        welcomeText = new javax.swing.JLabel();
        empBtn = new javax.swing.JButton();
        depBtn = new javax.swing.JButton();
        payRollBtn = new javax.swing.JButton();
        exitBtn = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setBackground(new java.awt.Color(0, 51, 102));
        setForeground(java.awt.Color.white);

        mainPanel.setBackground(new java.awt.Color(0, 0, 102));

        welcomeText.setFont(new java.awt.Font("Segoe UI Variable", 1, 36)); // NOI18N
        welcomeText.setForeground(new java.awt.Color(255, 255, 255));
        welcomeText.setText("Welcome To HR Administration Managment System");

        empBtn.setBackground(new java.awt.Color(102, 153, 255));
        empBtn.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        empBtn.setForeground(new java.awt.Color(0, 0, 0));
        empBtn.setText("Employee");
        empBtn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                empBtnActionPerformed(evt);
            }
        });

        depBtn.setBackground(new java.awt.Color(102, 153, 255));
        depBtn.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        depBtn.setForeground(new java.awt.Color(0, 0, 0));
        depBtn.setText("Departments");
        depBtn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                depBtnActionPerformed(evt);
            }
        });

        payRollBtn.setBackground(new java.awt.Color(102, 153, 255));
        payRollBtn.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        payRollBtn.setForeground(new java.awt.Color(0, 0, 0));
        payRollBtn.setText("Prouduce Payroll Report");
        payRollBtn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                payRollBtnActionPerformed(evt);
            }
        });

        exitBtn.setBackground(new java.awt.Color(102, 153, 255));
        exitBtn.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        exitBtn.setForeground(new java.awt.Color(0, 0, 0));
        exitBtn.setText("Exit");
        exitBtn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                exitBtnActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout mainPanelLayout = new javax.swing.GroupLayout(mainPanel);
        mainPanel.setLayout(mainPanelLayout);
        mainPanelLayout.setHorizontalGroup(
            mainPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(mainPanelLayout.createSequentialGroup()
                .addGroup(mainPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(mainPanelLayout.createSequentialGroup()
                        .addGap(197, 197, 197)
                        .addComponent(welcomeText))
                    .addGroup(mainPanelLayout.createSequentialGroup()
                        .addGap(519, 519, 519)
                        .addGroup(mainPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(payRollBtn, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(empBtn, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(exitBtn, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(depBtn, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))))
                .addContainerGap(200, Short.MAX_VALUE))
        );
        mainPanelLayout.setVerticalGroup(
            mainPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(mainPanelLayout.createSequentialGroup()
                .addGap(84, 84, 84)
                .addComponent(welcomeText, javax.swing.GroupLayout.PREFERRED_SIZE, 86, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(101, 101, 101)
                .addComponent(empBtn, javax.swing.GroupLayout.PREFERRED_SIZE, 48, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(26, 26, 26)
                .addComponent(depBtn, javax.swing.GroupLayout.PREFERRED_SIZE, 48, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(29, 29, 29)
                .addComponent(payRollBtn, javax.swing.GroupLayout.PREFERRED_SIZE, 48, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(27, 27, 27)
                .addComponent(exitBtn, javax.swing.GroupLayout.PREFERRED_SIZE, 48, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(175, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(mainPanel, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(mainPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    /**
     * Name: depBtnActionPerformed
     *
     * @author Abdelrahman Musa Purpose: Triggered when Department button is
     * clicked.
     *
     * Input: Action event. Output: None Effect: Opens the department management
     * form.
     *
     * @param none
     * @return void
     */
    private void depBtnActionPerformed(java.awt.event.ActionEvent evt) {// GEN-FIRST:event_jButton1ActionPerformed
        dispose();
        gui.showDepartmentForm(true);
    }// GEN-LAST:event_jButton1ActionPerformed

    /**
     * Name: empBtnActionPerformed
     *
     * @author Abdelrahman Musa Purpose: Triggered when Employee button is
     * clicked.
     *
     * Input: Action event. Output: None Effect: Opens the employee management
     * form.
     *
     * @param none
     * @return void
     */
    private void empBtnActionPerformed(java.awt.event.ActionEvent evt) {// GEN-FIRST:event_jButton2ActionPerformed
        dispose();
        gui.showEmloyeeForm(true);
    }// GEN-LAST:event_jButton2ActionPerformed

    /**
     * Name: exitBtnActionPerformed
     *
     * @author Abdelrahman Musa Purpose: Triggered when Exit button is clicked.
     *
     * Input: Action event. Output: None Effect: Saves data and closes the
     * application.
     *
     * @param none
     * @return void
     */
    private void exitBtnActionPerformed(java.awt.event.ActionEvent evt) {// GEN-FIRST:event_jButton3ActionPerformed
        System.exit(0);

    }// GEN-LAST:event_jButton3ActionPerformed

    /**
     * Name: payRollBtnActionPerformed
     *
     * @author Abdelrahman Musa Purpose: Triggered when Payroll button is
     * clicked.
     *
     * Input: Action event. Output: None Effect: Generates and displays the
     * payroll report.
     *
     * @param none
     * @return void
     */
    private void payRollBtnActionPerformed(java.awt.event.ActionEvent evt) {// GEN-FIRST:event_jButton4ActionPerformed
        gui.generatePayrollReport();
    }// GEN-LAST:event_jButton4ActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton depBtn;
    private javax.swing.JButton empBtn;
    private javax.swing.JButton exitBtn;
    private javax.swing.JPanel mainPanel;
    private javax.swing.JButton payRollBtn;
    private javax.swing.JLabel welcomeText;
    // End of variables declaration//GEN-END:variables
}
