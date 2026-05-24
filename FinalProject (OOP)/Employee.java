import java.io.Serializable;

public class Employee implements Serializable {
    private String empId;
    private String firstName, lastName, middleName;
    private String status;
    private double baseSalary;
    private double sickLeaveCredits, vacationLeaveCredits, emergencyLeaveCredits;
    private String workSchedule;
    private double loanAmount;
    private String password;
    private String role;

    public Employee() {}

    public Employee(String empId, String firstName, String lastName, String middleName,
                    String status, double baseSalary, double sickLeave, double vacationLeave,
                    double emergencyLeave, String workSchedule, double loan, String password, String role) {
        this.empId = empId;
        this.firstName = firstName;
        this.lastName = lastName;
        this.middleName = middleName;
        this.status = status;
        this.baseSalary = baseSalary;
        this.sickLeaveCredits = sickLeave;
        this.vacationLeaveCredits = vacationLeave;
        this.emergencyLeaveCredits = emergencyLeave;
        this.workSchedule = workSchedule;
        this.loanAmount = loan;
        this.password = password;
        this.role = role;
    }

    public String getEmpId() { return empId; }
    public void setEmpId(String empId) { this.empId = empId; }
    public String getFirstName() { return firstName; }
    public String getLastName() { return lastName; }
    public String getMiddleName() { return middleName; }
    public String getFullName() { return lastName + ", " + firstName + " " + middleName; }
    public String getStatus() { return status; }
    public double getBaseSalary() { return baseSalary; }
    public double getSickLeaveCredits() { return sickLeaveCredits; }
    public double getVacationLeaveCredits() { return vacationLeaveCredits; }
    public double getEmergencyLeaveCredits() { return emergencyLeaveCredits; }
    public String getWorkSchedule() { return workSchedule; }
    public double getLoanAmount() { return loanAmount; }
    public void setLoanAmount(double loan) { this.loanAmount = loan; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public String getRole() { return role; }

    public double getHourlyRate() {
        if (status.equalsIgnoreCase("PartTime")) {
            return baseSalary;
        }
        return baseSalary / (22 * 8);
    }
}