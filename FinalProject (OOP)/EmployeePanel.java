import java.awt.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import javax.swing.*;

public class EmployeePanel extends JFrame {
    private Employee currentEmployee;
    private JComboBox<String> cutoffBox;
    private JPanel tablePanel;
    private List<JTextField[]> timeFields;
    private List<JToggleButton[]> otToggle;
    private List<JToggleButton[]> leaveToggle;
    private List<LocalDate> currentDates;

    public EmployeePanel(Employee emp) {
        this.currentEmployee = emp;
        setTitle("Employee Panel - " + emp.getFullName());
        setSize(1000, 700);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        topPanel.add(new JLabel("Cutoff Period:"));
        cutoffBox = new JComboBox<>(new String[]{"1st - 15th", "16th - End of Month"});
        cutoffBox.addActionListener(e -> rebuildTimesheet());
        topPanel.add(cutoffBox);
        mainPanel.add(topPanel, BorderLayout.NORTH);

        tablePanel = new JPanel(new BorderLayout());
        rebuildTimesheet();
        mainPanel.add(tablePanel, BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel(new FlowLayout());
        JButton saveBtn = new JButton("Save Timesheet");
        JButton clearBtn = new JButton("Clear All");
        JButton logoutBtn = new JButton("Logout / Go Back");
        bottomPanel.add(saveBtn);
        bottomPanel.add(clearBtn);
        bottomPanel.add(logoutBtn);
        mainPanel.add(bottomPanel, BorderLayout.SOUTH);

        saveBtn.addActionListener(e -> saveAllData());
        clearBtn.addActionListener(e -> clearAllFields());
        logoutBtn.addActionListener(e -> {
            dispose();
            new PayrollSystemApp();
        });

        add(mainPanel);
        setVisible(true);
        loadSavedData();
    }

    private void rebuildTimesheet() {
        tablePanel.removeAll();
        timeFields = new ArrayList<>();
        otToggle = new ArrayList<>();
        leaveToggle = new ArrayList<>();

        LocalDate today = LocalDate.now();
        boolean isFirstHalf = cutoffBox.getSelectedIndex() == 0;
        LocalDate startDate, endDate;
        if (isFirstHalf) {
            startDate = today.withDayOfMonth(1);
            endDate = today.withDayOfMonth(15);
        } else {
            startDate = today.withDayOfMonth(16);
            endDate = today.withDayOfMonth(1).with(TemporalAdjusters.lastDayOfMonth());
        }

        currentDates = new ArrayList<>();
        for (LocalDate d = startDate; !d.isAfter(endDate); d = d.plusDays(1)) {
            currentDates.add(d);
        }
        int days = currentDates.size();

        JPanel header = new JPanel(new GridLayout(1, 6));
        header.add(new JLabel("Date", JLabel.CENTER));
        header.add(new JLabel("Time In (H:mm)", JLabel.CENTER));
        header.add(new JLabel("Time Out (H:mm)", JLabel.CENTER));
        header.add(new JLabel("OT Request", JLabel.CENTER));
        header.add(new JLabel("Leave Request", JLabel.CENTER));
        header.setBorder(BorderFactory.createLineBorder(Color.BLACK));
        tablePanel.add(header, BorderLayout.NORTH);

        JPanel body = new JPanel(new GridLayout(days, 6, 5, 5));
        for (int i = 0; i < days; i++) {
            JLabel dateLabel = new JLabel(currentDates.get(i).toString(), JLabel.CENTER);
            body.add(dateLabel);

            JTextField inField = new JTextField(5);
            JTextField outField = new JTextField(5);
            timeFields.add(new JTextField[]{inField, outField});
            body.add(inField);
            body.add(outField);

            JToggleButton otBtn = new JToggleButton("OFF");
            otBtn.setPreferredSize(new Dimension(80, 25));
            otBtn.addActionListener(e -> otBtn.setText(otBtn.isSelected() ? "ON" : "OFF"));
            otToggle.add(new JToggleButton[]{otBtn});
            body.add(otBtn);

            JToggleButton leaveBtn = new JToggleButton("OFF");
            leaveBtn.setPreferredSize(new Dimension(80, 25));
            leaveBtn.addActionListener(e -> leaveBtn.setText(leaveBtn.isSelected() ? "ON" : "OFF"));
            leaveToggle.add(new JToggleButton[]{leaveBtn});
            body.add(leaveBtn);
        }

        JScrollPane scroll = new JScrollPane(body);
        scroll.setPreferredSize(new Dimension(900, 500));
        tablePanel.add(scroll, BorderLayout.CENTER);

        tablePanel.revalidate();
        tablePanel.repaint();
        loadSavedData();
    }

    private void loadSavedData() {
        Map<LocalDate, String[]> timesheetMap = FileStorage.loadTimesheetMap(currentEmployee.getEmpId());
        for (int i = 0; i < currentDates.size(); i++) {
            String[] entry = timesheetMap.get(currentDates.get(i));
            if (entry != null) {
                timeFields.get(i)[0].setText(entry[0]);
                timeFields.get(i)[1].setText(entry[1]);
            }
        }

        List<OvertimeRequest> otRequests = FileStorage.getAllOvertimeRequests().stream()
                .filter(ot -> ot.getEmpId().equals(currentEmployee.getEmpId()))
                .collect(Collectors.toList());
        for (int i = 0; i < currentDates.size(); i++) {
            LocalDate date = currentDates.get(i);
            boolean hasOT = otRequests.stream().anyMatch(ot -> ot.getDate().equals(date));
            otToggle.get(i)[0].setSelected(hasOT);
            otToggle.get(i)[0].setText(hasOT ? "ON" : "OFF");
        }

        List<LeaveRequest> leaveRequests = FileStorage.getAllLeaveRequests().stream()
                .filter(lr -> lr.getEmpId().equals(currentEmployee.getEmpId()))
                .collect(Collectors.toList());
        for (int i = 0; i < currentDates.size(); i++) {
            LocalDate date = currentDates.get(i);
            boolean hasLeave = leaveRequests.stream().anyMatch(lr -> lr.getStartDate().equals(date));
            leaveToggle.get(i)[0].setSelected(hasLeave);
            leaveToggle.get(i)[0].setText(hasLeave ? "ON" : "OFF");
        }
    }

    private void clearAllFields() {
        int confirm = JOptionPane.showConfirmDialog(this,
                "Clear all timesheet entries and DELETE ALL requests (pending & approved) for this cutoff?",
                "Confirm Clear", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            for (int i = 0; i < currentDates.size(); i++) {
                timeFields.get(i)[0].setText("");
                timeFields.get(i)[1].setText("");
                otToggle.get(i)[0].setSelected(false);
                otToggle.get(i)[0].setText("OFF");
                leaveToggle.get(i)[0].setSelected(false);
                leaveToggle.get(i)[0].setText("OFF");
            }

            List<OvertimeRequest> allOT = FileStorage.getAllOvertimeRequests();
            allOT.removeIf(ot -> ot.getEmpId().equals(currentEmployee.getEmpId())
                    && currentDates.contains(ot.getDate()));
            FileStorage.updateOvertimeRequests(allOT);

            List<LeaveRequest> allLeave = FileStorage.getAllLeaveRequests();
            allLeave.removeIf(lr -> lr.getEmpId().equals(currentEmployee.getEmpId())
                    && currentDates.contains(lr.getStartDate()));
            FileStorage.updateLeaveRequests(allLeave);

            JOptionPane.showMessageDialog(this, "Cleared. Click 'Save Timesheet' to persist.");
        }
    }

    private void saveAllData() {
        // Validate timesheet entries
        for (int i = 0; i < currentDates.size(); i++) {
            String in = timeFields.get(i)[0].getText().trim();
            String out = timeFields.get(i)[1].getText().trim();
            if ((in.isEmpty() && !out.isEmpty()) || (!in.isEmpty() && out.isEmpty())) {
                JOptionPane.showMessageDialog(this,
                        currentDates.get(i) + ": Fill both Time In and Time Out, or leave both empty.",
                        "Invalid Entry", JOptionPane.ERROR_MESSAGE);
                return;
            }
            if (!in.isEmpty() && !out.isEmpty()) {
                try {
                    parseTimeFlexible(in);
                    parseTimeFlexible(out);
                } catch (DateTimeParseException ex) {
                    JOptionPane.showMessageDialog(this,
                            currentDates.get(i) + ": Invalid time format. Use H:mm (e.g., 8:00)",
                            "Invalid Time", JOptionPane.ERROR_MESSAGE);
                    return;
                }
            }
        }

        FileStorage.saveTimesheetMap(currentEmployee.getEmpId(), currentDates, timeFields);

        // Overtime requests
        List<OvertimeRequest> allOT = FileStorage.getAllOvertimeRequests();
        List<OvertimeRequest> existingOTForEmployee = allOT.stream()
                .filter(ot -> ot.getEmpId().equals(currentEmployee.getEmpId()))
                .collect(Collectors.toList());

        for (int i = 0; i < currentDates.size(); i++) {
            LocalDate date = currentDates.get(i);
            boolean wantOT = otToggle.get(i)[0].isSelected();
            OvertimeRequest existing = existingOTForEmployee.stream()
                    .filter(ot -> ot.getDate().equals(date)).findFirst().orElse(null);

            if (wantOT) {
                if (existing != null && !existing.getStatus().equals("REJECTED")) {
                    if (existing.getStatus().equals("APPROVED")) {
                        JOptionPane.showMessageDialog(this,
                                "OT request for " + date + " is APPROVED and cannot be changed.",
                                "Request Exists", JOptionPane.WARNING_MESSAGE);
                        otToggle.get(i)[0].setSelected(true);
                        otToggle.get(i)[0].setText("ON");
                        return;
                    } else {
                        JOptionPane.showMessageDialog(this,
                                "OT request for " + date + " already exists (status: " + existing.getStatus() + ").",
                                "Duplicate Request", JOptionPane.WARNING_MESSAGE);
                        otToggle.get(i)[0].setSelected(true);
                        otToggle.get(i)[0].setText("ON");
                        return;
                    }
                }
                String inStr = timeFields.get(i)[0].getText().trim();
                String outStr = timeFields.get(i)[1].getText().trim();
                if (inStr.isEmpty() || outStr.isEmpty()) {
                    JOptionPane.showMessageDialog(this,
                            date + ": Cannot request OT without Time In/Out.",
                            "Missing Time", JOptionPane.ERROR_MESSAGE);
                    otToggle.get(i)[0].setSelected(false);
                    otToggle.get(i)[0].setText("OFF");
                    return;
                }
                LocalTime timeIn = parseTimeFlexible(inStr);
                LocalTime timeOut = parseTimeFlexible(outStr);
                LocalTime SCHED_OUT = LocalTime.of(17, 0);
                if (!timeOut.isAfter(SCHED_OUT)) {
                    JOptionPane.showMessageDialog(this,
                            date + ": OT request requires Time Out after 5:00 PM.",
                            "Invalid OT", JOptionPane.ERROR_MESSAGE);
                    otToggle.get(i)[0].setSelected(false);
                    otToggle.get(i)[0].setText("OFF");
                    return;
                }
                double rawOT = java.time.Duration.between(SCHED_OUT, timeOut).toMinutes() / 60.0;
                LocalTime SCHED_IN = LocalTime.of(8, 0);
                double late = timeIn.isAfter(SCHED_IN) ? java.time.Duration.between(SCHED_IN, timeIn).toMinutes() / 60.0 : 0;
                double actualOT = Math.max(0, rawOT - late);
                if (actualOT <= 0) {
                    JOptionPane.showMessageDialog(this,
                            date + ": No overtime after adjusting for lateness.",
                            "Invalid OT", JOptionPane.ERROR_MESSAGE);
                    otToggle.get(i)[0].setSelected(false);
                    otToggle.get(i)[0].setText("OFF");
                    return;
                }
                if (existing == null) {
                    allOT.add(new OvertimeRequest(currentEmployee.getEmpId(), date, actualOT, "PENDING"));
                } else {
                    existing.setHours(actualOT);
                }
            } else {
                if (existing != null && existing.getStatus().equals("PENDING")) {
                    allOT.remove(existing);
                }
            }
        }
        FileStorage.updateOvertimeRequests(allOT);

        // Leave requests
        List<LeaveRequest> allLeave = FileStorage.getAllLeaveRequests();
        List<LeaveRequest> existingLeaveForEmployee = allLeave.stream()
                .filter(lr -> lr.getEmpId().equals(currentEmployee.getEmpId()))
                .collect(Collectors.toList());

        for (int i = 0; i < currentDates.size(); i++) {
            LocalDate date = currentDates.get(i);
            boolean wantLeave = leaveToggle.get(i)[0].isSelected();
            LeaveRequest existing = existingLeaveForEmployee.stream()
                    .filter(lr -> lr.getStartDate().equals(date)).findFirst().orElse(null);

            if (wantLeave) {
                if (existing != null && !existing.getStatus().equals("REJECTED")) {
                    if (existing.getStatus().equals("APPROVED")) {
                        JOptionPane.showMessageDialog(this,
                                "Leave request for " + date + " is APPROVED and cannot be changed.",
                                "Request Exists", JOptionPane.WARNING_MESSAGE);
                        leaveToggle.get(i)[0].setSelected(true);
                        leaveToggle.get(i)[0].setText("ON");
                        return;
                    } else {
                        JOptionPane.showMessageDialog(this,
                                "Leave request for " + date + " already exists (status: " + existing.getStatus() + ").",
                                "Duplicate Request", JOptionPane.WARNING_MESSAGE);
                        leaveToggle.get(i)[0].setSelected(true);
                        leaveToggle.get(i)[0].setText("ON");
                        return;
                    }
                }
                if (existing == null) {
                    allLeave.add(new LeaveRequest(currentEmployee.getEmpId(), date, date, "Leave", "PENDING"));
                }
            } else {
                if (existing != null && existing.getStatus().equals("PENDING")) {
                    allLeave.remove(existing);
                }
            }
        }
        FileStorage.updateLeaveRequests(allLeave);

        JOptionPane.showMessageDialog(this, "All data saved successfully.");
    }

    private LocalTime parseTimeFlexible(String text) throws DateTimeParseException {
        text = text.trim();
        try {
            return LocalTime.parse(text, DateTimeFormatter.ofPattern("H:mm"));
        } catch (DateTimeParseException e1) {
            return LocalTime.parse(text, DateTimeFormatter.ofPattern("H"));
        }
    }
}