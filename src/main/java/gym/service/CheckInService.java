/**
 * CheckInService.java
 * Service class for check-in/check-out business logic
 *
 * @author Gym Management System Team
 * @version 1.0
 */
package gym.service;

import gym.dao.CheckInDAO;
import gym.dao.MemberDAO;
import gym.model.CheckIn;
import gym.model.Member;
import gym.util.LoggerUtil;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * CheckInService - Handles check-in/check-out business logic
 * Uses ArrayList and HashMap (Collections Framework)
 */
public class CheckInService {

    // =========================================================================
    // INSTANCE VARIABLES
    // =========================================================================

    private CheckInDAO checkInDAO;
    private MemberDAO memberDAO;

    // Currently checked-in members using HashMap (member ID -> CheckIn)
    private HashMap<Integer, CheckIn> currentlyCheckedIn;

    // Today's check-ins cache using ArrayList
    private ArrayList<CheckIn> todaysCheckInsCache;
    private boolean cacheValid;

    // =========================================================================
    // CONSTRUCTOR
    // =========================================================================

    /**
     * Constructor - initializes DAOs and collections
     */
    public CheckInService() {
        this.checkInDAO = new CheckInDAO();
        this.memberDAO = new MemberDAO();
        this.currentlyCheckedIn = new HashMap<>();
        this.todaysCheckInsCache = new ArrayList<>();
        this.cacheValid = false;

        // Initialize currently checked-in map
        loadCurrentlyCheckedIn();
    }

    // =========================================================================
    // CHECK-IN OPERATIONS
    // =========================================================================

    /**
     * Check in a member
     * @param memberId Member ID
     * @return CheckIn record or null if failed
     */
    public CheckIn checkIn(int memberId) {
        try {
            // Check if member exists and is active
            Member member = memberDAO.findById(memberId);
            if (member == null) {
                LoggerUtil.warning("Check-in failed: Member not found - " + memberId);
                return null;
            }

            if (!member.isActive()) {
                LoggerUtil.warning("Check-in failed: Member not active - " + memberId);
                return null;
            }

            if (member.isExpired()) {
                LoggerUtil.warning("Check-in failed: Membership expired - " + memberId);
                return null;
            }

            // Check if already checked in
            if (isCheckedIn(memberId)) {
                LoggerUtil.warning("Check-in failed: Member already checked in - " + memberId);
                return null;
            }

            // Create check-in record
            CheckIn checkIn = new CheckIn(memberId);
            int id = checkInDAO.insert(checkIn);

            if (id > 0) {
                checkIn.setMemberName(member.getFullName());

                // Add to currently checked-in map
                currentlyCheckedIn.put(memberId, checkIn);

                invalidateCache();
                LoggerUtil.info("Member checked in: " + member.getFullName());
                return checkIn;
            }

        } catch (Exception e) {
            LoggerUtil.error("Error during check-in: " + e.getMessage());
        }

        return null;
    }

    /**
     * Check out a member
     * @param memberId Member ID
     * @return Updated CheckIn record or null if failed
     */
    public CheckIn checkOut(int memberId) {
        try {
            // Find active check-in
            CheckIn activeCheckIn = getActiveCheckIn(memberId);
            if (activeCheckIn == null) {
                LoggerUtil.warning("Check-out failed: No active check-in for member - " + memberId);
                return null;
            }

            // Perform check-out
            activeCheckIn.checkOut();

            boolean success = checkInDAO.checkOut(
                    activeCheckIn.getId(),
                    activeCheckIn.getCheckOutTime(),
                    activeCheckIn.getDurationMinutes()
            );

            if (success) {
                // Remove from currently checked-in map
                currentlyCheckedIn.remove(memberId);

                invalidateCache();
                LoggerUtil.info("Member checked out: " + activeCheckIn.getMemberName() +
                        " (Duration: " + activeCheckIn.getFormattedDuration() + ")");
                return activeCheckIn;
            }

        } catch (Exception e) {
            LoggerUtil.error("Error during check-out: " + e.getMessage());
        }

        return null;
    }

    /**
     * Check if member is currently checked in
     * @param memberId Member ID
     * @return true if checked in
     */
    public boolean isCheckedIn(int memberId) {
        // Check HashMap first
        if (currentlyCheckedIn.containsKey(memberId)) {
            return true;
        }

        // Verify with database
        CheckIn activeCheckIn = checkInDAO.findActiveCheckIn(memberId);
        if (activeCheckIn != null) {
            currentlyCheckedIn.put(memberId, activeCheckIn);
            return true;
        }

        return false;
    }

    /**
     * Get active check-in for a member
     * @param memberId Member ID
     * @return Active CheckIn or null
     */
    public CheckIn getActiveCheckIn(int memberId) {
        if (currentlyCheckedIn.containsKey(memberId)) {
            return currentlyCheckedIn.get(memberId);
        }

        CheckIn activeCheckIn = checkInDAO.findActiveCheckIn(memberId);
        if (activeCheckIn != null) {
            currentlyCheckedIn.put(memberId, activeCheckIn);
        }

        return activeCheckIn;
    }

    // =========================================================================
    // QUERY OPERATIONS
    // =========================================================================

    /**
     * Get all check-ins
     * @return List of all check-ins
     */
    public List<CheckIn> getAllCheckIns() {
        try {
            return checkInDAO.findAll();
        } catch (Exception e) {
            LoggerUtil.error("Error getting all check-ins: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    /**
     * Get today's check-ins
     * @return List of today's check-ins
     */
    public List<CheckIn> getTodaysCheckIns() {
        try {
            if (cacheValid && !todaysCheckInsCache.isEmpty()) {
                return new ArrayList<>(todaysCheckInsCache);
            }

            List<CheckIn> checkIns = checkInDAO.findTodaysCheckIns();
            todaysCheckInsCache.clear();
            todaysCheckInsCache.addAll(checkIns);
            cacheValid = true;

            return checkIns;

        } catch (Exception e) {
            LoggerUtil.error("Error getting today's check-ins: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    /**
     * Get currently checked-in members
     * @return List of active check-ins
     */
    public List<CheckIn> getCurrentlyCheckedIn() {
        try {
            return checkInDAO.findCurrentlyCheckedIn();
        } catch (Exception e) {
            LoggerUtil.error("Error getting currently checked in: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    /**
     * Get check-ins for a member
     * @param memberId Member ID
     * @return List of check-ins
     */
    public List<CheckIn> getCheckInsByMember(int memberId) {
        try {
            return checkInDAO.findByMemberId(memberId);
        } catch (Exception e) {
            LoggerUtil.error("Error getting check-ins by member: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    // =========================================================================
    // STATISTICS (Using HashMap)
    // =========================================================================

    /**
     * Get check-in statistics
     * @return Map of statistics
     */
    public Map<String, Object> getStatistics() {
        Map<String, Object> stats = new HashMap<>();

        stats.put("currentlyInGym", checkInDAO.countCurrentlyCheckedIn());
        stats.put("todaysCheckIns", checkInDAO.countTodaysCheckIns());
        stats.put("currentlyCheckedInMap", new HashMap<>(currentlyCheckedIn));

        // Calculate average duration for today
        List<CheckIn> todaysCompletedCheckIns = getTodaysCheckIns().stream()
                .filter(c -> c.getDurationMinutes() != null)
                .collect(java.util.stream.Collectors.toList());

        if (!todaysCompletedCheckIns.isEmpty()) {
            double avgDuration = todaysCompletedCheckIns.stream()
                    .mapToInt(CheckIn::getDurationMinutes)
                    .average()
                    .orElse(0.0);
            stats.put("averageDurationMinutes", avgDuration);
        }

        return stats;
    }

    /**
     * Get count of people currently in gym
     * @return Number of people in gym
     */
    public int getCurrentGymCount() {
        return checkInDAO.countCurrentlyCheckedIn();
    }

    /**
     * Get count of today's check-ins
     * @return Number of check-ins today
     */
    public int getTodaysCheckInCount() {
        return checkInDAO.countTodaysCheckIns();
    }

    // =========================================================================
    // UTILITY METHODS
    // =========================================================================

    /**
     * Load currently checked-in members into HashMap
     */
    private void loadCurrentlyCheckedIn() {
        try {
            currentlyCheckedIn.clear();
            List<CheckIn> checkedIn = checkInDAO.findCurrentlyCheckedIn();
            for (CheckIn checkIn : checkedIn) {
                currentlyCheckedIn.put(checkIn.getMemberId(), checkIn);
            }
            LoggerUtil.debug("Loaded " + currentlyCheckedIn.size() + " currently checked-in members");
        } catch (Exception e) {
            LoggerUtil.error("Error loading currently checked-in: " + e.getMessage());
        }
    }

    /**
     * Delete a check-in record
     * @param id CheckIn ID
     * @return true if deletion successful
     */
    public boolean deleteCheckIn(int id) {
        try {
            boolean success = checkInDAO.delete(id);
            if (success) {
                invalidateCache();
                loadCurrentlyCheckedIn();
            }
            return success;
        } catch (Exception e) {
            LoggerUtil.error("Error deleting check-in: " + e.getMessage());
            return false;
        }
    }

    /**
     * Invalidate cache
     */
    public void invalidateCache() {
        todaysCheckInsCache.clear();
        cacheValid = false;
    }

    /**
     * Refresh data
     */
    public void refresh() {
        invalidateCache();
        loadCurrentlyCheckedIn();
    }
}
