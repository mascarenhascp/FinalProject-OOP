import java.io.*;
import java.nio.file.*;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.*;
import javax.swing.JTextField;

public class FileStorage {
    private static final String EMPLOYEE_FILE = "employees.csv";
    private static final String LEAVE_FILE = "leaverequests.csv";
    private static final String OT_FILE = "overtimerequests.csv";

    public static void initFiles() {
        try {
            if (!Files.exists(Paths.get(EMPLOYEE_FILE))) {
                Files.createFile(Paths.get(EMPLOYEE_FILE));
                List<Employee> defaults = new ArrayList<>();
                defaults.add(new Employee("ADMIN", "Admin", "User", "", "Regular", 0, 0, 0, 0, "8:00-17:00", 0, "admin", "ADMIN"));
                defaults.add(new Employee("EMP001", "John", "Doe", "M", "Regular", 25000, 5, 5, 2, "8:00-17:00", 0, "pass", "EMPLOYEE"));
                defaults.add(new Employee("EMP002", "Jane", "Smith", "F", "PartTime", 120.50, 0, 0, 0, "8:00-17:00", 0, "pass", "EMPLOYEE"));
                saveEmployees(defaults);
            }
            if (!Files.exists(Paths.get(LEAVE_FILE))) Files.createFile(Paths.get(LEAVE_FILE));
            if (!Files.exists(Paths.get(OT_FILE))) Files.createFile(Paths.get(OT_FILE));
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // ---------- Employee CRUD ----------
    public static List<Employee> getAllEmployees() {
        List<Employee> list = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(EMPLOYEE_FILE))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                String[] parts = line.split(",");
                if (parts.length >= 13) {
                    try {
                        Employee e = new Employee(parts[0], parts[1], parts[2], parts[3], parts[4],
                                Double.parseDouble(parts[5]), Double.parseDouble(parts[6]), Double.parseDouble(parts[7]),
                                Double.parseDouble(parts[8]), parts[9], Double.parseDouble(parts[10]), parts[11], parts[12]);
                        list.add(e);
                    } catch (NumberFormatException ex) {
                        System.err.println("Skipping malformed line: " + line);
                    }
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return list;
    }

    public static void saveEmployees(List<Employee> employees) {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(EMPLOYEE_FILE))) {
            for (Employee e : employees) {
                bw.write(e.getEmpId() + "," + e.getFirstName() + "," + e.getLastName() + "," + e.getMiddleName() + ","
                        + e.getStatus() + "," + e.getBaseSalary() + "," + e.getSickLeaveCredits() + "," + e.getVacationLeaveCredits()
                        + "," + e.getEmergencyLeaveCredits() + "," + e.getWorkSchedule() + "," + e.getLoanAmount()
                        + "," + e.getPassword() + "," + e.getRole());
                bw.newLine();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static Employee findEmployeeByUsername(String empId) {
        return getAllEmployees().stream().filter(e -> e.getEmpId().equals(empId)).findFirst().orElse(null);
    }

    public static void addEmployee(Employee e) {
        List<Employee> list = getAllEmployees();
        list.add(e);
        saveEmployees(list);
    }

    public static void updateEmployee(Employee updated) {
        List<Employee> list = getAllEmployees();
        for (int i = 0; i < list.size(); i++) {
            if (list.get(i).getEmpId().equals(updated.getEmpId())) {
                list.set(i, updated);
                break;
            }
        }
        saveEmployees(list);
    }

    public static void deleteEmployee(String empId) {
        List<Employee> list = getAllEmployees();
        list.removeIf(e -> e.getEmpId().equals(empId));
        saveEmployees(list);
    }

    // ---------- Leave Requests ----------
    public static List<LeaveRequest> getAllLeaveRequests() {
        List<LeaveRequest> list = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(LEAVE_FILE))) {
            String line;
            while ((line = br.readLine()) != null) {
                LeaveRequest lr = LeaveRequest.fromCSV(line);
                if (lr != null) list.add(lr);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return list;
    }

    public static void addLeaveRequest(LeaveRequest lr) {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(LEAVE_FILE, true))) {
            bw.write(lr.toCSV());
            bw.newLine();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static void updateLeaveRequests(List<LeaveRequest> requests) {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(LEAVE_FILE))) {
            for (LeaveRequest lr : requests) {
                bw.write(lr.toCSV());
                bw.newLine();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // ---------- Overtime Requests ----------
    public static List<OvertimeRequest> getAllOvertimeRequests() {
        List<OvertimeRequest> list = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(OT_FILE))) {
            String line;
            while ((line = br.readLine()) != null) {
                OvertimeRequest ot = OvertimeRequest.fromCSV(line);
                if (ot != null) list.add(ot);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return list;
    }

    public static void addOvertimeRequest(OvertimeRequest ot) {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(OT_FILE, true))) {
            bw.write(ot.toCSV());
            bw.newLine();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static void updateOvertimeRequests(List<OvertimeRequest> requests) {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(OT_FILE))) {
            for (OvertimeRequest ot : requests) {
                bw.write(ot.toCSV());
                bw.newLine();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // ---------- Timesheet (date‑based) ----------
    public static void saveTimesheetMap(String empId, List<LocalDate> dates, List<JTextField[]> timeFields) {
        try {
            List<String> allLines = new ArrayList<>();
            File f = new File("timesheets.csv");
            if (f.exists()) {
                try (BufferedReader br = new BufferedReader(new FileReader(f))) {
                    String line;
                    while ((line = br.readLine()) != null) {
                        if (!line.startsWith(empId + ",")) {
                            allLines.add(line);
                        }
                    }
                } catch (IOException ignored) {}
            }

            try (BufferedWriter bw = new BufferedWriter(new FileWriter("timesheets.csv"))) {
                if (allLines.isEmpty()) {
                    bw.write("EmpId,Date,TimeIn,TimeOut");
                    bw.newLine();
                } else {
                    for (String l : allLines) {
                        bw.write(l);
                        bw.newLine();
                    }
                }
                for (int i = 0; i < dates.size(); i++) {
                    String in = timeFields.get(i)[0].getText().trim();
                    String out = timeFields.get(i)[1].getText().trim();
                    if (!in.isEmpty() && !out.isEmpty()) {
                        bw.write(String.format("%s,%s,%s,%s", empId, dates.get(i), in, out));
                        bw.newLine();
                    }
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static Map<LocalDate, String[]> loadTimesheetMap(String empId) {
        Map<LocalDate, String[]> map = new HashMap<>();
        try (BufferedReader br = new BufferedReader(new FileReader("timesheets.csv"))) {
            String line;
            br.readLine(); // skip header
            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                String[] parts = line.split(",");
                if (parts.length >= 4 && parts[0].equals(empId)) {
                    try {
                        LocalDate date = LocalDate.parse(parts[1]);
                        String[] times = {parts[2], parts[3]};
                        map.put(date, times);
                    } catch (DateTimeParseException e) {
                        System.err.println("Skipping malformed date in timesheet: " + parts[1]);
                    }
                }
            }
        } catch (IOException e) {
            // file may not exist yet
        }
        return map;
    }
}