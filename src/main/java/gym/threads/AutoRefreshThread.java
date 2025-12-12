/**
 * AutoRefreshThread.java
 * Background thread for auto-refreshing data tables
 *
 * @author Gym Management System Team
 * @version 1.0
 */
package gym.threads;

import gym.util.ConfigManager;
import gym.util.LoggerUtil;

import javax.swing.SwingUtilities;
import java.util.ArrayList;
import java.util.List;

/**
 * AutoRefreshThread - Periodically refreshes data in the background
 * Demonstrates multithreading as required by the assignment
 */
public class AutoRefreshThread extends Thread {

    // =========================================================================
    // INSTANCE VARIABLES
    // =========================================================================

    // Refresh interval in milliseconds
    private int refreshInterval;

    // Flag to control thread execution
    private volatile boolean running;

    // Flag to indicate if thread is paused
    private volatile boolean paused;

    // List of refresh listeners
    private List<RefreshListener> listeners;

    // Last refresh timestamp
    private long lastRefreshTime;

    // =========================================================================
    // INTERFACE FOR LISTENERS
    // =========================================================================

    /**
     * Interface for refresh event listeners
     */
    public interface RefreshListener {
        void onRefresh();
    }

    // =========================================================================
    // CONSTRUCTOR
    // =========================================================================

    /**
     * Constructor - initializes the auto-refresh thread
     */
    public AutoRefreshThread() {
        this.refreshInterval = ConfigManager.getInstance().getRefreshInterval();
        this.running = false;
        this.paused = false;
        this.listeners = new ArrayList<>();
        this.lastRefreshTime = 0;

        // Set thread name and daemon status
        setName("AutoRefreshThread");
        setDaemon(true); // Thread will terminate when main application exits

        LoggerUtil.info("AutoRefreshThread initialized with interval: " + refreshInterval + "ms");
    }

    /**
     * Constructor with custom interval
     * @param intervalMs Refresh interval in milliseconds
     */
    public AutoRefreshThread(int intervalMs) {
        this();
        this.refreshInterval = intervalMs;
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
        LoggerUtil.info("AutoRefreshThread started");

        while (running) {
            try {
                // Sleep for the refresh interval
                Thread.sleep(refreshInterval);

                // Skip refresh if paused
                if (paused) {
                    continue;
                }

                // Perform refresh
                performRefresh();

            } catch (InterruptedException e) {
                // Thread was interrupted, check if we should stop
                if (!running) {
                    LoggerUtil.info("AutoRefreshThread interrupted and stopping");
                    break;
                }
            } catch (Exception e) {
                LoggerUtil.error("Error in AutoRefreshThread: " + e.getMessage());
            }
        }

        LoggerUtil.info("AutoRefreshThread stopped");
    }

    /**
     * Perform the refresh operation
     */
    private void performRefresh() {
        lastRefreshTime = System.currentTimeMillis();
        LoggerUtil.debug("AutoRefresh triggered at: " + lastRefreshTime);

        // Notify all listeners on the Event Dispatch Thread
        SwingUtilities.invokeLater(() -> {
            for (RefreshListener listener : listeners) {
                try {
                    listener.onRefresh();
                } catch (Exception e) {
                    LoggerUtil.error("Error notifying refresh listener: " + e.getMessage());
                }
            }
        });
    }

    // =========================================================================
    // CONTROL METHODS
    // =========================================================================

    /**
     * Start the auto-refresh thread
     */
    public void startRefresh() {
        if (!isAlive()) {
            running = true;
            start();
        } else {
            running = true;
            paused = false;
        }
    }

    /**
     * Stop the auto-refresh thread
     */
    public void stopRefresh() {
        running = false;
        interrupt(); // Interrupt the sleep
    }

    /**
     * Pause the auto-refresh
     */
    public void pauseRefresh() {
        paused = true;
        LoggerUtil.debug("AutoRefresh paused");
    }

    /**
     * Resume the auto-refresh
     */
    public void resumeRefresh() {
        paused = false;
        LoggerUtil.debug("AutoRefresh resumed");
    }

    /**
     * Check if refresh is running
     * @return true if running
     */
    public boolean isRunning() {
        return running && isAlive();
    }

    /**
     * Check if refresh is paused
     * @return true if paused
     */
    public boolean isPaused() {
        return paused;
    }

    /**
     * Force an immediate refresh
     */
    public void forceRefresh() {
        if (running) {
            performRefresh();
        }
    }

    // =========================================================================
    // LISTENER MANAGEMENT
    // =========================================================================

    /**
     * Add a refresh listener
     * @param listener Listener to add
     */
    public void addRefreshListener(RefreshListener listener) {
        if (!listeners.contains(listener)) {
            listeners.add(listener);
            LoggerUtil.debug("Refresh listener added. Total listeners: " + listeners.size());
        }
    }

    /**
     * Remove a refresh listener
     * @param listener Listener to remove
     */
    public void removeRefreshListener(RefreshListener listener) {
        listeners.remove(listener);
        LoggerUtil.debug("Refresh listener removed. Total listeners: " + listeners.size());
    }

    /**
     * Remove all listeners
     */
    public void clearListeners() {
        listeners.clear();
    }

    /**
     * Get number of listeners
     * @return Listener count
     */
    public int getListenerCount() {
        return listeners.size();
    }

    // =========================================================================
    // CONFIGURATION
    // =========================================================================

    /**
     * Set refresh interval
     * @param intervalMs Interval in milliseconds
     */
    public void setRefreshInterval(int intervalMs) {
        this.refreshInterval = intervalMs;
        LoggerUtil.info("Refresh interval changed to: " + intervalMs + "ms");
    }

    /**
     * Get refresh interval
     * @return Interval in milliseconds
     */
    public int getRefreshInterval() {
        return refreshInterval;
    }

    /**
     * Get last refresh time
     * @return Timestamp of last refresh
     */
    public long getLastRefreshTime() {
        return lastRefreshTime;
    }

    /**
     * Get time since last refresh
     * @return Milliseconds since last refresh
     */
    public long getTimeSinceLastRefresh() {
        if (lastRefreshTime == 0) {
            return -1;
        }
        return System.currentTimeMillis() - lastRefreshTime;
    }
}
