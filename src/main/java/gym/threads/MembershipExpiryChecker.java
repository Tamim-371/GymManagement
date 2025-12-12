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


public class MembershipExpiryChecker extends Thread {


    private int checkInterval;

    private volatile boolean running;

    private MemberService memberService;

    private List<ExpiryListener> listeners;

    private List<Member> lastExpiringMembers;
    private List<Member> lastExpiredMembers;
    private int membershipsUpdated;


    public interface ExpiryListener {
        void onExpiringMembersFound(List<Member> expiringMembers);
        void onExpiredMembersFound(List<Member> expiredMembers);
        void onMembershipsUpdated(int count);
    }


    public MembershipExpiryChecker() {
        this.checkInterval = ConfigManager.getInstance().getExpiryCheckInterval();
        this.running = false;
        this.memberService = new MemberService();
        this.listeners = new ArrayList<>();
        this.lastExpiringMembers = new ArrayList<>();
        this.lastExpiredMembers = new ArrayList<>();
        this.membershipsUpdated = 0;

        setName("MembershipExpiryChecker");
        setDaemon(true);

        LoggerUtil.info("MembershipExpiryChecker initialized with interval: " + checkInterval + "ms");
    }


    public MembershipExpiryChecker(int intervalMs) {
        this();
        this.checkInterval = intervalMs;
    }


    @Override
    public void run() {
        running = true;
        LoggerUtil.info("MembershipExpiryChecker started");

        performCheck();

        while (running) {
            try {
                Thread.sleep(checkInterval);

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


    private void performCheck() {
        try {
            LoggerUtil.debug("Performing membership expiry check...");

            List<Member> expiringMembers = memberService.getExpiringMembers();
            lastExpiringMembers = new ArrayList<>(expiringMembers);

            if (!expiringMembers.isEmpty()) {
                LoggerUtil.info("Found " + expiringMembers.size() + " members with expiring memberships");
                notifyExpiringMembers(expiringMembers);
            }

            List<Member> expiredMembers = memberService.getExpiredMembers();
            lastExpiredMembers = new ArrayList<>(expiredMembers);

            if (!expiredMembers.isEmpty()) {
                LoggerUtil.info("Found " + expiredMembers.size() + " members with expired memberships");
                notifyExpiredMembers(expiredMembers);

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


    public void startChecking() {
        if (!isAlive()) {
            running = true;
            start();
        }
    }


    public void stopChecking() {
        running = false;
        interrupt();
    }


    public boolean isRunning() {
        return running && isAlive();
    }


    public void forceCheck() {
        if (running) {
            performCheck();
        }
    }


    public void addExpiryListener(ExpiryListener listener) {
        if (!listeners.contains(listener)) {
            listeners.add(listener);
        }
    }


    public void removeExpiryListener(ExpiryListener listener) {
        listeners.remove(listener);
    }


    public void clearListeners() {
        listeners.clear();
    }

    public List<Member> getLastExpiringMembers() {
        return new ArrayList<>(lastExpiringMembers);
    }


    public List<Member> getLastExpiredMembers() {
        return new ArrayList<>(lastExpiredMembers);
    }


    public int getLastMembershipsUpdated() {
        return membershipsUpdated;
    }


    public void setCheckInterval(int intervalMs) {
        this.checkInterval = intervalMs;
    }


    public int getCheckInterval() {
        return checkInterval;
    }
}
