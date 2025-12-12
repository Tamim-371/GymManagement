/**
 * BackgroundDataLoader.java
 * Background thread for loading data with progress indication
 *
 * @author Gym Management System Team
 * @version 1.0
 */
package gym.threads;

import gym.service.*;
import gym.util.DatabaseConnection;
import gym.util.LoggerUtil;

import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;
import java.util.ArrayList;
import java.util.List;


public class BackgroundDataLoader extends SwingWorker<Boolean, Integer> {


    private MemberService memberService;
    private MembershipPlanService planService;
    private TrainerService trainerService;
    private PaymentService paymentService;
    private CheckInService checkInService;

    private LoadingProgressListener progressListener;

    private List<String> loadingSteps;
    private String currentStep;
    private int totalSteps;

    private boolean loadingSuccess;
    private String errorMessage;


    public interface LoadingProgressListener {
        void onProgressUpdate(int progress, String message);
        void onLoadingComplete(boolean success, String message);
    }


    public BackgroundDataLoader(LoadingProgressListener listener) {
        this.progressListener = listener;
        this.loadingSteps = new ArrayList<>();
        this.loadingSuccess = false;
        this.errorMessage = null;

        initializeLoadingSteps();
    }


    private void initializeLoadingSteps() {
        loadingSteps.add("Connecting to database...");
        loadingSteps.add("Initializing database schema...");
        loadingSteps.add("Loading membership plans...");
        loadingSteps.add("Loading trainers...");
        loadingSteps.add("Loading members...");
        loadingSteps.add("Loading payments...");
        loadingSteps.add("Loading check-in data...");
        loadingSteps.add("Finalizing...");

        totalSteps = loadingSteps.size();
    }


    @Override
    protected Boolean doInBackground() {
        try {
            LoggerUtil.info("BackgroundDataLoader started");

            int currentStepIndex = 0;

            updateProgress(currentStepIndex++);
            Thread.sleep(300); // Simulate some work
            DatabaseConnection dbConnection = DatabaseConnection.getInstance();
            if (!dbConnection.testConnection()) {
                throw new Exception("Failed to connect to database");
            }

            updateProgress(currentStepIndex++);
            Thread.sleep(300);
            if (!dbConnection.tablesExist()) {
                LoggerUtil.info("Initializing database schema...");
                dbConnection.initializeDatabase();
            }

            updateProgress(currentStepIndex++);
            Thread.sleep(200);
            planService = new MembershipPlanService();
            planService.getAllPlans();

            updateProgress(currentStepIndex++);
            Thread.sleep(200);
            trainerService = new TrainerService();
            trainerService.getAllTrainers();

            updateProgress(currentStepIndex++);
            Thread.sleep(300);
            memberService = new MemberService();
            memberService.getAllMembers();

            updateProgress(currentStepIndex++);
            Thread.sleep(200);
            paymentService = new PaymentService();
            paymentService.getAllPayments();

            updateProgress(currentStepIndex++);
            Thread.sleep(200);
            checkInService = new CheckInService();
            checkInService.getTodaysCheckIns();

            updateProgress(currentStepIndex);
            Thread.sleep(200);

            loadingSuccess = true;
            LoggerUtil.info("BackgroundDataLoader completed successfully");
            return true;

        } catch (Exception e) {
            loadingSuccess = false;
            errorMessage = e.getMessage();
            LoggerUtil.error("BackgroundDataLoader failed: " + e.getMessage());
            return false;
        }
    }


    private void updateProgress(int stepIndex) {
        currentStep = loadingSteps.get(stepIndex);
        int progress = (int) ((stepIndex + 1) * 100.0 / totalSteps);

        publish(progress);

        if (progressListener != null) {
            SwingUtilities.invokeLater(() -> {
                progressListener.onProgressUpdate(progress, currentStep);
            });
        }
    }


    @Override
    protected void process(List<Integer> chunks) {
        int latestProgress = chunks.get(chunks.size() - 1);

        if (progressListener != null) {
            progressListener.onProgressUpdate(latestProgress, currentStep);
        }
    }


    @Override
    protected void done() {
        try {
            Boolean result = get();

            if (progressListener != null) {
                if (result) {
                    progressListener.onLoadingComplete(true, "Application loaded successfully!");
                } else {
                    progressListener.onLoadingComplete(false,
                            "Loading failed: " + (errorMessage != null ? errorMessage : "Unknown error"));
                }
            }

        } catch (Exception e) {
            LoggerUtil.error("Error in done(): " + e.getMessage());
            if (progressListener != null) {
                progressListener.onLoadingComplete(false, "Loading failed: " + e.getMessage());
            }
        }
    }


    public boolean isLoadingSuccess() {
        return loadingSuccess;
    }


    public String getErrorMessage() {
        return errorMessage;
    }


    public String getCurrentStep() {
        return currentStep;
    }


    public int getTotalSteps() {
        return totalSteps;
    }


    public MemberService getMemberService() {
        return memberService;
    }


    public MembershipPlanService getPlanService() {
        return planService;
    }


    public TrainerService getTrainerService() {
        return trainerService;
    }


    public PaymentService getPaymentService() {
        return paymentService;
    }


    public CheckInService getCheckInService() {
        return checkInService;
    }
}
