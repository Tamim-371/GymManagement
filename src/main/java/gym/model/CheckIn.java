/**
 * CheckIn.java
 * Model class representing member check-in/check-out records
 *
 * @author Gym Management System Team
 * @version 1.0
 */
package gym.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;


public class CheckIn {



    private int id;                           // Primary key
    private int memberId;                     // Foreign key to members
    private LocalDateTime checkInTime;        // Time of check-in
    private LocalDateTime checkOutTime;       // Time of check-out (nullable)
    private Integer durationMinutes;          // Duration of visit in minutes
    private String notes;                     // Additional notes


    private String memberName;                // Name of the member


    public CheckIn() {
        this.checkInTime = LocalDateTime.now();
    }


    public CheckIn(int memberId) {
        this();
        this.memberId = memberId;
    }


    public CheckIn(int id, int memberId, LocalDateTime checkInTime,
                   LocalDateTime checkOutTime, Integer durationMinutes, String notes) {
        this.id = id;
        this.memberId = memberId;
        this.checkInTime = checkInTime;
        this.checkOutTime = checkOutTime;
        this.durationMinutes = durationMinutes;
        this.notes = notes;
    }


    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getMemberId() {
        return memberId;
    }

    public void setMemberId(int memberId) {
        this.memberId = memberId;
    }

    public LocalDateTime getCheckInTime() {
        return checkInTime;
    }

    public void setCheckInTime(LocalDateTime checkInTime) {
        this.checkInTime = checkInTime;
    }

    public LocalDateTime getCheckOutTime() {
        return checkOutTime;
    }

    public void setCheckOutTime(LocalDateTime checkOutTime) {
        this.checkOutTime = checkOutTime;
        if (checkOutTime != null && checkInTime != null) {
            this.durationMinutes = (int) ChronoUnit.MINUTES.between(checkInTime, checkOutTime);
        }
    }

    public Integer getDurationMinutes() {
        return durationMinutes;
    }

    public void setDurationMinutes(Integer durationMinutes) {
        this.durationMinutes = durationMinutes;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public String getMemberName() {
        return memberName;
    }

    public void setMemberName(String memberName) {
        this.memberName = memberName;
    }


    public boolean isCurrentlyCheckedIn() {
        return checkOutTime == null;
    }


    public String getFormattedCheckInTime() {
        if (checkInTime != null) {
            return checkInTime.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
        }
        return "";
    }


    public String getFormattedCheckOutTime() {
        if (checkOutTime != null) {
            return checkOutTime.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
        }
        return "Still In";
    }


    public String getFormattedDuration() {
        if (durationMinutes == null) {
            if (checkInTime != null && checkOutTime == null) {
                // Calculate current duration for active check-in
                int currentMinutes = (int) ChronoUnit.MINUTES.between(checkInTime, LocalDateTime.now());
                return formatMinutes(currentMinutes) + " (ongoing)";
            }
            return "N/A";
        }
        return formatMinutes(durationMinutes);
    }


    private String formatMinutes(int minutes) {
        if (minutes < 60) {
            return minutes + " min";
        }
        int hours = minutes / 60;
        int mins = minutes % 60;
        if (mins == 0) {
            return hours + " hr";
        }
        return hours + " hr " + mins + " min";
    }


    public void checkOut() {
        this.checkOutTime = LocalDateTime.now();
        if (checkInTime != null) {
            this.durationMinutes = (int) ChronoUnit.MINUTES.between(checkInTime, checkOutTime);
        }
    }


    public String getCheckInDate() {
        if (checkInTime != null) {
            return checkInTime.format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
        }
        return "";
    }

    @Override
    public String toString() {
        return "CheckIn #" + id + " - Member " + memberId + " at " + getFormattedCheckInTime();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        CheckIn checkIn = (CheckIn) o;
        return id == checkIn.id;
    }

    @Override
    public int hashCode() {
        return 31 * id;
    }
}
