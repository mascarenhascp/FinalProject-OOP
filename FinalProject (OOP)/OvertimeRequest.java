import java.time.LocalDate;

public class OvertimeRequest {
    private String empId;
    private LocalDate date;
    private double hours;
    private String status;

    public OvertimeRequest(String empId, LocalDate date, double hours, String status) {
        this.empId = empId;
        this.date = date;
        this.hours = hours;
        this.status = status;
    }

    public String getEmpId() { return empId; }
    public LocalDate getDate() { return date; }
    public double getHours() { return hours; }
    public void setHours(double hours) { this.hours = hours; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String toCSV() {
        return empId + "," + date + "," + hours + "," + status;
    }

    public static OvertimeRequest fromCSV(String line) {
        String[] parts = line.split(",");
        if (parts.length < 4) return null;
        return new OvertimeRequest(parts[0], LocalDate.parse(parts[1]), Double.parseDouble(parts[2]), parts[3]);
    }
}