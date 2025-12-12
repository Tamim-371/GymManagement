/**
 * MemberService.java
 * Service class for member business logic
 *
 * @author Gym Management System Team
 * @version 1.0
 */
package gym.service;

import gym.dao.MemberDAO;
import gym.dao.MembershipPlanDAO;
import gym.model.Member;
import gym.model.MembershipPlan;
import gym.util.InputValidator;
import gym.util.LoggerUtil;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * MemberService - Handles member business logic and validation
 * Uses ArrayList, HashMap, and LinkedList (Collections Framework)
 */
public class MemberService {

    // =========================================================================
    // INSTANCE VARIABLES
    // =========================================================================

    // Data Access Objects
    private MemberDAO memberDAO;
    private MembershipPlanDAO planDAO;

    // Cache using ArrayList (Collections Framework)
    private ArrayList<Member> memberCache;
    private boolean cacheValid;

    // Recent searches using LinkedList (Collections Framework)
    private LinkedList<String> recentSearches;
    private static final int MAX_RECENT_SEARCHES = 10;

    // Statistics cache using HashMap (Collections Framework)
    private HashMap<String, Integer> statisticsCache;

    // =========================================================================
    // CONSTRUCTOR
    // =========================================================================

    /**
     * Constructor - initializes DAOs and collections
     */
    public MemberService() {
        this.memberDAO = new MemberDAO();
        this.planDAO = new MembershipPlanDAO();
        this.memberCache = new ArrayList<>();
        this.recentSearches = new LinkedList<>();
        this.statisticsCache = new HashMap<>();
        this.cacheValid = false;
    }

    // =========================================================================
    // CRUD OPERATIONS
    // =========================================================================

    /**
     * Create a new member
     * @param member Member object to create
     * @return Generated member ID, or -1 if failed
     */
    public int createMember(Member member) {
        try {
            // Validate member data
            String validationError = validateMember(member);
            if (validationError != null) {
                LoggerUtil.warning("Member validation failed: " + validationError);
                return -1;
            }

            // Calculate expiry date based on membership plan
            if (member.getMembershipPlanId() > 0) {
                MembershipPlan plan = planDAO.findById(member.getMembershipPlanId());
                if (plan != null) {
                    LocalDate joinDate = member.getJoinDate() != null ?
                            member.getJoinDate() : LocalDate.now();
                    member.setExpiryDate(joinDate.plusMonths(plan.getDurationMonths()));
                }
            }

            // Insert into database
            int id = memberDAO.insert(member);

            if (id > 0) {
                // Invalidate cache
                invalidateCache();
                LoggerUtil.info("Member created successfully: " + member.getFullName());
            }

            return id;

        } catch (Exception e) {
            LoggerUtil.error("Error creating member: " + e.getMessage());
            return -1;
        }
    }

    /**
     * Get all members
     * @return List of all members
     */
    public List<Member> getAllMembers() {
        try {
            // Check cache
            if (cacheValid && !memberCache.isEmpty()) {
                return new ArrayList<>(memberCache);
            }

            // Load from database
            List<Member> members = memberDAO.findAll();

            // Update cache
            memberCache.clear();
            memberCache.addAll(members);
            cacheValid = true;

            return members;

        } catch (Exception e) {
            LoggerUtil.error("Error getting all members: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    /**
     * Get member by ID
     * @param id Member ID
     * @return Member object or null
     */
    public Member getMemberById(int id) {
        try {
            // Check cache first
            if (cacheValid) {
                for (Member member : memberCache) {
                    if (member.getId() == id) {
                        return member;
                    }
                }
            }

            // Load from database
            return memberDAO.findById(id);

        } catch (Exception e) {
            LoggerUtil.error("Error getting member by ID: " + e.getMessage());
            return null;
        }
    }

    /**
     * Update a member
     * @param member Member object with updated data
     * @return true if update successful
     */
    public boolean updateMember(Member member) {
        try {
            // Validate member data
            String validationError = validateMember(member);
            if (validationError != null) {
                LoggerUtil.warning("Member validation failed: " + validationError);
                return false;
            }

            boolean success = memberDAO.update(member);

            if (success) {
                // Invalidate cache
                invalidateCache();
                LoggerUtil.info("Member updated successfully: " + member.getFullName());
            }

            return success;

        } catch (Exception e) {
            LoggerUtil.error("Error updating member: " + e.getMessage());
            return false;
        }
    }

    /**
     * Delete a member
     * @param id Member ID to delete
     * @return true if deletion successful
     */
    public boolean deleteMember(int id) {
        try {
            boolean success = memberDAO.delete(id);

            if (success) {
                // Invalidate cache
                invalidateCache();
                LoggerUtil.info("Member deleted successfully: ID " + id);
            }

            return success;

        } catch (Exception e) {
            LoggerUtil.error("Error deleting member: " + e.getMessage());
            return false;
        }
    }

    // =========================================================================
    // SEARCH OPERATIONS (Using LinkedList for recent searches)
    // =========================================================================

    /**
     * Search members by keyword
     * @param keyword Search keyword
     * @return List of matching members
     */
    public List<Member> searchMembers(String keyword) {
        try {
            if (keyword == null || keyword.trim().isEmpty()) {
                return getAllMembers();
            }

            // Add to recent searches (LinkedList)
            addToRecentSearches(keyword.trim());

            return memberDAO.search(keyword.trim());

        } catch (Exception e) {
            LoggerUtil.error("Error searching members: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    /**
     * Add search term to recent searches (LinkedList)
     * @param keyword Search keyword
     */
    private void addToRecentSearches(String keyword) {
        // Remove if already exists
        recentSearches.remove(keyword);

        // Add to front of list
        recentSearches.addFirst(keyword);

        // Keep only MAX_RECENT_SEARCHES items
        while (recentSearches.size() > MAX_RECENT_SEARCHES) {
            recentSearches.removeLast();
        }
    }

    /**
     * Get recent search terms
     * @return List of recent searches
     */
    public List<String> getRecentSearches() {
        return new ArrayList<>(recentSearches);
    }

    /**
     * Clear recent searches
     */
    public void clearRecentSearches() {
        recentSearches.clear();
    }

    // =========================================================================
    // FILTER OPERATIONS (Using Collections)
    // =========================================================================

    /**
     * Get members by status
     * @param status Member status
     * @return List of members with specified status
     */
    public List<Member> getMembersByStatus(String status) {
        try {
            return memberDAO.findByStatus(status);
        } catch (Exception e) {
            LoggerUtil.error("Error getting members by status: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    /**
     * Get active members only
     * @return List of active members
     */
    public List<Member> getActiveMembers() {
        return getMembersByStatus("active");
    }

    /**
     * Get members with expiring memberships
     * @return List of members with memberships expiring in 7 days
     */
    public List<Member> getExpiringMembers() {
        try {
            return memberDAO.findExpiringMembers();
        } catch (Exception e) {
            LoggerUtil.error("Error getting expiring members: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    /**
     * Get members with expired memberships
     * @return List of members with expired memberships
     */
    public List<Member> getExpiredMembers() {
        try {
            return memberDAO.findExpiredMembers();
        } catch (Exception e) {
            LoggerUtil.error("Error getting expired members: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    /**
     * Filter members by membership plan
     * @param planId Plan ID
     * @return List of members with the specified plan
     */
    public List<Member> filterByPlan(int planId) {
        List<Member> allMembers = getAllMembers();
        return allMembers.stream()
                .filter(m -> m.getMembershipPlanId() == planId)
                .collect(Collectors.toList());
    }

    /**
     * Filter members by trainer
     * @param trainerId Trainer ID
     * @return List of members assigned to the trainer
     */
    public List<Member> filterByTrainer(int trainerId) {
        List<Member> allMembers = getAllMembers();
        return allMembers.stream()
                .filter(m -> m.getTrainerId() != null && m.getTrainerId() == trainerId)
                .collect(Collectors.toList());
    }

    // =========================================================================
    // STATISTICS (Using HashMap for caching)
    // =========================================================================

    /**
     * Get member statistics
     * @return Map of statistics
     */
    public Map<String, Integer> getStatistics() {
        try {
            // Check if cache is still valid
            if (!statisticsCache.isEmpty()) {
                return new HashMap<>(statisticsCache);
            }

            // Calculate statistics
            statisticsCache.put("total", memberDAO.count());
            statisticsCache.put("active", memberDAO.countActive());
            statisticsCache.put("expiring", getExpiringMembers().size());
            statisticsCache.put("expired", getExpiredMembers().size());

            return new HashMap<>(statisticsCache);

        } catch (Exception e) {
            LoggerUtil.error("Error getting statistics: " + e.getMessage());
            return new HashMap<>();
        }
    }

    /**
     * Get total member count
     * @return Total number of members
     */
    public int getTotalCount() {
        return memberDAO.count();
    }

    /**
     * Get active member count
     * @return Number of active members
     */
    public int getActiveCount() {
        return memberDAO.countActive();
    }

    // =========================================================================
    // MEMBERSHIP OPERATIONS
    // =========================================================================

    /**
     * Renew membership for a member
     * @param memberId Member ID
     * @param planId New plan ID
     * @return true if renewal successful
     */
    public boolean renewMembership(int memberId, int planId) {
        try {
            Member member = getMemberById(memberId);
            if (member == null) {
                return false;
            }

            MembershipPlan plan = planDAO.findById(planId);
            if (plan == null) {
                return false;
            }

            // Update member
            member.setMembershipPlanId(planId);
            member.setStatus("active");

            // Calculate new expiry date
            LocalDate newExpiry = LocalDate.now().plusMonths(plan.getDurationMonths());
            member.setExpiryDate(newExpiry);

            boolean success = updateMember(member);

            if (success) {
                LoggerUtil.info("Membership renewed for member " + memberId + " to plan " + plan.getName());
            }

            return success;

        } catch (Exception e) {
            LoggerUtil.error("Error renewing membership: " + e.getMessage());
            return false;
        }
    }

    /**
     * Update expired memberships status
     * @return Number of members updated
     */
    public int updateExpiredMemberships() {
        try {
            List<Member> expiredMembers = getExpiredMembers();
            int count = 0;

            for (Member member : expiredMembers) {
                if (memberDAO.updateStatus(member.getId(), "expired")) {
                    count++;
                }
            }

            if (count > 0) {
                invalidateCache();
                LoggerUtil.info("Updated " + count + " expired memberships");
            }

            return count;

        } catch (Exception e) {
            LoggerUtil.error("Error updating expired memberships: " + e.getMessage());
            return 0;
        }
    }

    // =========================================================================
    // VALIDATION
    // =========================================================================

    /**
     * Validate member data
     * @param member Member to validate
     * @return Error message or null if valid
     */
    private String validateMember(Member member) {
        if (member == null) {
            return "Member cannot be null";
        }

        if (!InputValidator.isValidName(member.getFirstName())) {
            return "Invalid first name";
        }

        if (!InputValidator.isValidName(member.getLastName())) {
            return "Invalid last name";
        }

        if (!InputValidator.isValidEmailOrEmpty(member.getEmail())) {
            return "Invalid email address";
        }

        if (!InputValidator.isValidPhoneOrEmpty(member.getPhone())) {
            return "Invalid phone number";
        }

        if (member.getMembershipPlanId() <= 0) {
            return "Membership plan is required";
        }

        return null;
    }

    // =========================================================================
    // CACHE MANAGEMENT
    // =========================================================================

    /**
     * Invalidate the member cache
     */
    public void invalidateCache() {
        memberCache.clear();
        statisticsCache.clear();
        cacheValid = false;
    }

    /**
     * Refresh cache from database
     */
    public void refreshCache() {
        invalidateCache();
        getAllMembers();
    }
}
