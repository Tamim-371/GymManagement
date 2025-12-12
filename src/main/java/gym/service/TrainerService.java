/**
 * TrainerService.java
 * Service class for trainer business logic
 *
 * @author Gym Management System Team
 * @version 1.0
 */
package gym.service;

import gym.dao.TrainerDAO;
import gym.model.Trainer;
import gym.util.InputValidator;
import gym.util.LoggerUtil;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * TrainerService - Handles trainer business logic
 * Uses ArrayList and HashMap (Collections Framework)
 */
public class TrainerService {

    // =========================================================================
    // INSTANCE VARIABLES
    // =========================================================================

    private TrainerDAO trainerDAO;

    // Cache using ArrayList
    private ArrayList<Trainer> trainerCache;
    private boolean cacheValid;

    // Quick lookup using HashMap
    private HashMap<Integer, Trainer> trainerLookupMap;

    // =========================================================================
    // CONSTRUCTOR
    // =========================================================================

    /**
     * Constructor - initializes DAO and collections
     */
    public TrainerService() {
        this.trainerDAO = new TrainerDAO();
        this.trainerCache = new ArrayList<>();
        this.trainerLookupMap = new HashMap<>();
        this.cacheValid = false;
    }

    // =========================================================================
    // CRUD OPERATIONS
    // =========================================================================

    /**
     * Create a new trainer
     * @param trainer Trainer object to create
     * @return Generated trainer ID, or -1 if failed
     */
    public int createTrainer(Trainer trainer) {
        try {
            String validationError = validateTrainer(trainer);
            if (validationError != null) {
                LoggerUtil.warning("Trainer validation failed: " + validationError);
                return -1;
            }

            int id = trainerDAO.insert(trainer);

            if (id > 0) {
                invalidateCache();
                LoggerUtil.info("Trainer created: " + trainer.getFullName());
            }

            return id;

        } catch (Exception e) {
            LoggerUtil.error("Error creating trainer: " + e.getMessage());
            return -1;
        }
    }

    /**
     * Get all trainers
     * @return List of all trainers
     */
    public List<Trainer> getAllTrainers() {
        try {
            if (cacheValid && !trainerCache.isEmpty()) {
                return new ArrayList<>(trainerCache);
            }

            List<Trainer> trainers = trainerDAO.findAll();

            // Update cache
            trainerCache.clear();
            trainerLookupMap.clear();
            trainerCache.addAll(trainers);
            for (Trainer trainer : trainers) {
                trainerLookupMap.put(trainer.getId(), trainer);
            }
            cacheValid = true;

            return trainers;

        } catch (Exception e) {
            LoggerUtil.error("Error getting all trainers: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    /**
     * Get active trainers only
     * @return List of active trainers
     */
    public List<Trainer> getActiveTrainers() {
        try {
            return trainerDAO.findActive();
        } catch (Exception e) {
            LoggerUtil.error("Error getting active trainers: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    /**
     * Get trainer by ID
     * @param id Trainer ID
     * @return Trainer object or null
     */
    public Trainer getTrainerById(int id) {
        try {
            if (cacheValid && trainerLookupMap.containsKey(id)) {
                return trainerLookupMap.get(id);
            }

            Trainer trainer = trainerDAO.findById(id);
            if (trainer != null) {
                trainerLookupMap.put(id, trainer);
            }
            return trainer;

        } catch (Exception e) {
            LoggerUtil.error("Error getting trainer by ID: " + e.getMessage());
            return null;
        }
    }

    /**
     * Update a trainer
     * @param trainer Trainer object with updated data
     * @return true if update successful
     */
    public boolean updateTrainer(Trainer trainer) {
        try {
            String validationError = validateTrainer(trainer);
            if (validationError != null) {
                LoggerUtil.warning("Trainer validation failed: " + validationError);
                return false;
            }

            boolean success = trainerDAO.update(trainer);

            if (success) {
                invalidateCache();
                LoggerUtil.info("Trainer updated: " + trainer.getFullName());
            }

            return success;

        } catch (Exception e) {
            LoggerUtil.error("Error updating trainer: " + e.getMessage());
            return false;
        }
    }

    /**
     * Delete a trainer
     * @param id Trainer ID to delete
     * @return true if deletion successful
     */
    public boolean deleteTrainer(int id) {
        try {
            boolean success = trainerDAO.delete(id);

            if (success) {
                invalidateCache();
                LoggerUtil.info("Trainer deleted: ID " + id);
            }

            return success;

        } catch (Exception e) {
            LoggerUtil.error("Error deleting trainer: " + e.getMessage());
            return false;
        }
    }

    // =========================================================================
    // SEARCH AND FILTER
    // =========================================================================

    /**
     * Search trainers
     * @param keyword Search keyword
     * @return List of matching trainers
     */
    public List<Trainer> searchTrainers(String keyword) {
        try {
            if (keyword == null || keyword.trim().isEmpty()) {
                return getAllTrainers();
            }
            return trainerDAO.search(keyword.trim());
        } catch (Exception e) {
            LoggerUtil.error("Error searching trainers: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    /**
     * Get trainers by specialization
     * @param specialization Specialization to filter by
     * @return List of trainers with that specialization
     */
    public List<Trainer> filterBySpecialization(String specialization) {
        List<Trainer> allTrainers = getAllTrainers();
        return allTrainers.stream()
                .filter(t -> t.getSpecialization() != null &&
                        t.getSpecialization().toLowerCase().contains(specialization.toLowerCase()))
                .collect(Collectors.toList());
    }

    /**
     * Get trainers grouped by specialization
     * @return Map of specialization to trainers
     */
    public Map<String, List<Trainer>> getTrainersBySpecialization() {
        Map<String, List<Trainer>> bySpecialization = new HashMap<>();

        for (Trainer trainer : getAllTrainers()) {
            String spec = trainer.getSpecialization() != null ?
                    trainer.getSpecialization() : "Other";
            bySpecialization.computeIfAbsent(spec, k -> new ArrayList<>()).add(trainer);
        }

        return bySpecialization;
    }

    // =========================================================================
    // STATISTICS
    // =========================================================================

    /**
     * Get trainer statistics
     * @return Map of statistics
     */
    public Map<String, Object> getStatistics() {
        Map<String, Object> stats = new HashMap<>();

        List<Trainer> allTrainers = getAllTrainers();
        List<Trainer> activeTrainers = getActiveTrainers();

        stats.put("totalTrainers", allTrainers.size());
        stats.put("activeTrainers", activeTrainers.size());

        if (!allTrainers.isEmpty()) {
            double avgSalary = allTrainers.stream()
                    .mapToDouble(Trainer::getSalary)
                    .average()
                    .orElse(0.0);
            stats.put("averageSalary", avgSalary);

            double totalSalary = allTrainers.stream()
                    .filter(Trainer::isActive)
                    .mapToDouble(Trainer::getSalary)
                    .sum();
            stats.put("totalActiveSalary", totalSalary);
        }

        return stats;
    }

    /**
     * Get total count
     * @return Total number of trainers
     */
    public int getTotalCount() {
        return trainerDAO.count();
    }

    /**
     * Get active count
     * @return Number of active trainers
     */
    public int getActiveCount() {
        return trainerDAO.countActive();
    }

    // =========================================================================
    // VALIDATION
    // =========================================================================

    /**
     * Validate trainer data
     * @param trainer Trainer to validate
     * @return Error message or null if valid
     */
    private String validateTrainer(Trainer trainer) {
        if (trainer == null) {
            return "Trainer cannot be null";
        }

        if (!InputValidator.isValidName(trainer.getFirstName())) {
            return "Invalid first name";
        }

        if (!InputValidator.isValidName(trainer.getLastName())) {
            return "Invalid last name";
        }

        if (!InputValidator.isValidEmailOrEmpty(trainer.getEmail())) {
            return "Invalid email address";
        }

        if (!InputValidator.isValidPhoneOrEmpty(trainer.getPhone())) {
            return "Invalid phone number";
        }

        if (trainer.getSalary() < 0) {
            return "Salary cannot be negative";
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
        trainerCache.clear();
        trainerLookupMap.clear();
        cacheValid = false;
    }

    /**
     * Refresh cache
     */
    public void refreshCache() {
        invalidateCache();
        getAllTrainers();
    }
}
