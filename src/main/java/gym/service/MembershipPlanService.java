/**
 * MembershipPlanService.java
 * Service class for membership plan business logic
 *
 * @author Gym Management System Team
 * @version 1.0
 */
package gym.service;

import gym.dao.MembershipPlanDAO;
import gym.model.MembershipPlan;
import gym.util.InputValidator;
import gym.util.LoggerUtil;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * MembershipPlanService - Handles membership plan business logic
 * Uses ArrayList and HashMap (Collections Framework)
 */
public class MembershipPlanService {

    // =========================================================================
    // INSTANCE VARIABLES
    // =========================================================================

    private MembershipPlanDAO planDAO;

    // Cache using ArrayList (Collections Framework)
    private ArrayList<MembershipPlan> planCache;
    private boolean cacheValid;

    // Plan lookup map using HashMap (Collections Framework)
    private HashMap<Integer, MembershipPlan> planLookupMap;

    // =========================================================================
    // CONSTRUCTOR
    // =========================================================================

    /**
     * Constructor - initializes DAO and collections
     */
    public MembershipPlanService() {
        this.planDAO = new MembershipPlanDAO();
        this.planCache = new ArrayList<>();
        this.planLookupMap = new HashMap<>();
        this.cacheValid = false;
    }

    // =========================================================================
    // CRUD OPERATIONS
    // =========================================================================

    /**
     * Create a new membership plan
     * @param plan MembershipPlan object to create
     * @return Generated plan ID, or -1 if failed
     */
    public int createPlan(MembershipPlan plan) {
        try {
            // Validate plan data
            String validationError = validatePlan(plan);
            if (validationError != null) {
                LoggerUtil.warning("Plan validation failed: " + validationError);
                return -1;
            }

            int id = planDAO.insert(plan);

            if (id > 0) {
                invalidateCache();
                LoggerUtil.info("Membership plan created: " + plan.getName());
            }

            return id;

        } catch (Exception e) {
            LoggerUtil.error("Error creating membership plan: " + e.getMessage());
            return -1;
        }
    }

    /**
     * Get all membership plans
     * @return List of all plans
     */
    public List<MembershipPlan> getAllPlans() {
        try {
            if (cacheValid && !planCache.isEmpty()) {
                return new ArrayList<>(planCache);
            }

            List<MembershipPlan> plans = planDAO.findAll();

            // Update cache and lookup map
            planCache.clear();
            planLookupMap.clear();
            planCache.addAll(plans);
            for (MembershipPlan plan : plans) {
                planLookupMap.put(plan.getId(), plan);
            }
            cacheValid = true;

            return plans;

        } catch (Exception e) {
            LoggerUtil.error("Error getting all plans: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    /**
     * Get active membership plans only
     * @return List of active plans
     */
    public List<MembershipPlan> getActivePlans() {
        try {
            return planDAO.findActive();
        } catch (Exception e) {
            LoggerUtil.error("Error getting active plans: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    /**
     * Get plan by ID (uses HashMap for fast lookup)
     * @param id Plan ID
     * @return MembershipPlan object or null
     */
    public MembershipPlan getPlanById(int id) {
        try {
            // Check lookup map first (HashMap)
            if (cacheValid && planLookupMap.containsKey(id)) {
                return planLookupMap.get(id);
            }

            // Load from database
            MembershipPlan plan = planDAO.findById(id);
            if (plan != null) {
                planLookupMap.put(id, plan);
            }
            return plan;

        } catch (Exception e) {
            LoggerUtil.error("Error getting plan by ID: " + e.getMessage());
            return null;
        }
    }

    /**
     * Update a membership plan
     * @param plan MembershipPlan object with updated data
     * @return true if update successful
     */
    public boolean updatePlan(MembershipPlan plan) {
        try {
            String validationError = validatePlan(plan);
            if (validationError != null) {
                LoggerUtil.warning("Plan validation failed: " + validationError);
                return false;
            }

            boolean success = planDAO.update(plan);

            if (success) {
                invalidateCache();
                LoggerUtil.info("Membership plan updated: " + plan.getName());
            }

            return success;

        } catch (Exception e) {
            LoggerUtil.error("Error updating plan: " + e.getMessage());
            return false;
        }
    }

    /**
     * Delete a membership plan
     * @param id Plan ID to delete
     * @return true if deletion successful
     */
    public boolean deletePlan(int id) {
        try {
            boolean success = planDAO.delete(id);

            if (success) {
                invalidateCache();
                LoggerUtil.info("Membership plan deleted: ID " + id);
            }

            return success;

        } catch (Exception e) {
            LoggerUtil.error("Error deleting plan: " + e.getMessage());
            return false;
        }
    }

    // =========================================================================
    // PLAN ANALYSIS (Using Collections)
    // =========================================================================

    /**
     * Get plans grouped by duration
     * @return Map of duration (months) to list of plans
     */
    public Map<Integer, List<MembershipPlan>> getPlansByDuration() {
        Map<Integer, List<MembershipPlan>> plansByDuration = new HashMap<>();

        for (MembershipPlan plan : getAllPlans()) {
            int duration = plan.getDurationMonths();
            plansByDuration.computeIfAbsent(duration, k -> new ArrayList<>()).add(plan);
        }

        return plansByDuration;
    }

    /**
     * Get plan statistics
     * @return Map of statistics
     */
    public Map<String, Object> getStatistics() {
        Map<String, Object> stats = new HashMap<>();

        List<MembershipPlan> allPlans = getAllPlans();
        List<MembershipPlan> activePlans = getActivePlans();

        stats.put("totalPlans", allPlans.size());
        stats.put("activePlans", activePlans.size());

        if (!allPlans.isEmpty()) {
            double avgPrice = allPlans.stream()
                    .mapToDouble(MembershipPlan::getPrice)
                    .average()
                    .orElse(0.0);
            stats.put("averagePrice", avgPrice);

            double maxPrice = allPlans.stream()
                    .mapToDouble(MembershipPlan::getPrice)
                    .max()
                    .orElse(0.0);
            stats.put("maxPrice", maxPrice);

            double minPrice = allPlans.stream()
                    .mapToDouble(MembershipPlan::getPrice)
                    .min()
                    .orElse(0.0);
            stats.put("minPrice", minPrice);
        }

        return stats;
    }

    // =========================================================================
    // VALIDATION
    // =========================================================================

    /**
     * Validate plan data
     * @param plan Plan to validate
     * @return Error message or null if valid
     */
    private String validatePlan(MembershipPlan plan) {
        if (plan == null) {
            return "Plan cannot be null";
        }

        if (InputValidator.isNullOrEmpty(plan.getName())) {
            return "Plan name is required";
        }

        if (plan.getDurationMonths() <= 0) {
            return "Duration must be at least 1 month";
        }

        if (plan.getPrice() < 0) {
            return "Price cannot be negative";
        }

        return null;
    }

    // =========================================================================
    // CACHE MANAGEMENT
    // =========================================================================

    /**
     * Invalidate cache
     */
    public void invalidateCache() {
        planCache.clear();
        planLookupMap.clear();
        cacheValid = false;
    }

    /**
     * Refresh cache
     */
    public void refreshCache() {
        invalidateCache();
        getAllPlans();
    }

    /**
     * Get total count
     * @return Total number of plans
     */
    public int getTotalCount() {
        return planDAO.count();
    }

    /**
     * Get active count
     * @return Number of active plans
     */
    public int getActiveCount() {
        return planDAO.countActive();
    }
}
