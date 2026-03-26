package gymmanagement.model;

import java.time.LocalDate;
import java.time.LocalTime;

public class AttendanceEntry {
    private final String memberId;
    private final LocalDate date;
    private final String status;
    private final LocalTime checkIn;
    private final LocalTime checkOut;

    public AttendanceEntry(String memberId, LocalDate date, String status, LocalTime checkIn, LocalTime checkOut) {
        this.memberId = memberId;
        this.date = date;
        this.status = status;
        this.checkIn = checkIn;
        this.checkOut = checkOut;
    }

    public String getMemberId() {
        return memberId;
    }

    public LocalDate getDate() {
        return date;
    }

    public String getStatus() {
        return status;
    }

    public LocalTime getCheckIn() {
        return checkIn;
    }

    public LocalTime getCheckOut() {
        return checkOut;
    }
}
