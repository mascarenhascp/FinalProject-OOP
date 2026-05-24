import java.awt.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.temporal.TemporalAdjusters;
import java.util.*;
import java.util.List;
import java.util.stream.Collectors;
import javax.swing.*;
import javax.swing.table.AbstractTableModel;

public class AdminPanel extends JFrame {
    private EmployeeTableModel employeeTableModel;
    private JTextArea outputArea;
    private JComboBox<String> periodBox;

    public AdminPanel() {
        setTitle("Payroll Master - Admin Panel");
        setSize(1200, 700);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Employees", createEmployeePanel());
        tabs.addTab("Leave Requests", createLeavePanel());
        tabs.addTab("Overtime Requests", createOTPanel());
        tabs.addTab("Compute from Timesheet", createPayrollPanel());

        JButton logoutBtn = new JButton("Logout / Go Back");
        logoutBtn.addActionListener(e -> {
            dispose();
            new PayrollSystemApp();
        });

        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.add(tabs, BorderLayout.CENTER);
        mainPanel.add(logoutBtn, BorderLayout.SOUTH);
        add(mainPanel);
        setVisible(true);
    }

    private JPanel createEmployeePanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        employeeTableModel = new EmployeeTableModel();
        JTable employeeTable = new JTable(employeeTableModel);
        panel.add(new JScrollPane(employeeTable), BorderLayout.CENTER);

        JPanel btnPanel = new JPanel(new FlowLayout());
        JButton addBtn = new JButton("Add Employee");
        JButton editBtn = new JButton("Edit Employee");
        JButton deleteBtn = new JButton("Delete Employee");
        JButton refreshBtn = new JButton("Refresh");
        btnPanel.add(addBtn);
        btnPanel.add(editBtn);
        btnPanel.add(deleteBtn);
        btnPanel.add(refreshBtn);
        panel.add(btnPanel, BorderLayout.SOUTH);

        addBtn.addActionListener(e -> showEmployeeDialog(null));
        editBtn.addActionListener(e -> {
            int row = employeeTable.getSelectedRow();
            if (row >= 0) showEmployeeDialog(employeeTableModel.getEmployeeAt(row));
            else JOptionPane.showMessageDialog(this, "Select an employee first.");
        });
        deleteBtn.addActionListener(e -> {
            int row = employeeTable.getSelectedRow();
            if (row >= 0) {
                Employee emp = employeeTableModel.getEmployeeAt(row);
                if (JOptionPane.showConfirmDialog(this, "Delete " + emp.getFullName() + "?",
                        "Confirm", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                    FileStorage.deleteEmployee(emp.getEmpId());
                    refreshEmployeeTable();
                }
            }
        });
        refreshBtn.addActionListener(e -> refreshEmployeeTable());

        refreshEmployeeTable();
        return panel;
    }

    private void showEmployeeDialog(Employee existing) {
        JTextField idField = new JTextField(10);
        JTextField firstNameField = new JTextField(15);
        JTextField lastNameField = new JTextField(15);
        JTextField middleField = new JTextField(15);
        JComboBox<String> statusBox = new JComboBox<>(new String[]{"Regular", "Probationary", "Contractual", "PartTime"});
        JTextField salaryField = new JTextField(10);
        JTextField sickField = new JTextField(5);
        JTextField vacField = new JTextField(5);
        JTextField emergField = new JTextField(5);
        JTextField scheduleField = new JTextField("8:00-17:00", 10);
        JTextField loanField = new JTextField(10);
        JTextField passField = new JTextField(10);

        if (existing != null) {
            idField.setText(existing.getEmpId());
            idField.setEditable(false);
            firstNameField.setText(existing.getFirstName());
            lastNameField.setText(existing.getLastName());
            middleField.setText(existing.getMiddleName());
            statusBox.setSelectedItem(existing.getStatus());
            salaryField.setText(String.valueOf(existing.getBaseSalary()));
            sickField.setText(String.valueOf(existing.getSickLeaveCredits()));
            vacField.setText(String.valueOf(existing.getVacationLeaveCredits()));
            emergField.setText(String.valueOf(existing.getEmergencyLeaveCredits()));
            scheduleField.setText(existing.getWorkSchedule());
            loanField.setText(String.valueOf(existing.getLoanAmount()));
            passField.setText(existing.getPassword());
        }

        JLabel salaryLabel = new JLabel("Monthly Salary:");
        statusBox.addActionListener(se -> salaryLabel.setText(statusBox.getSelectedItem().equals("PartTime") ? "Hourly Rate:" : "Monthly Salary:"));

        JPanel form = new JPanel(new GridLayout(0, 2, 5, 5));
        form.add(new JLabel("Employee ID (EMPxxx):")); form.add(idField);
        form.add(new JLabel("First Name:")); form.add(firstNameField);
        form.add(new JLabel("Last Name:")); form.add(lastNameField);
        form.add(new JLabel("Middle Name:")); form.add(middleField);
        form.add(new JLabel("Status:")); form.add(statusBox);
        form.add(salaryLabel); form.add(salaryField);
        form.add(new JLabel("Sick Leave (days):")); form.add(sickField);
        form.add(new JLabel("Vacation Leave (days):")); form.add(vacField);
        form.add(new JLabel("Emergency Leave (days):")); form.add(emergField);
        form.add(new JLabel("Work Schedule:")); form.add(scheduleField);
        form.add(new JLabel("Loan Amount:")); form.add(loanField);
        form.add(new JLabel("Password:")); form.add(passField);

        int option = JOptionPane.showConfirmDialog(this, form, existing == null ? "Add Employee" : "Edit Employee",
                JOptionPane.OK_CANCEL_OPTION);
        if (option == JOptionPane.OK_OPTION) {
            try {
                String id = idField.getText().trim();
                if (!id.matches("EMP\\d{3}") && !id.equals("ADMIN")) {
                    JOptionPane.showMessageDialog(this, "Employee ID must be 'EMP' + 3 digits (e.g., EMP001)");
                    return;
                }
                String fname = firstNameField.getText().trim();
                String lname = lastNameField.getText().trim();
                String mname = middleField.getText().trim();
                String status = (String) statusBox.getSelectedItem();
                double salary = Double.parseDouble(salaryField.getText().trim());
                double sick = Double.parseDouble(sickField.getText().trim());
                double vac = Double.parseDouble(vacField.getText().trim());
                double emerg = Double.parseDouble(emergField.getText().trim());
                String schedule = scheduleField.getText().trim();
                double loan = Double.parseDouble(loanField.getText().trim());
                String pass = passField.getText().trim();

                Employee emp = new Employee(id, fname, lname, mname, status, salary, sick, vac, emerg, schedule, loan, pass, "EMPLOYEE");
                if (existing == null) FileStorage.addEmployee(emp);
                else FileStorage.updateEmployee(emp);
                refreshEmployeeTable();
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Invalid numeric value.");
            }
        }
    }

    private void refreshEmployeeTable() {
        employeeTableModel.setEmployees(FileStorage.getAllEmployees().stream()
                .filter(e -> e.getRole().equals("EMPLOYEE")).collect(Collectors.toList()));
    }

    private JPanel createLeavePanel() {
        JPanel panel = new JPanel(new BorderLayout());
        outputArea = new JTextArea();
        outputArea.setEditable(false);
        panel.add(new JScrollPane(outputArea), BorderLayout.CENTER);

        JPanel btnPanel = new JPanel();
        JButton refreshBtn = new JButton("Refresh");
        JButton approveBtn = new JButton("Approve");
        JButton rejectBtn = new JButton("Reject");
        btnPanel.add(refreshBtn);
        btnPanel.add(approveBtn);
        btnPanel.add(rejectBtn);
        panel.add(btnPanel, BorderLayout.NORTH);

        refreshBtn.addActionListener(e -> showLeaveRequests());
        approveBtn.addActionListener(e -> changeLeaveStatus("APPROVED"));
        rejectBtn.addActionListener(e -> changeLeaveStatus("REJECTED"));
        return panel;
    }

    private void showLeaveRequests() {
        StringBuilder sb = new StringBuilder("PENDING LEAVE REQUESTS:\n------------------------\n");
        for (LeaveRequest lr : FileStorage.getAllLeaveRequests()) {
            if (lr.getStatus().equals("PENDING")) {
                Employee emp = FileStorage.findEmployeeByUsername(lr.getEmpId());
                sb.append(String.format("%s (%s) : %s from %s to %s%n",
                        emp != null ? emp.getFullName() : lr.getEmpId(),
                        lr.getEmpId(), lr.getLeaveType(), lr.getStartDate(), lr.getEndDate()));
            }
        }
        outputArea.setText(sb.toString());
    }

    private void changeLeaveStatus(String status) {
        String empId = JOptionPane.showInputDialog(this, "Enter Employee ID:");
        if (empId == null) return;
        List<LeaveRequest> requests = FileStorage.getAllLeaveRequests();
        boolean changed = false;
        for (LeaveRequest lr : requests) {
            if (lr.getEmpId().equalsIgnoreCase(empId.trim()) && lr.getStatus().equals("PENDING")) {
                lr.setStatus(status);
                changed = true;
                break;
            }
        }
        if (changed) {
            FileStorage.updateLeaveRequests(requests);
            showLeaveRequests();
            JOptionPane.showMessageDialog(this, "Leave request " + status.toLowerCase());
        } else {
            JOptionPane.showMessageDialog(this, "No pending request for that ID.");
        }
    }

    private JPanel createOTPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        JTextArea otArea = new JTextArea();
        otArea.setEditable(false);
        panel.add(new JScrollPane(otArea), BorderLayout.CENTER);

        JPanel btnPanel = new JPanel();
        JButton refreshBtn = new JButton("Refresh");
        JButton approveBtn = new JButton("Approve");
        JButton rejectBtn = new JButton("Reject");
        btnPanel.add(refreshBtn);
        btnPanel.add(approveBtn);
        btnPanel.add(rejectBtn);
        panel.add(btnPanel, BorderLayout.NORTH);

        refreshBtn.addActionListener(e -> {
            StringBuilder sb = new StringBuilder("PENDING OVERTIME REQUESTS:\n");
            for (OvertimeRequest ot : FileStorage.getAllOvertimeRequests()) {
                if (ot.getStatus().equals("PENDING")) {
                    Employee emp = FileStorage.findEmployeeByUsername(ot.getEmpId());
                    sb.append(String.format("%s (%s) : %.1f hrs on %s%n",
                            emp != null ? emp.getFullName() : ot.getEmpId(),
                            ot.getEmpId(), ot.getHours(), ot.getDate()));
                }
            }
            otArea.setText(sb.toString());
        });

        approveBtn.addActionListener(e -> changeOTStatus("APPROVED", otArea));
        rejectBtn.addActionListener(e -> changeOTStatus("REJECTED", otArea));
        return panel;
    }

    private void changeOTStatus(String status, JTextArea area) {
        String empId = JOptionPane.showInputDialog(this, "Enter Employee ID:");
        if (empId == null) return;
        List<OvertimeRequest> ots = FileStorage.getAllOvertimeRequests();
        boolean changed = false;
        for (OvertimeRequest ot : ots) {
            if (ot.getEmpId().equalsIgnoreCase(empId.trim()) && ot.getStatus().equals("PENDING")) {
                ot.setStatus(status);
                changed = true;
                break;
            }
        }
        if (changed) {
            FileStorage.updateOvertimeRequests(ots);
            StringBuilder sb = new StringBuilder("PENDING OVERTIME REQUESTS:\n");
            for (OvertimeRequest ot : FileStorage.getAllOvertimeRequests()) {
                if (ot.getStatus().equals("PENDING")) {
                    Employee emp = FileStorage.findEmployeeByUsername(ot.getEmpId());
                    sb.append(String.format("%s (%s) : %.1f hrs on %s%n",
                            emp != null ? emp.getFullName() : ot.getEmpId(),
                            ot.getEmpId(), ot.getHours(), ot.getDate()));
                }
            }
            area.setText(sb.toString());
            JOptionPane.showMessageDialog(this, "OT request " + status.toLowerCase());
        } else {
            JOptionPane.showMessageDialog(this, "No pending OT for that ID.");
        }
    }

    private JPanel createPayrollPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel topPanel = new JPanel(new GridLayout(3, 2, 5, 5));
        JComboBox<String> empBox = new JComboBox<>();
        periodBox = new JComboBox<>(new String[]{"1st - 15th", "16th - End of Month"});
        JButton computeBtn = new JButton("Compute Payroll");
        JTextArea resultArea = new JTextArea();
        resultArea.setEditable(false);
        JScrollPane scroll = new JScrollPane(resultArea);

        topPanel.add(new JLabel("Select Employee:"));
        topPanel.add(empBox);
        topPanel.add(new JLabel("Cutoff Period:"));
        topPanel.add(periodBox);
        topPanel.add(computeBtn);
        panel.add(topPanel, BorderLayout.NORTH);
        panel.add(scroll, BorderLayout.CENTER);

        refreshEmployeeCombo(empBox);

        computeBtn.addActionListener(e -> {
            String empId = (String) empBox.getSelectedItem();
            if (empId == null) return;
            Employee emp = FileStorage.findEmployeeByUsername(empId);
            if (emp == null) return;

            String period = (String) periodBox.getSelectedItem();
            LocalDate today = LocalDate.now();
            LocalDate start, end;
            if (period.equals("1st - 15th")) {
                start = today.withDayOfMonth(1);
                end = today.withDayOfMonth(15);
            } else {
                start = today.withDayOfMonth(16);
                end = today.withDayOfMonth(1).with(TemporalAdjusters.lastDayOfMonth());
            }

            List<LocalDate> dates = new ArrayList<>();
            for (LocalDate d = start; !d.isAfter(end); d = d.plusDays(1)) dates.add(d);

            Map<LocalDate, String[]> timesheet = FileStorage.loadTimesheetMap(empId);
            double hourly = emp.getHourlyRate();
            boolean isPartTime = emp.getStatus().equalsIgnoreCase("PartTime");

            double worked = 0, undertime = 0, absent = 0;
            final LocalTime SCHED_IN = LocalTime.of(8, 0), SCHED_OUT = LocalTime.of(17, 0);
            final double WORK_HRS = 8.0;

            for (LocalDate d : dates) {
                String[] t = timesheet.get(d);
                if (t == null || t[0].isEmpty() || t[1].isEmpty()) {
                    absent += WORK_HRS;
                    continue;
                }
                LocalTime in, out;
                try {
                    in = parseTimeFlexible(t[0]);
                    out = parseTimeFlexible(t[1]);
                } catch (Exception ex) {
                    resultArea.setText("Invalid time on " + d);
                    return;
                }
                double late = in.isAfter(SCHED_IN) ? java.time.Duration.between(SCHED_IN, in).toMinutes() / 60.0 : 0;
                double earlyOut = out.isBefore(SCHED_OUT) ? java.time.Duration.between(out, SCHED_OUT).toMinutes() / 60.0 : 0;
                double rawOT = out.isAfter(SCHED_OUT) ? java.time.Duration.between(SCHED_OUT, out).toMinutes() / 60.0 : 0;
                double utToday = Math.max(0, late - rawOT) + earlyOut;
                LocalTime effIn = in.isBefore(SCHED_IN) ? SCHED_IN : in;
                LocalTime effOut = out.isAfter(SCHED_OUT) ? SCHED_OUT : out;
                double hours = effOut.isBefore(effIn) ? 0 : java.time.Duration.between(effIn, effOut).toMinutes() / 60.0;
                if (java.time.Duration.between(in, out).toMinutes() > 5 * 60) hours = Math.max(0, hours - 1.0);
                worked += hours;
                undertime += utToday;
            }

            double otHours = FileStorage.getAllOvertimeRequests().stream()
                    .filter(ot -> ot.getEmpId().equals(empId) && ot.getStatus().equals("APPROVED"))
                    .mapToDouble(OvertimeRequest::getHours).sum();
            int leaveDays = (int) FileStorage.getAllLeaveRequests().stream()
                    .filter(lr -> lr.getEmpId().equals(empId) && lr.getStatus().equals("APPROVED")).count();
            double leavePay = isPartTime ? 0 : leaveDays * WORK_HRS;

            double regular = (worked - undertime + leavePay) * hourly;
            double overtimePay = otHours * hourly * 1.25;
            double gross = regular + overtimePay;
            double sss = gross * 0.045;
            double phil = gross * 0.02;
            double tax = gross * 0.10;
            double absenceDed = absent * hourly;
            double loan = emp.getLoanAmount();
            double net = gross - (sss + phil + tax + absenceDed + loan);

            StringBuilder sb = new StringBuilder();
            sb.append("========== PAYSLIP ==========\n");
            sb.append(emp.getFullName()).append(" (").append(emp.getEmpId()).append(")\n");
            sb.append("Period: ").append(period).append(" (").append(start).append(" to ").append(end).append(")\n");
            sb.append("Type: ").append(emp.getStatus()).append(isPartTime ? " (Hourly)" : "").append("\n\n");
            sb.append(String.format("Hourly Rate: %.2f\n", hourly));
            sb.append(String.format("Worked: %.2f hrs\n", worked));
            sb.append(String.format("OT (approved): %.2f hrs\n", otHours));
            sb.append(String.format("Undertime: %.2f hrs\n", undertime));
            sb.append(String.format("Absent: %.2f hrs\n", absent));
            if (!isPartTime) sb.append(String.format("Paid Leave: %d days (%.0f hrs)\n", leaveDays, leavePay));
            else sb.append("Leave: Unpaid (Part-time)\n");
            sb.append("\n--- Earnings ---\n");
            sb.append(String.format("Regular Pay: %.2f\n", (worked - undertime) * hourly));
            if (!isPartTime && leavePay > 0) sb.append(String.format("Leave Pay: %.2f\n", leavePay * hourly));
            sb.append(String.format("Overtime Pay: %.2f\n", overtimePay));
            sb.append(String.format("Gross Pay: %.2f\n", gross));
            sb.append("\n--- Deductions ---\n");
            sb.append(String.format("SSS: %.2f\n", sss));
            sb.append(String.format("PhilHealth: %.2f\n", phil));
            sb.append(String.format("Tax (10%%): %.2f\n", tax));
            sb.append(String.format("Absence Deduction: %.2f\n", absenceDed));
            sb.append(String.format("Loan: %.2f\n", loan));
            sb.append(String.format("Total Deductions: %.2f\n", sss+phil+tax+absenceDed+loan));
            sb.append("=============================\n");
            sb.append(String.format("NET PAY: %.2f\n", net));
            resultArea.setText(sb.toString());
        });

        return panel;
    }

    private void refreshEmployeeCombo(JComboBox<String> box) {
        box.removeAllItems();
        for (Employee e : FileStorage.getAllEmployees())
            if (e.getRole().equals("EMPLOYEE")) box.addItem(e.getEmpId());
    }

    private LocalTime parseTimeFlexible(String text) throws DateTimeParseException {
        text = text.trim();
        try {
            return LocalTime.parse(text, DateTimeFormatter.ofPattern("H:mm"));
        } catch (DateTimeParseException e) {
            return LocalTime.parse(text, DateTimeFormatter.ofPattern("H"));
        }
    }

    // Inner table model
    class EmployeeTableModel extends AbstractTableModel {
        private List<Employee> employees = new ArrayList<>();
        private final String[] cols = {"ID", "Last Name", "First Name", "Status", "Salary", "Leave(S/V/E)", "Loan"};

        void setEmployees(List<Employee> list) { employees = list; fireTableDataChanged(); }
        Employee getEmployeeAt(int row) { return employees.get(row); }
        @Override public int getRowCount() { return employees.size(); }
        @Override public int getColumnCount() { return cols.length; }
        @Override public String getColumnName(int col) { return cols[col]; }
        @Override public Object getValueAt(int row, int col) {
            Employee e = employees.get(row);
            switch (col) {
                case 0: return e.getEmpId();
                case 1: return e.getLastName();
                case 2: return e.getFirstName();
                case 3: return e.getStatus();
                case 4: return e.getBaseSalary();
                case 5: return String.format("%.1f/%.1f/%.1f", e.getSickLeaveCredits(), e.getVacationLeaveCredits(), e.getEmergencyLeaveCredits());
                case 6: return e.getLoanAmount();
                default: return "";
            }
        }
    }
}