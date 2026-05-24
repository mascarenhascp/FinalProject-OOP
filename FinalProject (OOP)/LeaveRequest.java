import java.time.LocalDate;

public class LeaveRequest {
    private String empId;
    private LocalDate startDate;
    private LocalDate endDate;
    private String leaveType;
    private String status;

    public LeaveRequest(String empId, LocalDate startDate, LocalDate endDate, String leaveType, String status) {
        this.empId = empId;
        this.startDate = startDate;
        this.endDate = endDate;
        this.leaveType = leaveType;
        this.status = status;
    }

    public String getEmpId() { return empId; }
    public LocalDate getStartDate() { return startDate; }
    public LocalDate getEndDate() { return endDate; }
    public String getLeaveType() { return leaveType; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String toCSV() {
        return empId + "," + startDate + "," + endDate + "," + leaveType + "," + status;
    }

    public static LeaveRequest fromCSV(String line) {
        String[] parts = line.split(",");
        if (parts.length < 5) return null;
        return new LeaveRequest(parts[0], LocalDate.parse(parts[1]), LocalDate.parse(parts[2]), parts[3], parts[4]);
    }
}