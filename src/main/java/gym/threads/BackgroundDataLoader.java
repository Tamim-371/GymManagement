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

/**
 * BackgroundDataLoader - Loads application data in the background with progress updates
 * Demonstrates multithreading with SwingWorker as required by the assignment
 */
public class BackgroundDataLoader extends SwingWorker<Boolean, Integer> {

    // =========================================================================
    // INSTANCE VARIABLES
    // =========================================================================

    // Services to load
    private MemberService memberService;
    private MembershipPlanService planService;
    private TrainerService trainerService;
    private PaymentService paymentService;
    private CheckInService checkInService;

    // Progress listener
    private LoadingProgressListener progressListener;

    // Loading status messages
    private List<String> loadingSteps;
    private String currentStep;
    private int totalSteps;

    // Loading result
    private boolean loadingSuccess;
    private String errorMessage;

    // =========================================================================
    // INTERFACE FOR PROGRESS LISTENER
    // =========================================================================

    /**
     * Interface for loading progress updates
     */
    public interface LoadingProgressListener {
        void onProgressUpdate(int progress, String message);
        void onLoadingComplete(boolean success, String message);
    }

    // =========================================================================
    // CONSTRUCTOR
    // =========================================================================

    /**
     * Constructor - initializes the data loader
     * @param listener Progress listener
     */
    public BackgroundDataLoader(LoadingProgressListener listener) {
        this.progressListener = listener;
        this.loadingSteps = new ArrayList<>();
        this.loadingSuccess = false;
        this.errorMessage = null;

        initializeLoadingSteps();
    }

    /**
     * Initialize the list of loading steps
     */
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

    // =========================================================================
    // SWING WORKER IMPLEMENTATION
    // =========================================================================

    /**
     * Background task execution
     * @return true if loading successful
     */
    @Override
    protected Boolean doInBackground() {
        try {
            LoggerUtil.info("BackgroundDataLoader started");

            int currentStepIndex = 0;

            // Step 1: Connect to database
            updateProgress(currentStepIndex++);
            Thread.sleep(300); // Simulate some work
            DatabaseConnection dbConnection = DatabaseConnection.getInstance();
            if (!dbConnection.testConnection()) {
                throw new Exception("Failed to connect to database");
            }

            // Step 2: Initialize database schema if needed
            updateProgress(currentStepIndex++);
            Thread.sleep(300);
            if (!dbConnection.tablesExist()) {
                LoggerUtil.info("Initializing database schema...");
                dbConnection.initializeDatabase();
            }

            // Step 3: Load membership plans
            updateProgress(currentStepIndex++);
            Thread.sleep(200);
            planService = new MembershipPlanService();
            planService.getAllPlans();

            // Step 4: Load trainers
            updateProgress(currentStepIndex++);
            Thread.sleep(200);
            trainerService = new TrainerService();
            trainerService.getAllTrainers();

            // Step 5: Load members
            updateProgress(currentStepIndex++);
            Thread.sleep(300);
            memberService = new MemberService();
            memberService.getAllMembers();

            // Step 6: Load payments
            updateProgress(currentStepIndex++);
            Thread.sleep(200);
            paymentService = new PaymentService();
            paymentService.getAllPayments();

            // Step 7: Load check-in data
            updateProgress(currentStepIndex++);
            Thread.sleep(200);
            checkInService = new CheckInService();
            checkInService.getTodaysCheckIns();

            // Step 8: Finalize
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

    /**
     * Update progress on EDT
     * @param stepIndex Current step index
     */
    private void updateProgress(int stepIndex) {
        currentStep = loadingSteps.get(stepIndex);
        int progress = (int) ((stepIndex + 1) * 100.0 / totalSteps);

        // Publish progress for process() method
        publish(progress);

        // Also notify listener immediately
        if (progressListener != null) {
            SwingUtilities.invokeLater(() -> {
                progressListener.onProgressUpdate(progress, currentStep);
            });
        }
    }

    /**
     * Process intermediate results (progress updates)
     * @param chunks Progress values
     */
    @Override
    protected void process(List<Integer> chunks) {
        // Get the last progress value
        int latestProgress = chunks.get(chunks.size() - 1);

        if (progressListener != null) {
            progressListener.onProgressUpdate(latestProgress, currentStep);
        }
    }

    /**
     * Called when background task is complete
     */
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

    // =========================================================================
    // GETTERS
    // =========================================================================

    /**
     * Check if loading was successful
     * @return true if successful
     */
    public boolean isLoadingSuccess() {
        return loadingSuccess;
    }

    /**
     * Get error message if loading failed
     * @return Error message or null
     */
    public String getErrorMessage() {
        return errorMessage;
    }

    /**
     * Get current loading step
     * @return Current step message
     */
    public String getCurrentStep() {
        return currentStep;
    }

    /**
     * Get total number of steps
     * @return Total steps
     */
    public int getTotalSteps() {
        return totalSteps;
    }

    /**
     * Get member service after loading
     * @return MemberService instance
     */
    public MemberService getMemberService() {
        return memberService;
    }

    /**
     * Get plan service after loading
     * @return MembershipPlanService instance
     */
    public MembershipPlanService getPlanService() {
        return planService;
    }

    /**
     * Get trainer service after loading
     * @return TrainerService instance
     */
    public TrainerService getTrainerService() {
        return trainerService;
    }

    /**
     * Get payment service after loading
     * @return PaymentService instance
     */
    public PaymentService getPaymentService() {
        return paymentService;
    }

    /**
     * Get check-in service after loading
     * @return CheckInService instance
     */
    public CheckInService getCheckInService() {
        return checkInService;
    }
}
