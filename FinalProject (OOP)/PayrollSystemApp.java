import java.awt.*;
import java.io.*;
import java.nio.file.*;
import java.util.List;
import javax.swing.*;

public class PayrollSystemApp extends JFrame {
    private JTextField usernameField;
    private JPasswordField passwordField;

    public PayrollSystemApp() {
        setTitle("Payroll System - Login");
        setSize(400, 250);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);
        initDataFiles();
        buildUI();
    }

    private void initDataFiles() {
        try {
            ensureDataFiles();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Error initializing data: " + e.getMessage(),
                    "Fatal", JOptionPane.ERROR_MESSAGE);
            System.exit(1);
        }
    }

    private void buildUI() {
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);

        JLabel title = new JLabel("PAYROLL SYSTEM LOGIN", JLabel.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 18));
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        panel.add(title, gbc);

        gbc.gridwidth = 1;
        gbc.gridy = 1;
        gbc.gridx = 0;
        panel.add(new JLabel("Username:"), gbc);
        usernameField = new JTextField(15);
        gbc.gridx = 1;
        panel.add(usernameField, gbc);

        gbc.gridy = 2;
        gbc.gridx = 0;
        panel.add(new JLabel("Password:"), gbc);
        passwordField = new JPasswordField(15);
        gbc.gridx = 1;
        panel.add(passwordField, gbc);

        JButton loginBtn = new JButton("Login");
        JButton exitBtn = new JButton("Exit");
        gbc.gridy = 3;
        gbc.gridx = 0;
        panel.add(loginBtn, gbc);
        gbc.gridx = 1;
        panel.add(exitBtn, gbc);

        loginBtn.addActionListener(e -> authenticate());
        exitBtn.addActionListener(e -> System.exit(0));

        add(panel);
        setVisible(true);
    }

    private void ensureDataFiles() throws IOException {
        Path empPath = Paths.get("employees.csv");
        if (!Files.exists(empPath)) {
            Files.createFile(empPath);
            try (BufferedWriter bw = new BufferedWriter(new FileWriter("employees.csv"))) {
                bw.write("ADMIN,Admin,User,,Regular,0,0,0,0,8:00-17:00,0,admin,ADMIN");
                bw.newLine();
                bw.write("EMP001,John,Doe,M,Regular,25000,5,5,2,8:00-17:00,0,pass,EMPLOYEE");
                bw.newLine();
                bw.write("EMP002,Jane,Smith,F,PartTime,120.50,0,0,0,8:00-17:00,0,pass,EMPLOYEE");
                bw.newLine();
            }
        } else {
            List<Employee> emps = FileStorage.getAllEmployees();
            if (emps.stream().noneMatch(e -> e.getEmpId().equals("EMP001"))) {
                try (BufferedWriter bw = new BufferedWriter(new FileWriter("employees.csv", true))) {
                    bw.newLine();
                    bw.write("EMP001,John,Doe,M,Regular,25000,5,5,2,8:00-17:00,0,pass,EMPLOYEE");
                }
            }
            if (emps.stream().noneMatch(e -> e.getEmpId().equals("EMP002"))) {
                try (BufferedWriter bw = new BufferedWriter(new FileWriter("employees.csv", true))) {
                    bw.newLine();
                    bw.write("EMP002,Jane,Smith,F,PartTime,120.50,0,0,0,8:00-17:00,0,pass,EMPLOYEE");
                }
            }
        }
    }

    private void authenticate() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword()).trim();

        if (username.equals("admin") && password.equals("admin")) {
            dispose();
            new AdminPanel();
        } else {
            Employee emp = FileStorage.findEmployeeByUsername(username);
            if (emp != null && emp.getPassword().equals(password)) {
                dispose();
                new EmployeePanel(emp);
            } else {
                JOptionPane.showMessageDialog(this,
                        emp == null ? "Employee ID not found." : "Incorrect password.",
                        "Login Failed", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            FileStorage.initFiles();
            new PayrollSystemApp();
        });
    }
}