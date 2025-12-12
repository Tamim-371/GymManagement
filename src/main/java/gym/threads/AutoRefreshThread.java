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


public class AutoRefreshThread extends Thread {


    private int refreshInterval;

    private volatile boolean running;

    private volatile boolean paused;

    private List<RefreshListener> listeners;

    private long lastRefreshTime;


    public interface RefreshListener {
        void onRefresh();
    }


    public AutoRefreshThread() {
        this.refreshInterval = ConfigManager.getInstance().getRefreshInterval();
        this.running = false;
        this.paused = false;
        this.listeners = new ArrayList<>();
        this.lastRefreshTime = 0;

        setName("AutoRefreshThread");
        setDaemon(true);

        LoggerUtil.info("AutoRefreshThread initialized with interval: " + refreshInterval + "ms");
    }


    public AutoRefreshThread(int intervalMs) {
        this();
        this.refreshInterval = intervalMs;
    }


    @Override
    public void run() {
        running = true;
        LoggerUtil.info("AutoRefreshThread started");

        while (running) {
            try {
                Thread.sleep(refreshInterval);

                if (paused) {
                    continue;
                }

                performRefresh();

            } catch (InterruptedException e) {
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


    private void performRefresh() {
        lastRefreshTime = System.currentTimeMillis();
        LoggerUtil.debug("AutoRefresh triggered at: " + lastRefreshTime);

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


    public void startRefresh() {
        if (!isAlive()) {
            running = true;
            start();
        } else {
            running = true;
            paused = false;
        }
    }

    public void stopRefresh() {
        running = false;
        interrupt(); // Interrupt the sleep
    }

    public void pauseRefresh() {
        paused = true;
        LoggerUtil.debug("AutoRefresh paused");
    }

    public void resumeRefresh() {
        paused = false;
        LoggerUtil.debug("AutoRefresh resumed");
    }

    public boolean isRunning() {
        return running && isAlive();
    }


    public boolean isPaused() {
        return paused;
    }


    public void forceRefresh() {
        if (running) {
            performRefresh();
        }
    }

    public void addRefreshListener(RefreshListener listener) {
        if (!listeners.contains(listener)) {
            listeners.add(listener);
            LoggerUtil.debug("Refresh listener added. Total listeners: " + listeners.size());
        }
    }


    public void removeRefreshListener(RefreshListener listener) {
        listeners.remove(listener);
        LoggerUtil.debug("Refresh listener removed. Total listeners: " + listeners.size());
    }


    public void clearListeners() {
        listeners.clear();
    }


    public int getListenerCount() {
        return listeners.size();
    }

    public void setRefreshInterval(int intervalMs) {
        this.refreshInterval = intervalMs;
        LoggerUtil.info("Refresh interval changed to: " + intervalMs + "ms");
    }


    public int getRefreshInterval() {
        return refreshInterval;
    }


    public long getLastRefreshTime() {
        return lastRefreshTime;
    }


    public long getTimeSinceLastRefresh() {
        if (lastRefreshTime == 0) {
            return -1;
        }
        return System.currentTimeMillis() - lastRefreshTime;
    }
}
