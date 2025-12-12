/**
 * MembershipExpiryChecker.java
 * Background thread for checking membership expirations
 *
 * @author Gym Management System Team
 * @version 1.0
 */
package gym.threads;

import gym.model.Member;
import gym.service.MemberService;
import gym.util.ConfigManager;
import gym.util.LoggerUtil;

import javax.swing.SwingUtilities;
import java.util.ArrayList;
import java.util.List;

/**
 * MembershipExpiryChecker - Periodically checks for expiring/expired memberships
 * Demonstrates multithreading as required by the assignment
 */
public class MembershipExpiryChecker extends Thread {

    // =========================================================================
    // INSTANCE VARIABLES
    // =========================================================================

    // Check interval in milliseconds
    private int checkInterval;

    // Flag to control thread execution
    private volatile boolean running;

    // Member service for database access
    private MemberService memberService;

    // Listeners for expiry notifications
    private List<ExpiryListener> listeners;

    // Last check results
    private List<Member> lastExpiringMembers;
    private List<Member> lastExpiredMembers;
    private int membershipsUpdated;

    // =========================================================================
    // INTERFACE FOR LISTENERS
    // =========================================================================

    /**
     * Interface for expiry event listeners
     */
    public interface ExpiryListener {
        void onExpiringMembersFound(List<Member> expiringMembers);
        void onExpiredMembersFound(List<Member> expiredMembers);
        void onMembershipsUpdated(int count);
    }

    // =========================================================================
    // CONSTRUCTOR
    // =========================================================================

    /**
     * Constructor - initializes the expiry checker thread
     */
    public MembershipExpiryChecker() {
        this.checkInterval = ConfigManager.getInstance().getExpiryCheckInterval();
        this.running = false;
        this.memberService = new MemberService();
        this.listeners = new ArrayList<>();
        this.lastExpiringMembers = new ArrayList<>();
        this.lastExpiredMembers = new ArrayList<>();
        this.membershipsUpdated = 0;

        // Set thread name and daemon status
        setName("MembershipExpiryChecker");
        setDaemon(true);

        LoggerUtil.info("MembershipExpiryChecker initialized with interval: " + checkInterval + "ms");
    }

    /**
     * Constructor with custom interval
     * @param intervalMs Check interval in milliseconds
     */
    public MembershipExpiryChecker(int intervalMs) {
        this();
        this.checkInterval = intervalMs;
    }

    // =========================================================================
    // THREAD EXECUTION
    // =========================================================================

    /**
     * Main thread execution method
     */
    @Override
    public void run() {
        running = true;
        LoggerUtil.info("MembershipExpiryChecker started");

        // Perform initial check immediately
        performCheck();

        while (running) {
            try {
                // Sleep for the check interval
                Thread.sleep(checkInterval);

                // Perform expiry check
                performCheck();

            } catch (InterruptedException e) {
                if (!running) {
                    LoggerUtil.info("MembershipExpiryChecker interrupted and stopping");
                    break;
                }
            } catch (Exception e) {
                LoggerUtil.error("Error in MembershipExpiryChecker: " + e.getMessage());
            }
        }

        LoggerUtil.info("MembershipExpiryChecker stopped");
    }

    /**
     * Perform the expiry check
     */
    private void performCheck() {
        try {
            LoggerUtil.debug("Performing membership expiry check...");

            // Find expiring memberships (within 7 days)
            List<Member> expiringMembers = memberService.getExpiringMembers();
            lastExpiringMembers = new ArrayList<>(expiringMembers);

            if (!expiringMembers.isEmpty()) {
                LoggerUtil.info("Found " + expiringMembers.size() + " members with expiring memberships");
                notifyExpiringMembers(expiringMembers);
            }

            // Find and update expired memberships
            List<Member> expiredMembers = memberService.getExpiredMembers();
            lastExpiredMembers = new ArrayList<>(expiredMembers);

            if (!expiredMembers.isEmpty()) {
                LoggerUtil.info("Found " + expiredMembers.size() + " members with expired memberships");
                notifyExpiredMembers(expiredMembers);

                // Update expired memberships status
                int updated = memberService.updateExpiredMemberships();
                if (updated > 0) {
                    membershipsUpdated = updated;
                    notifyMembershipsUpdated(updated);
                    LoggerUtil.info("Updated " + updated + " expired membership statuses");
                }
            }

        } catch (Exception e) {
            LoggerUtil.error("Error during expiry check: " + e.getMessage());
        }
    }

    // =========================================================================
    // NOTIFICATION METHODS
    // =========================================================================

    /**
     * Notify listeners about expiring memberships
     * @param members List of expiring members
     */
    private void notifyExpiringMembers(List<Member> members) {
        SwingUtilities.invokeLater(() -> {
            for (ExpiryListener listener : listeners) {
                try {
                    listener.onExpiringMembersFound(members);
                } catch (Exception e) {
                    LoggerUtil.error("Error notifying expiry listener: " + e.getMessage());
                }
            }
        });
    }

    /**
     * Notify listeners about expired memberships
     * @param members List of expired members
     */
    private void notifyExpiredMembers(List<Member> members) {
        SwingUtilities.invokeLater(() -> {
            for (ExpiryListener listener : listeners) {
                try {
                    listener.onExpiredMembersFound(members);
                } catch (Exception e) {
                    LoggerUtil.error("Error notifying expiry listener: " + e.getMessage());
                }
            }
        });
    }

    /**
     * Notify listeners about updated memberships
     * @param count Number of updated memberships
     */
    private void notifyMembershipsUpdated(int count) {
        SwingUtilities.invokeLater(() -> {
            for (ExpiryListener listener : listeners) {
                try {
                    listener.onMembershipsUpdated(count);
                } catch (Exception e) {
                    LoggerUtil.error("Error notifying expiry listener: " + e.getMessage());
                }
            }
        });
    }

    // =========================================================================
    // CONTROL METHODS
    // =========================================================================

    /**
     * Start the expiry checker thread
     */
    public void startChecking() {
        if (!isAlive()) {
            running = true;
            start();
        }
    }

    /**
     * Stop the expiry checker thread
     */
    public void stopChecking() {
        running = false;
        interrupt();
    }

    /**
     * Check if thread is running
     * @return true if running
     */
    public boolean isRunning() {
        return running && isAlive();
    }

    /**
     * Force an immediate check
     */
    public void forceCheck() {
        if (running) {
            performCheck();
        }
    }

    // =========================================================================
    // LISTENER MANAGEMENT
    // =========================================================================

    /**
     * Add an expiry listener
     * @param listener Listener to add
     */
    public void addExpiryListener(ExpiryListener listener) {
        if (!listeners.contains(listener)) {
            listeners.add(listener);
        }
    }

    /**
     * Remove an expiry listener
     * @param listener Listener to remove
     */
    public void removeExpiryListener(ExpiryListener listener) {
        listeners.remove(listener);
    }

    /**
     * Clear all listeners
     */
    public void clearListeners() {
        listeners.clear();
    }

    // =========================================================================
    // GETTERS
    // =========================================================================

    /**
     * Get last expiring members list
     * @return List of expiring members
     */
    public List<Member> getLastExpiringMembers() {
        return new ArrayList<>(lastExpiringMembers);
    }

    /**
     * Get last expired members list
     * @return List of expired members
     */
    public List<Member> getLastExpiredMembers() {
        return new ArrayList<>(lastExpiredMembers);
    }

    /**
     * Get count of last memberships updated
     * @return Count of updated memberships
     */
    public int getLastMembershipsUpdated() {
        return membershipsUpdated;
    }

    /**
     * Set check interval
     * @param intervalMs Interval in milliseconds
     */
    public void setCheckInterval(int intervalMs) {
        this.checkInterval = intervalMs;
    }

    /**
     * Get check interval
     * @return Interval in milliseconds
     */
    public int getCheckInterval() {
        return checkInterval;
    }
}
