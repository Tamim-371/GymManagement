/**
 * CheckInDAO.java
 * Data Access Object for CheckIn entity - handles database operations
 *
 * @author Gym Management System Team
 * @version 1.0
 */
package gym.dao;

import gym.model.CheckIn;
import gym.util.DatabaseConnection;
import gym.util.LoggerUtil;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;


public class CheckInDAO {


    private static final String INSERT_CHECKIN =
            "INSERT INTO checkins (member_id, check_in_time, notes) VALUES (?, ?, ?)";

    private static final String SELECT_ALL_CHECKINS =
            "SELECT c.*, m.first_name || ' ' || m.last_name as member_name " +
                    "FROM checkins c " +
                    "LEFT JOIN members m ON c.member_id = m.id " +
                    "ORDER BY c.check_in_time DESC";

    private static final String SELECT_CHECKIN_BY_ID =
            "SELECT c.*, m.first_name || ' ' || m.last_name as member_name " +
                    "FROM checkins c " +
                    "LEFT JOIN members m ON c.member_id = m.id " +
                    "WHERE c.id = ?";

    private static final String SELECT_CHECKINS_BY_MEMBER =
            "SELECT c.*, m.first_name || ' ' || m.last_name as member_name " +
                    "FROM checkins c " +
                    "LEFT JOIN members m ON c.member_id = m.id " +
                    "WHERE c.member_id = ? ORDER BY c.check_in_time DESC";

    private static final String SELECT_ACTIVE_CHECKIN =
            "SELECT c.*, m.first_name || ' ' || m.last_name as member_name " +
                    "FROM checkins c " +
                    "LEFT JOIN members m ON c.member_id = m.id " +
                    "WHERE c.member_id = ? AND c.check_out_time IS NULL " +
                    "ORDER BY c.check_in_time DESC LIMIT 1";

    private static final String SELECT_TODAYS_CHECKINS =
            "SELECT c.*, m.first_name || ' ' || m.last_name as member_name " +
                    "FROM checkins c " +
                    "LEFT JOIN members m ON c.member_id = m.id " +
                    "WHERE date(c.check_in_time) = date('now') " +
                    "ORDER BY c.check_in_time DESC";

    private static final String SELECT_CURRENTLY_CHECKED_IN =
            "SELECT c.*, m.first_name || ' ' || m.last_name as member_name " +
                    "FROM checkins c " +
                    "LEFT JOIN members m ON c.member_id = m.id " +
                    "WHERE c.check_out_time IS NULL " +
                    "ORDER BY c.check_in_time DESC";

    private static final String UPDATE_CHECKOUT =
            "UPDATE checkins SET check_out_time = ?, duration_minutes = ? WHERE id = ?";

    private static final String DELETE_CHECKIN =
            "DELETE FROM checkins WHERE id = ?";

    private static final String COUNT_CHECKINS_TODAY =
            "SELECT COUNT(*) FROM checkins WHERE date(check_in_time) = date('now')";

    private static final String COUNT_CURRENTLY_CHECKED_IN =
            "SELECT COUNT(*) FROM checkins WHERE check_out_time IS NULL";



    private DatabaseConnection dbConnection;


    public CheckInDAO() {
        this.dbConnection = DatabaseConnection.getInstance();
    }




    public int insert(CheckIn checkIn) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            conn = dbConnection.getConnection();
            pstmt = conn.prepareStatement(INSERT_CHECKIN, Statement.RETURN_GENERATED_KEYS);

            pstmt.setInt(1, checkIn.getMemberId());
            pstmt.setString(2, checkIn.getCheckInTime() != null ?
                    checkIn.getCheckInTime().toString().replace("T", " ") :
                    LocalDateTime.now().toString().replace("T", " "));
            pstmt.setString(3, checkIn.getNotes());

            int affectedRows = pstmt.executeUpdate();

            if (affectedRows > 0) {
                rs = pstmt.getGeneratedKeys();
                if (rs.next()) {
                    int generatedId = rs.getInt(1);
                    checkIn.setId(generatedId);
                    LoggerUtil.logDatabaseOperation("CREATE", "checkins", generatedId);
                    return generatedId;
                }
            }

        } catch (SQLException e) {
            LoggerUtil.error("Failed to insert check-in: " + e.getMessage());
        } finally {
            closeResources(rs, pstmt);
        }

        return -1;
    }





    public List<CheckIn> findAll() {
        List<CheckIn> checkIns = new ArrayList<>();
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            conn = dbConnection.getConnection();
            pstmt = conn.prepareStatement(SELECT_ALL_CHECKINS);
            rs = pstmt.executeQuery();

            while (rs.next()) {
                checkIns.add(mapResultSetToCheckIn(rs));
            }

            LoggerUtil.debug("Retrieved " + checkIns.size() + " check-ins from database");

        } catch (SQLException e) {
            LoggerUtil.error("Failed to retrieve check-ins: " + e.getMessage());
        } finally {
            closeResources(rs, pstmt);
        }

        return checkIns;
    }


    public CheckIn findById(int id) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            conn = dbConnection.getConnection();
            pstmt = conn.prepareStatement(SELECT_CHECKIN_BY_ID);
            pstmt.setInt(1, id);
            rs = pstmt.executeQuery();

            if (rs.next()) {
                return mapResultSetToCheckIn(rs);
            }

        } catch (SQLException e) {
            LoggerUtil.error("Failed to find check-in by ID: " + e.getMessage());
        } finally {
            closeResources(rs, pstmt);
        }

        return null;
    }


    public List<CheckIn> findByMemberId(int memberId) {
        List<CheckIn> checkIns = new ArrayList<>();
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            conn = dbConnection.getConnection();
            pstmt = conn.prepareStatement(SELECT_CHECKINS_BY_MEMBER);
            pstmt.setInt(1, memberId);
            rs = pstmt.executeQuery();

            while (rs.next()) {
                checkIns.add(mapResultSetToCheckIn(rs));
            }

        } catch (SQLException e) {
            LoggerUtil.error("Failed to find check-ins by member: " + e.getMessage());
        } finally {
            closeResources(rs, pstmt);
        }

        return checkIns;
    }


    public CheckIn findActiveCheckIn(int memberId) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            conn = dbConnection.getConnection();
            pstmt = conn.prepareStatement(SELECT_ACTIVE_CHECKIN);
            pstmt.setInt(1, memberId);
            rs = pstmt.executeQuery();

            if (rs.next()) {
                return mapResultSetToCheckIn(rs);
            }

        } catch (SQLException e) {
            LoggerUtil.error("Failed to find active check-in: " + e.getMessage());
        } finally {
            closeResources(rs, pstmt);
        }

        return null;
    }



    public List<CheckIn> findTodaysCheckIns() {
        List<CheckIn> checkIns = new ArrayList<>();
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            conn = dbConnection.getConnection();
            pstmt = conn.prepareStatement(SELECT_TODAYS_CHECKINS);
            rs = pstmt.executeQuery();

            while (rs.next()) {
                checkIns.add(mapResultSetToCheckIn(rs));
            }

        } catch (SQLException e) {
            LoggerUtil.error("Failed to find today's check-ins: " + e.getMessage());
        } finally {
            closeResources(rs, pstmt);
        }

        return checkIns;
    }


    public List<CheckIn> findCurrentlyCheckedIn() {
        List<CheckIn> checkIns = new ArrayList<>();
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            conn = dbConnection.getConnection();
            pstmt = conn.prepareStatement(SELECT_CURRENTLY_CHECKED_IN);
            rs = pstmt.executeQuery();

            while (rs.next()) {
                checkIns.add(mapResultSetToCheckIn(rs));
            }

        } catch (SQLException e) {
            LoggerUtil.error("Failed to find currently checked in: " + e.getMessage());
        } finally {
            closeResources(rs, pstmt);
        }

        return checkIns;
    }




    public boolean checkOut(int checkInId, LocalDateTime checkOutTime, int durationMinutes) {
        Connection conn = null;
        PreparedStatement pstmt = null;

        try {
            conn = dbConnection.getConnection();
            pstmt = conn.prepareStatement(UPDATE_CHECKOUT);

            pstmt.setString(1, checkOutTime.toString().replace("T", " "));
            pstmt.setInt(2, durationMinutes);
            pstmt.setInt(3, checkInId);

            int affectedRows = pstmt.executeUpdate();

            if (affectedRows > 0) {
                LoggerUtil.logDatabaseOperation("UPDATE", "checkins", checkInId);
                return true;
            }

        } catch (SQLException e) {
            LoggerUtil.error("Failed to check out: " + e.getMessage());
        } finally {
            closeResources(null, pstmt);
        }

        return false;
    }


    public boolean delete(int id) {
        Connection conn = null;
        PreparedStatement pstmt = null;

        try {
            conn = dbConnection.getConnection();
            pstmt = conn.prepareStatement(DELETE_CHECKIN);
            pstmt.setInt(1, id);

            int affectedRows = pstmt.executeUpdate();

            if (affectedRows > 0) {
                LoggerUtil.logDatabaseOperation("DELETE", "checkins", id);
                return true;
            }

        } catch (SQLException e) {
            LoggerUtil.error("Failed to delete check-in: " + e.getMessage());
        } finally {
            closeResources(null, pstmt);
        }

        return false;
    }



    public int countTodaysCheckIns() {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            conn = dbConnection.getConnection();
            pstmt = conn.prepareStatement(COUNT_CHECKINS_TODAY);
            rs = pstmt.executeQuery();

            if (rs.next()) {
                return rs.getInt(1);
            }

        } catch (SQLException e) {
            LoggerUtil.error("Failed to count today's check-ins: " + e.getMessage());
        } finally {
            closeResources(rs, pstmt);
        }

        return 0;
    }


    public int countCurrentlyCheckedIn() {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            conn = dbConnection.getConnection();
            pstmt = conn.prepareStatement(COUNT_CURRENTLY_CHECKED_IN);
            rs = pstmt.executeQuery();

            if (rs.next()) {
                return rs.getInt(1);
            }

        } catch (SQLException e) {
            LoggerUtil.error("Failed to count currently checked in: " + e.getMessage());
        } finally {
            closeResources(rs, pstmt);
        }

        return 0;
    }


    private CheckIn mapResultSetToCheckIn(ResultSet rs) throws SQLException {
        CheckIn checkIn = new CheckIn();
        checkIn.setId(rs.getInt("id"));
        checkIn.setMemberId(rs.getInt("member_id"));

        String checkInTimeStr = rs.getString("check_in_time");
        if (checkInTimeStr != null) {
            checkIn.setCheckInTime(LocalDateTime.parse(checkInTimeStr.replace(" ", "T")));
        }

        String checkOutTimeStr = rs.getString("check_out_time");
        if (checkOutTimeStr != null && !checkOutTimeStr.isEmpty()) {
            checkIn.setCheckOutTime(LocalDateTime.parse(checkOutTimeStr.replace(" ", "T")));
        }

        int duration = rs.getInt("duration_minutes");
        if (!rs.wasNull()) {
            checkIn.setDurationMinutes(duration);
        }

        checkIn.setNotes(rs.getString("notes"));


        try {
            checkIn.setMemberName(rs.getString("member_name"));
        } catch (SQLException e) {
            // This column might not exist in all queries
        }

        return checkIn;
    }


    private void closeResources(ResultSet rs, PreparedStatement pstmt) {
        try {
            if (rs != null) rs.close();
            if (pstmt != null) pstmt.close();
        } catch (SQLException e) {
            LoggerUtil.error("Error closing resources: " + e.getMessage());
        }
    }
}
