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


public class TrainerService {



    private TrainerDAO trainerDAO;

    private ArrayList<Trainer> trainerCache;
    private boolean cacheValid;

    private HashMap<Integer, Trainer> trainerLookupMap;


    public TrainerService() {
        this.trainerDAO = new TrainerDAO();
        this.trainerCache = new ArrayList<>();
        this.trainerLookupMap = new HashMap<>();
        this.cacheValid = false;
    }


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


    public List<Trainer> getAllTrainers() {
        try {
            if (cacheValid && !trainerCache.isEmpty()) {
                return new ArrayList<>(trainerCache);
            }

            List<Trainer> trainers = trainerDAO.findAll();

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


    public List<Trainer> getActiveTrainers() {
        try {
            return trainerDAO.findActive();
        } catch (Exception e) {
            LoggerUtil.error("Error getting active trainers: " + e.getMessage());
            return new ArrayList<>();
        }
    }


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


    public List<Trainer> filterBySpecialization(String specialization) {
        List<Trainer> allTrainers = getAllTrainers();
        return allTrainers.stream()
                .filter(t -> t.getSpecialization() != null &&
                        t.getSpecialization().toLowerCase().contains(specialization.toLowerCase()))
                .collect(Collectors.toList());
    }


    public Map<String, List<Trainer>> getTrainersBySpecialization() {
        Map<String, List<Trainer>> bySpecialization = new HashMap<>();

        for (Trainer trainer : getAllTrainers()) {
            String spec = trainer.getSpecialization() != null ?
                    trainer.getSpecialization() : "Other";
            bySpecialization.computeIfAbsent(spec, k -> new ArrayList<>()).add(trainer);
        }

        return bySpecialization;
    }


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


    public int getTotalCount() {
        return trainerDAO.count();
    }


    public int getActiveCount() {
        return trainerDAO.countActive();
    }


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


    public void invalidateCache() {
        trainerCache.clear();
        trainerLookupMap.clear();
        cacheValid = false;
    }


    public void refreshCache() {
        invalidateCache();
        getAllTrainers();
    }
}
