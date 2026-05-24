import java.time.LocalDate;
import java.time.LocalTime;

public class TimeRecord {
    private String empId;
    private LocalDate date;
    private LocalTime timeIn;
    private LocalTime timeOut;
    private double hoursWorked;
    private double overtime;
    private double undertime;

    public TimeRecord(String empId, LocalDate date, LocalTime timeIn, LocalTime timeOut,
                      double hoursWorked, double overtime, double undertime) {
        this.empId = empId;
        this.date = date;
        this.timeIn = timeIn;
        this.timeOut = timeOut;
        this.hoursWorked = hoursWorked;
        this.overtime = overtime;
        this.undertime = undertime;
    }

    public String getEmpId() { return empId; }
    public LocalDate getDate() { return date; }
    public LocalTime getTimeIn() { return timeIn; }
    public LocalTime getTimeOut() { return timeOut; }
    public double getHoursWorked() { return hoursWorked; }
    public double getOvertime() { return overtime; }
    public double getUndertime() { return undertime; }

    public String toCSV() {
        return empId + "," + date + "," + timeIn + "," + timeOut + "," + hoursWorked + "," + overtime + "," + undertime;
    }

    public static TimeRecord fromCSV(String line) {
        String[] parts = line.split(",");
        if (parts.length < 7) return null;
        try {
            return new TimeRecord(parts[0], LocalDate.parse(parts[1]), LocalTime.parse(parts[2]),
                    LocalTime.parse(parts[3]), Double.parseDouble(parts[4]), Double.parseDouble(parts[5]), Double.parseDouble(parts[6]));
        } catch (Exception e) { return null; }
    }
}